package com.yukiteka.android.data.sync

import com.yukiteka.shared.json.LibraryJson
import com.yukiteka.shared.model.LibraryDocument
import com.yukiteka.shared.sync.RemoteDocumentRef
import com.yukiteka.shared.sync.SyncMetadata
import com.yukiteka.shared.sync.SyncStateStore
import java.io.File
import java.time.Instant
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class FileSyncStateStore(
    private val directory: File,
    private val json: Json = Json { ignoreUnknownKeys = true; encodeDefaults = true; explicitNulls = false },
) : SyncStateStore {

    private val metadataFile: File get() = File(directory, "sync-metadata.json")
    private val snapshotFile: File get() = File(directory, "last-synced-library.json")

    override suspend fun readMetadata(): SyncMetadata? {
        if (!metadataFile.exists()) return null
        return runCatching {
            json.decodeFromString(SyncMetadataDto.serializer(), metadataFile.readText()).toDomain()
        }.getOrNull()
    }

    override suspend fun writeMetadata(metadata: SyncMetadata) {
        directory.mkdirs()
        metadataFile.writeText(json.encodeToString(SyncMetadataDto.serializer(), SyncMetadataDto.from(metadata)))
    }

    override suspend fun readLastSyncedSnapshot(): LibraryDocument? {
        if (!snapshotFile.exists()) return null
        return runCatching { LibraryJson.decode(snapshotFile.readText()) }.getOrNull()
    }

    override suspend fun writeLastSyncedSnapshot(document: LibraryDocument?) {
        directory.mkdirs()
        if (document == null) {
            if (snapshotFile.exists()) snapshotFile.delete()
            return
        }
        snapshotFile.writeText(LibraryJson.encode(document))
    }

    override suspend fun writeBackupSnapshot(document: LibraryDocument, name: String) {
        val backupsDir = File(directory, "backups").also { it.mkdirs() }
        val safeName = name.replace(Regex("[^A-Za-z0-9._-]"), "_")
        File(backupsDir, "$safeName.json").writeText(LibraryJson.encode(document))
    }
}

@Serializable
private data class SyncMetadataDto(
    val deviceId: String,
    val libraryId: String? = null,
    val lastSyncedAt: String? = null,
    val lastRemoteFileId: String? = null,
    val lastRemoteEtag: String? = null,
    val lastRemoteModifiedTime: String? = null,
    val lastRemoteChecksum: String? = null,
    val lastSyncedDocumentChecksum: String? = null,
) {
    fun toDomain(): SyncMetadata = SyncMetadata(
        deviceId = deviceId,
        libraryId = libraryId,
        lastSyncedAt = lastSyncedAt?.let(Instant::parse),
        lastRemote = RemoteDocumentRef(
            fileId = lastRemoteFileId,
            etag = lastRemoteEtag,
            modifiedTime = lastRemoteModifiedTime,
            checksum = lastRemoteChecksum,
        ),
        lastSyncedDocumentChecksum = lastSyncedDocumentChecksum,
    )

    companion object {
        fun from(value: SyncMetadata): SyncMetadataDto = SyncMetadataDto(
            deviceId = value.deviceId,
            libraryId = value.libraryId,
            lastSyncedAt = value.lastSyncedAt?.toString(),
            lastRemoteFileId = value.lastRemote.fileId,
            lastRemoteEtag = value.lastRemote.etag,
            lastRemoteModifiedTime = value.lastRemote.modifiedTime,
            lastRemoteChecksum = value.lastRemote.checksum,
            lastSyncedDocumentChecksum = value.lastSyncedDocumentChecksum,
        )
    }
}
