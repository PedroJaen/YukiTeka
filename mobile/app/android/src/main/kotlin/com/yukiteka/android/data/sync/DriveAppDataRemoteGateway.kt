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
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class DriveAppDataRemoteGateway(
    private val accessTokenProvider: AccessTokenProvider,
    private val fileName: String = DEFAULT_FILE_NAME,
    private val baseUrl: String = DEFAULT_BASE_URL,
    private val uploadBaseUrl: String = DEFAULT_UPLOAD_BASE_URL,
    private val json: Json = Json { ignoreUnknownKeys = true },
    private val maxRetries: Int = 3,
    private val initialBackoffMs: Long = 500,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : SyncRemoteGateway {

    override suspend fun read(): RemoteLibrarySnapshot? = withContext(ioDispatcher) {
        val token = accessTokenProvider.getAccessToken()
        val listed = findLibraryFile(token) ?: return@withContext null
        val file = getFile(token, listed.id) ?: listed
        val content = downloadFileContent(token, file.id)
        val document = LibraryJson.decode(content.body)
        val ref = refFor(file, document).let { ref ->
            if (ref.etag.isNullOrBlank()) ref.copy(etag = content.etag) else ref
        }
        RemoteLibrarySnapshot(ref = ref, document = document)
    }

    override suspend fun write(document: LibraryDocument, expected: RemoteDocumentRef?): RemoteDocumentRef = withContext(ioDispatcher) {
        val token = accessTokenProvider.getAccessToken()
        val payload = LibraryJson.encode(document)
        val existing = (expected?.fileId?.let { getFile(token, it) } ?: findLibraryFile(token))
            ?.let { file -> if (file.etag.isNullOrBlank()) getFile(token, file.id) ?: file else file }
        val file = if (existing == null) {
            createFile(token, payload)
        } else {
            updateFile(token, existing.id, payload, expected?.etag ?: existing.etag)
        }
        refFor(file, document)
    }

    private suspend fun findLibraryFile(token: String): DriveFile? {
        val query = "name='${fileName.replace("'", "\\'")}' and trashed=false"
        val encodedQuery = URLEncoder.encode(query, Charsets.UTF_8.name())
        val url = "$baseUrl/files?spaces=appDataFolder&fields=$FILE_LIST_FIELDS&q=$encodedQuery&pageSize=1"
        val body = request("GET", url, token).body
        return json.decodeFromString(FileListResponse.serializer(), body).files.firstOrNull()
    }

    private suspend fun getFile(token: String, fileId: String): DriveFile? {
        val url = "$baseUrl/files/${encodePath(fileId)}?fields=$FILE_FIELDS"
        val response = requestWithNotFound("GET", url, token, allowNotFound = true) ?: return null
        val file = json.decodeFromString(DriveFile.serializer(), response.body)
        return if (file.etag.isNullOrBlank()) file.copy(etag = response.etag) else file
    }

    private suspend fun downloadFileContent(token: String, fileId: String): HttpResult {
        val url = "$baseUrl/files/${encodePath(fileId)}?alt=media"
        return request("GET", url, token)
    }

    private suspend fun createFile(token: String, content: String): DriveFile {
        val boundary = "yukiteka-sync-boundary"
        val url = "$uploadBaseUrl/files?uploadType=multipart&fields=$FILE_FIELDS"
        val metadata = """{"name":"$fileName","parents":["appDataFolder"]}"""
        val response = request(
            method = "POST",
            url = url,
            token = token,
            contentType = "multipart/related; boundary=$boundary",
            body = multipart(boundary, metadata, content),
        )
        val file = json.decodeFromString(DriveFile.serializer(), response.body)
        return if (file.etag.isNullOrBlank()) file.copy(etag = response.etag) else file
    }

    private suspend fun updateFile(
        token: String,
        fileId: String,
        content: String,
        ifMatchEtag: String?,
    ): DriveFile {
        val boundary = "yukiteka-sync-boundary"
        val url = "$uploadBaseUrl/files/${encodePath(fileId)}?uploadType=multipart&fields=$FILE_FIELDS"
        val metadata = """{"name":"$fileName"}"""
        val response = request(
            method = "PATCH",
            url = url,
            token = token,
            contentType = "multipart/related; boundary=$boundary",
            body = multipart(boundary, metadata, content),
            ifMatchEtag = ifMatchEtag,
        )
        val file = json.decodeFromString(DriveFile.serializer(), response.body)
        return if (file.etag.isNullOrBlank()) file.copy(etag = response.etag) else file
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

    private data class HttpResult(val body: String, val etag: String?)

    private suspend fun request(
        method: String,
        url: String,
        token: String,
        contentType: String? = null,
        body: String? = null,
        ifMatchEtag: String? = null,
    ): HttpResult = checkNotNull(
        requestWithNotFound(method, url, token, contentType, body, ifMatchEtag),
    ) { "Drive request returned no body for $method $url" }

    private suspend fun requestWithNotFound(
        method: String,
        url: String,
        token: String,
        contentType: String? = null,
        body: String? = null,
        ifMatchEtag: String? = null,
        allowNotFound: Boolean = false,
    ): HttpResult? {
        var attempt = 0
        var backoff = initialBackoffMs
        while (true) {
            attempt++
            val connection = open(method, url, token, contentType, ifMatchEtag)
            var retryDelayMs: Long? = null
            try {
                if (body != null) {
                    connection.doOutput = true
                    OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { it.write(body) }
                }
                val code = connection.responseCode
                when {
                    code in 200..299 -> return HttpResult(connection.readBody(), connection.getHeaderField("ETag"))
                    code == HttpURLConnection.HTTP_NOT_FOUND && allowNotFound -> return null
                    shouldRetry(code, attempt) -> retryDelayMs = retryDelay(connection, backoff)
                    else -> errorHttp(connection, method, url)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: DriveHttpException) {
                throw e
            } catch (e: Exception) {
                if (attempt >= maxRetries) throw e
                retryDelayMs = backoff
            } finally {
                connection.disconnect()
            }
            delay(checkNotNull(retryDelayMs))
            backoff = (backoff * 2).coerceAtMost(MAX_BACKOFF_MS)
        }
    }

    private fun shouldRetry(code: Int, attempt: Int): Boolean {
        if (attempt >= maxRetries) return false
        return code == HttpURLConnection.HTTP_CLIENT_TIMEOUT || code == 429 || code >= 500
    }

    private fun retryDelay(connection: HttpURLConnection, fallback: Long): Long {
        val seconds = connection.getHeaderField("Retry-After")?.trim()?.toLongOrNull()
        return if (seconds == null) fallback else (seconds * 1_000L).coerceIn(0L, MAX_RETRY_AFTER_MS)
    }

    private fun open(
        method: String,
        url: String,
        token: String,
        contentType: String? = null,
        ifMatchEtag: String? = null,
    ): HttpURLConnection {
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
        if (!ifMatchEtag.isNullOrBlank()) connection.setRequestProperty("If-Match", ifMatchEtag)
        return connection
    }

    private fun errorHttp(connection: HttpURLConnection, method: String, url: String): Nothing {
        val code = connection.responseCode
        if (code == HttpURLConnection.HTTP_UNAUTHORIZED || code == HttpURLConnection.HTTP_FORBIDDEN) {
            accessTokenProvider.clearAccessToken()
        }
        if (code == 409 || code == HttpURLConnection.HTTP_PRECON_FAILED) {
            throw DriveConflictException("Drive rejected the write because the document changed (HTTP $code).")
        }
        val body = runCatching { connection.errorStream?.bufferedReader()?.use(BufferedReader::readText) }
            .getOrNull()
            ?.take(MAX_ERROR_BODY_CHARS)
        val detail = listOfNotNull(method, safeUrl(url), body?.takeIf { it.isNotBlank() }).joinToString(" ")
        throw DriveHttpException(code, "Drive request failed with HTTP $code: $detail", retryDelay(connection, 0L).takeIf { it > 0 })
    }

    private fun safeUrl(url: String): String = url.substringBefore("?")

    private fun refFor(file: DriveFile, document: LibraryDocument): RemoteDocumentRef {
        return RemoteDocumentRef(
            fileId = file.id,
            etag = file.etag,
            modifiedTime = file.modifiedTime,
            checksum = document.checksum?.value,
        )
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
        @SerialName("etag")
        val etag: String? = null,
    )

    private companion object {
        // `etag` is intentionally omitted: Drive v3 may reject it in fields, and we read ETag from HTTP headers.
        const val FILE_FIELDS = "id,name,modifiedTime,md5Checksum,size"
        // files.list returns a FileList resource, so file fields must be nested under `files(...)`.
        const val FILE_LIST_FIELDS = "files($FILE_FIELDS)"
        const val MAX_BACKOFF_MS = 30_000L
        const val MAX_RETRY_AFTER_MS = 30_000L
        const val MAX_ERROR_BODY_CHARS = 4_000
        const val DEFAULT_FILE_NAME = "library.json"
        const val DEFAULT_BASE_URL = "https://www.googleapis.com/drive/v3"
        const val DEFAULT_UPLOAD_BASE_URL = "https://www.googleapis.com/upload/drive/v3"
    }
}
