package com.yukiteka.android.data.sync

import com.yukiteka.shared.model.LibraryDocument
import com.yukiteka.shared.model.Publication
import com.yukiteka.shared.model.PublicationKind
import com.yukiteka.shared.model.PublicationType
import com.yukiteka.shared.model.ReadingStatus
import com.yukiteka.shared.sync.RemoteDocumentRef
import com.yukiteka.shared.sync.SyncMetadata
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.File
import java.time.Instant
import kotlin.io.path.createTempDirectory

class FileSyncStateStoreTest {
    private val now = Instant.parse("2026-12-14T12:00:00Z")

    @Test
    fun metadataRoundTrip() = runBlocking {
        val dir = createTempDirectory().toFile()
        val store = FileSyncStateStore(dir)
        val metadata = SyncMetadata(
            deviceId = "android-1",
            lastSyncedAt = now,
            lastRemote = RemoteDocumentRef(fileId = "file-1", etag = "etag-1", checksum = "abc"),
            lastSyncedDocumentChecksum = "abc",
        )

        store.writeMetadata(metadata)

        assertEquals(metadata, store.readMetadata())
    }

    @Test
    fun snapshotRoundTrip() = runBlocking {
        val dir = createTempDirectory().toFile()
        val store = FileSyncStateStore(dir)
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

        store.writeLastSyncedSnapshot(doc)

        assertEquals(doc, store.readLastSyncedSnapshot())
    }

    @Test
    fun missingFilesReturnNull() = runBlocking {
        val dir = createTempDirectory().toFile()
        val store = FileSyncStateStore(dir)

        assertNull(store.readMetadata())
        assertNull(store.readLastSyncedSnapshot())
    }

    @Test
    fun backupSnapshotIsWritten() = runBlocking {
        val dir = createTempDirectory().toFile()
        val store = FileSyncStateStore(dir)
        val doc = LibraryDocument(
            libraryId = "lib-1",
            createdAt = now,
            updatedAt = now,
            publications = emptyList(),
        )

        store.writeBackupSnapshot(doc, "pre-sync-123")

        val backup = File(dir, "backups/pre-sync-123.json")
        assertEquals(true, backup.exists())
    }
}
