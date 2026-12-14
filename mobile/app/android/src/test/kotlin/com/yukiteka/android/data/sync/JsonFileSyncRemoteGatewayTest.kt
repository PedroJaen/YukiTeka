package com.yukiteka.android.data.sync

import com.yukiteka.shared.model.LibraryDocument
import com.yukiteka.shared.model.Publication
import com.yukiteka.shared.model.PublicationKind
import com.yukiteka.shared.model.PublicationType
import com.yukiteka.shared.model.ReadingStatus
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant
import kotlin.io.path.createTempDirectory

class JsonFileSyncRemoteGatewayTest {
    private val now = Instant.parse("2026-12-14T12:00:00Z")

    @Test
    fun readMissingReturnsNull() = runBlocking {
        val file = createTempDirectory().toFile().resolve("remote-library.json")
        val gateway = JsonFileSyncRemoteGateway(file)

        assertNull(gateway.read())
    }

    @Test
    fun writeThenReadRoundTrip() = runBlocking {
        val file = createTempDirectory().toFile().resolve("remote-library.json")
        val gateway = JsonFileSyncRemoteGateway(file)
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

        assertEquals(file.name, ref.fileId)
        assertEquals(doc, snapshot?.document)
        assertEquals(file.name, snapshot?.ref?.fileId)
    }
}
