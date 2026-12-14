package com.yukiteka.android.data.sync

import com.yukiteka.shared.json.LibraryJson
import com.yukiteka.shared.model.LibraryDocument
import com.yukiteka.shared.sync.RemoteDocumentRef
import com.yukiteka.shared.sync.RemoteLibrarySnapshot
import com.yukiteka.shared.sync.SyncRemoteGateway
import java.io.BufferedReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class DriveAppDataRemoteGateway(
    private val accessTokenProvider: AccessTokenProvider,
    private val fileName: String = DEFAULT_FILE_NAME,
    private val baseUrl: String = DEFAULT_BASE_URL,
    private val uploadBaseUrl: String = DEFAULT_UPLOAD_BASE_URL,
    private val json: Json = Json { ignoreUnknownKeys = true },
) : SyncRemoteGateway {

    override suspend fun read(): RemoteLibrarySnapshot? {
        val token = accessTokenProvider.getAccessToken()
        val file = findLibraryFile(token) ?: return null
        val content = downloadFileContent(token, file.id)
        val document = LibraryJson.decode(content)
        return RemoteLibrarySnapshot(
            ref = RemoteDocumentRef(
                fileId = file.id,
                modifiedTime = file.modifiedTime,
                checksum = document.checksum?.value,
            ),
            document = document,
        )
    }

    override suspend fun write(document: LibraryDocument, expected: RemoteDocumentRef?): RemoteDocumentRef {
        val token = accessTokenProvider.getAccessToken()
        val payload = LibraryJson.encode(document)
        val existing = expected?.fileId?.let { getFile(token, it) } ?: findLibraryFile(token)
        val file = if (existing == null) {
            createFile(token, payload)
        } else {
            updateFile(token, existing.id, payload)
        }
        return RemoteDocumentRef(
            fileId = file.id,
            modifiedTime = file.modifiedTime,
            checksum = document.checksum?.value,
        )
    }

    private fun findLibraryFile(token: String): DriveFile? {
        val query = "name='${fileName.replace("'", "\\'")}' and trashed=false"
        val encodedQuery = URLEncoder.encode(query, Charsets.UTF_8.name())
        val url = "$baseUrl/files?spaces=appDataFolder&fields=files(id,name,modifiedTime,md5Checksum,size)&q=$encodedQuery&pageSize=1"
        val body = request("GET", url, token)
        val response = json.decodeFromString(FileListResponse.serializer(), body)
        return response.files.firstOrNull()
    }

    private fun getFile(token: String, fileId: String): DriveFile? {
        val url = "$baseUrl/files/${encodePath(fileId)}?fields=id,name,modifiedTime,md5Checksum,size"
        val connection = open("GET", url, token)
        return try {
            when (connection.responseCode) {
                HttpURLConnection.HTTP_OK -> json.decodeFromString(DriveFile.serializer(), connection.readBody())
                HttpURLConnection.HTTP_NOT_FOUND -> null
                else -> errorHttp(connection)
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun downloadFileContent(token: String, fileId: String): String {
        val url = "$baseUrl/files/${encodePath(fileId)}?alt=media"
        return request("GET", url, token)
    }

    private fun createFile(token: String, content: String): DriveFile {
        val boundary = "yukiteka-sync-boundary"
        val url = "$uploadBaseUrl/files?uploadType=multipart&fields=id,name,modifiedTime,md5Checksum,size"
        val metadata = """{"name":"$fileName","parents":["appDataFolder"]}"""
        val body = multipart(boundary, metadata, content)
        val response = request(
            method = "POST",
            url = url,
            token = token,
            contentType = "multipart/related; boundary=$boundary",
            body = body,
        )
        return json.decodeFromString(DriveFile.serializer(), response)
    }

    private fun updateFile(token: String, fileId: String, content: String): DriveFile {
        val boundary = "yukiteka-sync-boundary"
        val url = "$uploadBaseUrl/files/${encodePath(fileId)}?uploadType=multipart&fields=id,name,modifiedTime,md5Checksum,size"
        val metadata = """{"name":"$fileName"}"""
        val body = multipart(boundary, metadata, content)
        val response = request(
            method = "PATCH",
            url = url,
            token = token,
            contentType = "multipart/related; boundary=$boundary",
            body = body,
        )
        return json.decodeFromString(DriveFile.serializer(), response)
    }

    private fun multipart(boundary: String, metadata: String, content: String): String {
        return buildString {
            append("--").append(boundary).append("\r\n")
            append("Content-Type: application/json; charset=UTF-8\r\n\r\n")
            append(metadata).append("\r\n")
            append("--").append(boundary).append("\r\n")
            append("Content-Type: application/json; charset=UTF-8\r\n\r\n")
            append(content).append("\r\n")
            append("--").append(boundary).append("--")
        }
    }

    private fun request(
        method: String,
        url: String,
        token: String,
        contentType: String? = null,
        body: String? = null,
    ): String {
        val connection = open(method, url, token, contentType)
        try {
            if (body != null) {
                connection.doOutput = true
                OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { it.write(body) }
            }
            val code = connection.responseCode
            if (code !in 200..299) errorHttp(connection)
            return connection.readBody()
        } finally {
            connection.disconnect()
        }
    }

    private fun open(method: String, url: String, token: String, contentType: String? = null): HttpURLConnection {
        val connection = URL(url).openConnection() as HttpURLConnection
        if (method == "PATCH") {
            // HttpURLConnection on JVM may not support PATCH directly.
            connection.requestMethod = "POST"
            connection.setRequestProperty("X-HTTP-Method-Override", "PATCH")
        } else {
            connection.requestMethod = method
        }
        connection.setRequestProperty("Authorization", "Bearer $token")
        connection.setRequestProperty("Accept", "application/json")
        if (contentType != null) connection.setRequestProperty("Content-Type", contentType)
        return connection
    }

    private fun errorHttp(connection: HttpURLConnection): Nothing {
        val code = connection.responseCode
        val message = runCatching { connection.errorStream?.bufferedReader()?.use(BufferedReader::readText) }.getOrNull()
        throw DriveHttpException(code, "Drive request failed with HTTP $code${if (message.isNullOrBlank()) "" else ": $message"}")
    }

    private fun HttpURLConnection.readBody(): String {
        return inputStream.bufferedReader().use(BufferedReader::readText)
    }

    private fun encodePath(value: String): String = URLEncoder.encode(value, Charsets.UTF_8.name()).replace("+", "%20")

    @Serializable
    private data class FileListResponse(val files: List<DriveFile> = emptyList())

    @Serializable
    private data class DriveFile(
        val id: String,
        val name: String? = null,
        val modifiedTime: String? = null,
        val md5Checksum: String? = null,
        val size: String? = null,
    )

    companion object {
        const val DEFAULT_FILE_NAME = "library.json"
        const val DEFAULT_BASE_URL = "https://www.googleapis.com/drive/v3"
        const val DEFAULT_UPLOAD_BASE_URL = "https://www.googleapis.com/upload/drive/v3"
    }
}
