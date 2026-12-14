package com.yukiteka.android.data.sync

import com.sun.net.httpserver.HttpServer
import com.yukiteka.shared.model.LibraryDocument
import com.yukiteka.shared.model.Publication
import com.yukiteka.shared.model.PublicationKind
import com.yukiteka.shared.model.PublicationType
import com.yukiteka.shared.model.ReadingStatus
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.net.InetSocketAddress
import java.time.Instant

class DriveAppDataRemoteGatewayTest {
    private lateinit var server: HttpServer
    private lateinit var baseUrl: String
    private val now = Instant.parse("2026-12-14T12:00:00Z")

    @Before
    fun setUp() {
        server = HttpServer.create(InetSocketAddress(0), 0)
        server.start()
        baseUrl = "http://127.0.0.1:${server.address.port}"
    }

    @After
    fun tearDown() {
        server.stop(0)
    }

    @Test
    fun readReturnsNullWhenNoFile() = runBlocking {
        server.createContext("/files") { exchange ->
            val body = """{"files":[]}"""
            exchange.sendResponseHeaders(200, body.toByteArray().size.toLong())
            exchange.responseBody.use { it.write(body.toByteArray()) }
        }
        val gateway = gateway()

        val result = gateway.read()

        assertNull(result)
    }

    @Test
    fun writeCreatesAndReadReturnsDocument() = runBlocking {
        var stored: String? = null
        server.createContext("/files") { exchange ->
            val method = exchange.requestMethod
            val uri = exchange.requestURI.toString()
            when {
                method == "GET" && uri.contains("spaces=appDataFolder") -> {
                    val body = if (stored == null) """{"files":[]}""" else """{"files":[{"id":"file-1","name":"library.json","modifiedTime":"2026-12-14T12:00:00Z"}]}"""
                    respond(exchange, 200, body)
                }
                method == "GET" && uri.contains("alt=media") -> {
                    respond(exchange, 200, stored ?: "")
                }
                method == "POST" && uri.contains("uploadType=multipart") -> {
                    stored = extractPayload(exchange.requestBody.readBytes().toString(Charsets.UTF_8))
                    respond(exchange, 200, """{"id":"file-1","name":"library.json","modifiedTime":"2026-12-14T12:00:00Z"}""")
                }
                else -> respond(exchange, 404, """{"error":"not found"}""")
            }
        }

        val gateway = gateway()
        val doc = LibraryDocument(
            libraryId = "lib-1",
            createdAt = now,
            updatedAt = now,
            publications = listOf(
                Publication(
                    id = "11111111-2222-4333-8444-555555555555",
                    title = "Dune",
                    type = PublicationType.BOOK,
                    kind = PublicationKind.SINGLE,
                    status = ReadingStatus.UNREAD,
                    createdAt = now,
                    updatedAt = now,
                    revision = 1,
                ),
            ),
        )

        val ref = gateway.write(doc, null)
        val snapshot = gateway.read()

        assertEquals("file-1", ref.fileId)
        assertEquals(doc, snapshot?.document)
    }

    private fun gateway(): DriveAppDataRemoteGateway {
        return DriveAppDataRemoteGateway(
            accessTokenProvider = object : AccessTokenProvider {
                override suspend fun getAccessToken(): String = "test-token"
            },
            baseUrl = baseUrl,
            uploadBaseUrl = baseUrl,
        )
    }

    private fun respond(exchange: com.sun.net.httpserver.HttpExchange, code: Int, body: String) {
        val bytes = body.toByteArray()
        exchange.sendResponseHeaders(code, bytes.size.toLong())
        exchange.responseBody.use { it.write(bytes) }
    }

    private fun extractPayload(multipart: String): String {
        // Payload is the JSON body in the second multipart part.
        val parts = multipart.split("--yukiteka-sync-boundary")
        val contentPart = parts.firstOrNull { it.contains("\"format\"") || it.contains("\"libraryId\"") }
            ?: error("No content part found")
        val start = contentPart.indexOf('{')
        val end = contentPart.lastIndexOf('}')
        return contentPart.substring(start, end + 1)
    }
}
