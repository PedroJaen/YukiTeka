package com.yukiteka.android.data.sync

import com.yukiteka.shared.json.LibraryChecksum
import com.yukiteka.shared.model.Checksum
import com.yukiteka.shared.model.LibraryDocument
import com.yukiteka.shared.model.Publication
import com.yukiteka.shared.model.PublicationKind
import com.yukiteka.shared.model.PublicationType
import com.yukiteka.shared.model.ReadingStatus
import com.yukiteka.shared.sync.RemoteDocumentRef
import com.yukiteka.shared.sync.RemoteLibrarySnapshot
import com.yukiteka.shared.sync.SyncRemoteGateway
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import kotlin.io.path.createTempDirectory

class AndroidSyncCoordinatorTest {
    private val now = Instant.parse("2026-12-14T12:00:00Z")

    @Test
    fun uploadsLocalLibraryAndAppliesMergedResult() = runBlocking {
        val localStore = FakeLocalLibrarySyncStore(
            publications = mutableListOf(pub("1", "Dune", 1)),
        )
        val remote = FakeRemote()
        val stateStore = FileSyncStateStore(createTempDirectory().toFile())
        val coordinator = AndroidSyncCoordinator(
            localStore = localStore,
            remote = remote,
            stateStore = stateStore,
            deviceIdProvider = { "android-test" },
            nowProvider = { now },
            libraryIdProvider = { "library-1" },
        )

        val result = coordinator.sync()

        assertTrue(result.uploaded)
        assertEquals(1, remote.writes)
        assertEquals("Dune", localStore.publications.single().title)
        val metadata = stateStore.readMetadata()
        assertNotNull(metadata)
        assertEquals("library-1", metadata?.libraryId)
        assertEquals("android-test", metadata?.deviceId)
        assertNotNull(stateStore.readLastSyncedSnapshot())
    }

    @Test
    fun downloadsRemoteWhenLocalUnchanged() = runBlocking {
        val base = listOf(pub("1", "Dune", 1))
        val remoteDoc = withChecksum(
            LibraryDocument(
                libraryId = "library-1",
                createdAt = now,
                updatedAt = now,
                publications = listOf(pub("1", "Remote Dune", 2)),
            ),
        )
        val localStore = FakeLocalLibrarySyncStore(publications = base.toMutableList())
        val remote = FakeRemote(
            snapshot = RemoteLibrarySnapshot(RemoteDocumentRef(fileId = "file-1", checksum = remoteDoc.checksum?.value), remoteDoc),
        )
        val stateStore = FileSyncStateStore(createTempDirectory().toFile())
        // seed last synced snapshot so merge sees local unchanged
        stateStore.writeLastSyncedSnapshot(
            withChecksum(
                LibraryDocument(
                    libraryId = "library-1",
                    createdAt = now,
                    updatedAt = now,
                    publications = base,
                ),
            ),
        )
        stateStore.writeMetadata(com.yukiteka.shared.sync.SyncMetadata(deviceId = "android-test", libraryId = "library-1"))

        val coordinator = AndroidSyncCoordinator(
            localStore = localStore,
            remote = remote,
            stateStore = stateStore,
            deviceIdProvider = { "android-test" },
            nowProvider = { now },
            libraryIdProvider = { "library-1" },
        )

        val result = coordinator.sync()

        assertEquals(false, result.uploaded)
        assertEquals("Remote Dune", localStore.publications.single().title)
        assertEquals(0, remote.writes)
    }

    private class FakeLocalLibrarySyncStore(
        val publications: MutableList<Publication>,
    ) : LocalLibrarySyncStore {
        override suspend fun snapshotLibrary(libraryId: String, createdAt: Instant, now: Instant): LibraryDocument {
            return LibraryDocument(
                libraryId = libraryId,
                createdAt = createdAt,
                updatedAt = publications.maxOfOrNull { it.updatedAt } ?: now,
                publications = publications.toList(),
            )
        }

        override suspend fun replaceAll(publications: List<Publication>) {
            this.publications.clear()
            this.publications.addAll(publications)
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

    private fun withChecksum(document: LibraryDocument): LibraryDocument {
        return document.copy(checksum = Checksum("SHA-256", LibraryChecksum.compute(document.publications)))
    }

    private fun pub(id: String, title: String, revision: Int): Publication {
        return Publication(
            id = id,
            title = title,
            type = PublicationType.BOOK,
            kind = PublicationKind.SINGLE,
            status = ReadingStatus.UNREAD,
            createdAt = now,
            updatedAt = now,
            revision = revision,
        )
    }
}
