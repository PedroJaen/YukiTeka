package com.yukiteka.android.data.sync

import com.yukiteka.shared.json.LibraryChecksum
import com.yukiteka.shared.model.Checksum
import com.yukiteka.shared.model.LibraryDocument
import com.yukiteka.shared.model.Publication
import com.yukiteka.shared.model.PublicationKind
import com.yukiteka.shared.model.PublicationType
import com.yukiteka.shared.model.ReadingStatus
import com.yukiteka.shared.sync.LibraryMergeEngine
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

    @Test
    fun twoInstallationsPropagateCreateEditAndDeletion() = runBlocking {
        var clock = now
        val remote = FakeRemote()
        val storeA = FakeLocalLibrarySyncStore(mutableListOf())
        val storeB = FakeLocalLibrarySyncStore(mutableListOf())
        val coordinatorA = coordinator(storeA, remote, "android-a", nowProvider = { clock })
        val coordinatorB = coordinator(storeB, remote, "android-b", nowProvider = { clock })

        storeA.publications.add(pubAt("1", "Dune", 1, clock))
        coordinatorA.sync()
        coordinatorB.sync()
        assertEquals("Dune", storeB.publications.single().title)

        clock = now.plusSeconds(60)
        storeB.publications[0] = storeB.publications[0].copy(title = "Dune B", revision = 2, updatedAt = clock)
        coordinatorB.sync()
        clock = now.plusSeconds(120)
        coordinatorA.sync()
        assertEquals("Dune B", storeA.publications.single().title)

        clock = now.plusSeconds(180)
        storeA.publications[0] = storeA.publications[0].copy(
            deletedAt = clock,
            updatedAt = clock,
            revision = 3,
        )
        coordinatorA.sync()
        clock = now.plusSeconds(240)
        coordinatorB.sync()

        val tombstone = storeB.publications.single()
        assertNotNull(tombstone.deletedAt)
        assertEquals("Dune B", tombstone.title)
    }

    @Test
    fun twoInstallationsKeepBothVersionsOnConflict() = runBlocking {
        var clock = now
        val remote = FakeRemote()
        val storeA = FakeLocalLibrarySyncStore(mutableListOf())
        val storeB = FakeLocalLibrarySyncStore(mutableListOf())
        val coordinatorA = coordinator(storeA, remote, "android-a", nowProvider = { clock })
        val coordinatorB = coordinator(
            store = storeB,
            remote = remote,
            deviceId = "android-b",
            nowProvider = { clock },
            mergeEngine = LibraryMergeEngine(idGenerator = { "conflict-copy-1" }),
        )

        storeA.publications.add(pubAt("1", "Dune", 1, clock))
        coordinatorA.sync()
        coordinatorB.sync()

        clock = now.plusSeconds(60)
        storeA.publications[0] = storeA.publications[0].copy(title = "Dune A", revision = 2, updatedAt = clock)
        coordinatorA.sync()

        clock = now.plusSeconds(120)
        storeB.publications[0] = storeB.publications[0].copy(title = "Dune B", revision = 2, updatedAt = clock)
        val result = coordinatorB.sync()

        assertEquals(1, result.conflicts)
        assertEquals("Dune B", result.conflictDetails.single().keptTitle)
        assertEquals("Dune A", result.conflictDetails.single().conflictCopyTitle)
        val conflictCopy = storeB.publications.single { it.id == "conflict-copy-1" }
        assertEquals("1", conflictCopy.conflictOf)
        assertEquals("Dune A", conflictCopy.title)

        clock = now.plusSeconds(180)
        coordinatorA.sync()
        assertTrue(storeA.publications.any { it.title == "Dune B" })
        assertTrue(storeA.publications.any { it.title == "Dune A" })
    }

    private fun coordinator(
        store: FakeLocalLibrarySyncStore,
        remote: FakeRemote,
        deviceId: String,
        nowProvider: () -> Instant,
        mergeEngine: LibraryMergeEngine = LibraryMergeEngine(),
    ): AndroidSyncCoordinator = AndroidSyncCoordinator(
        localStore = store,
        remote = remote,
        stateStore = FileSyncStateStore(createTempDirectory().toFile()),
        deviceIdProvider = { deviceId },
        nowProvider = nowProvider,
        libraryIdProvider = { "library-1" },
        mergeEngine = mergeEngine,
    )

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

    private fun pub(id: String, title: String, revision: Int): Publication =
        pubAt(id, title, revision, now)

    private fun pubAt(id: String, title: String, revision: Int, updatedAt: Instant): Publication {
        return Publication(
            id = id,
            title = title,
            type = PublicationType.BOOK,
            kind = PublicationKind.SINGLE,
            status = ReadingStatus.UNREAD,
            createdAt = now,
            updatedAt = updatedAt,
            revision = revision,
        )
    }
}
