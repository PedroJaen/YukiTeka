package com.yukiteka.shared.sync

import com.yukiteka.shared.json.LibraryChecksum
import com.yukiteka.shared.model.Checksum
import com.yukiteka.shared.model.LibraryDocument
import com.yukiteka.shared.model.Publication
import com.yukiteka.shared.model.PublicationKind
import com.yukiteka.shared.model.PublicationType
import com.yukiteka.shared.model.ReadingStatus
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class SyncOrchestratorTest {
    private val now = 1765713600000L // 2026-12-14T12:00:00Z
    private val baseTime = Instant.parse("2026-12-10T10:00:00Z")
    private val localTime = Instant.parse("2026-12-11T10:00:00Z")
    private val remoteTime = Instant.parse("2026-12-11T11:00:00Z")

    @Test
    fun uploadsLocalWhenNoRemote() = runBlocking {
        val local = library(pub("1", "Dune", 1, localTime))
        val remote = FakeRemote()
        val store = FakeStore()
        val orchestrator = SyncOrchestrator(remote, store)

        val result = orchestrator.sync(SyncRequest(local, "android", now))

        assertTrue(result.uploaded)
        assertEquals(1, remote.writes)
        assertNotNull(remote.snapshot)
        assertEquals("Dune", result.merged.publications.single().title)
        assertEquals("file-1", result.metadata.lastRemote.fileId)
        assertNotNull(store.lastSyncedSnapshot)
    }

    @Test
    fun downloadsRemoteWhenLocalUnchanged() = runBlocking {
        val base = library(pub("1", "Dune", 1, baseTime))
        val remoteDoc = withChecksum(library(pub("1", "Dune", 2, remoteTime).copy(title = "Remote")))
        val remote = FakeRemote(snapshot = RemoteLibrarySnapshot(RemoteDocumentRef(fileId = "file-1", checksum = remoteDoc.checksum?.value), remoteDoc))
        val store = FakeStore(metadata = SyncMetadata(deviceId = "android"), lastSyncedSnapshot = base)
        val orchestrator = SyncOrchestrator(remote, store)

        val result = orchestrator.sync(SyncRequest(base, "android", now))

        assertFalse(result.uploaded)
        assertEquals("Remote", result.merged.publications.single().title)
        assertEquals(0, remote.writes)
    }

    @Test
    fun mergesAndUploadsWhenBothChanged() = runBlocking {
        val basePub = pub("1", "Dune", 1, baseTime)
        val local = library(basePub.copy(notes = "local", revision = 2, updatedAt = localTime))
        val remoteDoc = withChecksum(library(basePub.copy(rating = 5, revision = 2, updatedAt = remoteTime)))
        val remote = FakeRemote(snapshot = RemoteLibrarySnapshot(RemoteDocumentRef(fileId = "file-1", checksum = remoteDoc.checksum?.value), remoteDoc))
        val store = FakeStore(metadata = SyncMetadata(deviceId = "android"), lastSyncedSnapshot = library(basePub))
        val orchestrator = SyncOrchestrator(remote, store)

        val result = orchestrator.sync(SyncRequest(local, "android", now))

        assertTrue(result.uploaded)
        assertEquals(1, remote.writes)
        val merged = result.merged.publications.single()
        assertEquals("local", merged.notes)
        assertEquals(5, merged.rating)
    }

    @Test
    fun conflictDetailsIncludeBothTitles() = runBlocking {
        val basePub = pub("1", "Dune", 1, baseTime)
        val local = library(basePub.copy(title = "Local Dune", revision = 2, updatedAt = localTime))
        val remoteDoc = withChecksum(library(basePub.copy(title = "Remote Dune", revision = 2, updatedAt = remoteTime)))
        val remote = FakeRemote(snapshot = RemoteLibrarySnapshot(RemoteDocumentRef(fileId = "file-1", checksum = remoteDoc.checksum?.value), remoteDoc))
        val store = FakeStore(metadata = SyncMetadata(deviceId = "android"), lastSyncedSnapshot = library(basePub))
        val orchestrator = SyncOrchestrator(remote, store)

        val result = orchestrator.sync(SyncRequest(local, "android", now))

        assertEquals(1, result.conflicts)
        val conflict = result.conflictDetails.single()
        assertEquals("Local Dune", conflict.keptTitle)
        assertEquals("Remote Dune", conflict.conflictCopyTitle)
        assertEquals(ConflictReason.BOTH_MODIFIED, conflict.reason)
    }

    @Test(expected = SyncException::class)
    fun rejectsInvalidRemoteChecksum() {
        runBlocking {
            val bad = library(pub("1", "Dune", 1, remoteTime)).copy(checksum = Checksum("SHA-256", "bad"))
            val remote = FakeRemote(snapshot = RemoteLibrarySnapshot(RemoteDocumentRef(fileId = "file-1"), bad))
            val store = FakeStore()
            val orchestrator = SyncOrchestrator(remote, store)

            orchestrator.sync(SyncRequest(library(), "android", now))
        }
    }

    private class FakeRemote(var snapshot: RemoteLibrarySnapshot? = null) : SyncRemoteGateway {
        var writes: Int = 0
        override suspend fun read(): RemoteLibrarySnapshot? = snapshot
        override suspend fun write(document: LibraryDocument, expected: RemoteDocumentRef?): RemoteDocumentRef {
            writes++
            val ref = RemoteDocumentRef(fileId = expected?.fileId ?: "file-1", checksum = document.checksum?.value)
            snapshot = RemoteLibrarySnapshot(ref, document)
            return ref
        }
    }

    private class FakeStore(
        var metadata: SyncMetadata? = null,
        var lastSyncedSnapshot: LibraryDocument? = null,
    ) : SyncStateStore {
        override suspend fun readMetadata(): SyncMetadata? = metadata
        override suspend fun writeMetadata(metadata: SyncMetadata) { this.metadata = metadata }
        override suspend fun readLastSyncedSnapshot(): LibraryDocument? = lastSyncedSnapshot
        override suspend fun writeLastSyncedSnapshot(document: LibraryDocument?) { lastSyncedSnapshot = document }
    }

    private fun library(vararg publications: Publication): LibraryDocument {
        return LibraryDocument(
            libraryId = "library-1",
            createdAt = baseTime,
            updatedAt = publications.maxOfOrNull { it.updatedAt } ?: baseTime,
            publications = publications.toList(),
        )
    }

    private fun withChecksum(document: LibraryDocument): LibraryDocument {
        return document.copy(checksum = Checksum("SHA-256", LibraryChecksum.compute(document.publications)))
    }

    private fun pub(id: String, title: String, revision: Int, updatedAt: Instant): Publication {
        return Publication(
            id = id,
            title = title,
            type = PublicationType.BOOK,
            kind = PublicationKind.SINGLE,
            status = ReadingStatus.UNREAD,
            createdAt = baseTime,
            updatedAt = updatedAt,
            revision = revision,
        )
    }
}
