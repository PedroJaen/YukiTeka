package com.yukiteka.shared.sync

import com.yukiteka.shared.model.LibraryDocument

interface SyncRemoteGateway {
    suspend fun read(): RemoteLibrarySnapshot?
    suspend fun write(document: LibraryDocument, expected: RemoteDocumentRef?): RemoteDocumentRef
}

interface SyncStateStore {
    suspend fun readMetadata(): SyncMetadata?
    suspend fun writeMetadata(metadata: SyncMetadata)
    suspend fun readLastSyncedSnapshot(): LibraryDocument?
    suspend fun writeLastSyncedSnapshot(document: LibraryDocument?)
    suspend fun writeBackupSnapshot(document: LibraryDocument, name: String) {}
}

data class SyncRequest(
    val local: LibraryDocument,
    val deviceId: String,
    val nowEpochMillis: Long,
)

data class SyncRunResult(
    val merged: LibraryDocument,
    val metadata: SyncMetadata,
    val uploaded: Boolean,
    val downloaded: Boolean,
    val conflicts: Int,
    val remote: RemoteDocumentRef?,
    val conflictDetails: List<PublicationConflict> = emptyList(),
)
