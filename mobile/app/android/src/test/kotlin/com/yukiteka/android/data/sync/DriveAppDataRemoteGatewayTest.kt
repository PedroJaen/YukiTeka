package com.yukiteka.android.data.sync

import com.sun.net.httpserver.HttpServer
import com.yukiteka.shared.model.LibraryDocument
import com.yukiteka.shared.model.Publication
import com.yukiteka.shared.model.PublicationKind
import com.yukiteka.shared.model.PublicationType
import com.yukiteka.shared.model.ReadingStatus
import com.yukiteka.shared.sync.RemoteDocumentRef
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.net.InetSocketAddress
import java.time.Instant
import java.util.concurrent.atomic.AtomicInteger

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
            respond(exchange, 200, """{"files":[]}""")
        }

        val result = gateway().read()

        assertNull(result)
    }

    @Test
    fun listRequestUsesFileListFields() = runBlocking {
        var seenUri = ""
        server.createContext("/files") { exchange ->
            seenUri = exchange.requestURI.toString()
            respond(exchange, 200, """{"files":[]}""")
        }

        assertNull(gateway().read())

        assertTrue(seenUri.contains("fields=files(id,name,modifiedTime,md5Checksum,size)"))
        assertFalse(seenUri.contains("fields=id,"))
    }

    @Test
    fun writeCreatesAndReadReturnsDocument() = runBlocking {
        var stored: String? = null
        val seenUris = mutableListOf<String>()
        server.createContext("/files") { exchange ->
            val method = exchange.requestMethod
            val uri = exchange.requestURI.toString()
            seenUris += uri
            when {
                method == "GET" && uri.contains("spaces=appDataFolder") -> {
                    val body = if (stored == null) """{"files":[]}""" else """{"files":[{"id":"file-1","name":"library.json","modifiedTime":"2026-12-14T12:00:00Z"}]}"""
                    respond(exchange, 200, body)
                }
                method == "GET" && uri.endsWith("/files/file-1?fields=id,name,modifiedTime,md5Checksum,size") -> {
                    exchange.responseHeaders.set("ETag", "\"etag-1\"")
                    respond(exchange, 200, """{"id":"file-1","name":"library.json","modifiedTime":"2026-12-14T12:00:00Z"}""")
                }
                method == "GET" && uri.contains("alt=media") -> {
                    exchange.responseHeaders.set("ETag", "\"etag-1\"")
                    respond(exchange, 200, stored ?: "")
                }
                method == "POST" && uri.contains("uploadType=multipart") -> {
                    stored = extractPayload(exchange.requestBody.readBytes().toString(Charsets.UTF_8))
                    exchange.responseHeaders.set("ETag", "\"etag-1\"")
                    respond(exchange, 200, """{"id":"file-1","name":"library.json","modifiedTime":"2026-12-14T12:00:00Z"}""")
                }
                else -> respond(exchange, 404, """{"error":"not found"}""")
            }
        }

        val gateway = gateway()
        val doc = sampleDocument()

        val ref = gateway.write(doc, null)
        val snapshot = gateway.read()

        assertEquals("file-1", ref.fileId)
        assertEquals("\"etag-1\"", ref.etag)
        assertEquals(doc, snapshot?.document)
        assertTrue(seenUris.none { it.contains("fields=") && it.contains("etag") })
    }

    @Test
    fun retriesServerErrorAndSucceeds() = runBlocking {
        val attempts = AtomicInteger()
        server.createContext("/files") { exchange ->
            if (attempts.incrementAndGet() == 1) {
                respond(exchange, 503, """{"error":"temporarily unavailable"}""")
            } else {
                respond(exchange, 200, """{"files":[]}""")
            }
        }

        assertNull(gateway().read())
        assertEquals(2, attempts.get())
    }

    @Test
    fun retriesRateLimitAndSucceeds() = runBlocking {
        val uploads = AtomicInteger()
        server.createContext("/files") { exchange ->
            val method = exchange.requestMethod
            val uri = exchange.requestURI.toString()
            when {
                method == "GET" && uri.contains("spaces=appDataFolder") -> respond(exchange, 200, """{"files":[]}""")
                method == "POST" && uri.contains("uploadType=multipart") -> {
                    exchange.requestBody.readBytes()
                    if (uploads.incrementAndGet() == 1) {
                        exchange.responseHeaders.set("Retry-After", "0")
                        respond(exchange, 429, """{"error":"rate limit"}""")
                    } else {
                        respond(exchange, 200, """{"id":"file-1","etag":"etag-1"}""")
                    }
                }
                else -> respond(exchange, 404, """{"error":"not found"}""")
            }
        }

        val ref = gateway().write(sampleDocument(), null)

        assertEquals("file-1", ref.fileId)
        assertEquals(2, uploads.get())
    }

    @Test
    fun conflictIsSurfacedWithoutRetry() = runBlocking {
        val patches = AtomicInteger()
        server.createContext("/files") { exchange ->
            val method = exchange.requestMethod
            val uri = exchange.requestURI.toString()
            when {
                method == "GET" && uri.contains("/files/file-1") -> {
                    respond(exchange, 200, """{"id":"file-1","name":"library.json","etag":"server-etag"}""")
                }
                exchange.requestHeaders.getFirst("X-HTTP-Method-Override") == "PATCH" -> {
                    exchange.requestBody.readBytes()
                    patches.incrementAndGet()
                    respond(exchange, 409, """{"error":"conflict"}""")
                }
                else -> respond(exchange, 404, """{"error":"not found"}""")
            }
        }

        val error = runCatching {
            gateway().write(sampleDocument(), RemoteDocumentRef(fileId = "file-1", etag = "local-etag"))
        }.exceptionOrNull()

        assertTrue(error is DriveConflictException)
        assertEquals(1, patches.get())
    }

    @Test
    fun authorizationErrorClearsStoredToken() = runBlocking {
        val tokenProvider = FakeTokenProvider()
        server.createContext("/files") { exchange -> respond(exchange, 401, """{"error":"unauthorized"}""") }

        val error = runCatching { gateway(tokenProvider).read() }.exceptionOrNull()

        assertTrue(error is DriveHttpException)
        assertEquals(401, (error as DriveHttpException).statusCode)
        assertTrue(tokenProvider.cleared)
    }

    @Test
    fun errorBodyIsAvailableForCopying() = runBlocking {
        val marker = "END_OF_DRIVE_ERROR"
        val body = """{"error":{"message":"${"A".repeat(250)}$marker"}}"""
        server.createContext("/files") { exchange -> respond(exchange, 400, body) }

        val error = runCatching { gateway().read() }.exceptionOrNull()

        assertTrue(error is DriveHttpException)
        val message = (error as DriveHttpException).message.orEmpty()
        assertTrue(message.contains(marker))
        assertTrue(message.contains("GET $baseUrl/files"))
        assertFalse(message.contains("q="))
    }

    @Test
    fun networkWorkRunsOnConfiguredDispatcher() = runBlocking {
        val tokenProvider = FakeTokenProvider()
        server.createContext("/files") { exchange -> respond(exchange, 200, """{"files":[]}""") }

        gateway(tokenProvider, ioDispatcher = Dispatchers.Default).read()

        assertEquals(1, tokenProvider.accessedThreads.size)
        assertTrue(tokenProvider.accessedThreads.single().startsWith("DefaultDispatcher"))
    }

    private fun gateway(
        tokenProvider: AccessTokenProvider = FakeTokenProvider(),
        ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    ): DriveAppDataRemoteGateway {
        return DriveAppDataRemoteGateway(
            accessTokenProvider = tokenProvider,
            baseUrl = baseUrl,
            uploadBaseUrl = baseUrl,
            initialBackoffMs = 0,
            ioDispatcher = ioDispatcher,
        )
    }

    private fun sampleDocument(): LibraryDocument = LibraryDocument(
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

    private class FakeTokenProvider : AccessTokenProvider {
        var cleared = false
            private set
        val accessedThreads = mutableListOf<String>()

        override suspend fun getAccessToken(): String {
            accessedThreads += Thread.currentThread().name
            return "test-token"
        }

        override fun clearAccessToken() {
            cleared = true
        }
    }

    private fun respond(exchange: com.sun.net.httpserver.HttpExchange, code: Int, body: String) {
        val bytes = body.toByteArray()
        exchange.sendResponseHeaders(code, bytes.size.toLong())
        exchange.responseBody.use { it.write(bytes) }
    }

    private fun extractPayload(multipart: String): String {
        val parts = multipart.split("--yukiteka-sync-boundary")
        val contentPart = parts.firstOrNull { it.contains("\"format\"") || it.contains("\"libraryId\"") }
            ?: error("No content part found")
        val start = contentPart.indexOf('{')
        val end = contentPart.lastIndexOf('}')
        return contentPart.substring(start, end + 1)
    }
}
