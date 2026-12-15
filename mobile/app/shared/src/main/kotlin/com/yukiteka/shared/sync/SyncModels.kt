package com.yukiteka.shared.sync

import com.yukiteka.shared.model.LibraryDocument
import java.time.Instant

enum class SyncState {
    SYNCED,
    PENDING,
    SYNCING,
    OFFLINE,
    ERROR,
    CONFLICT,
    READ_ONLY,
}

data class RemoteDocumentRef(
    val fileId: String? = null,
    val etag: String? = null,
    val modifiedTime: String? = null,
    val checksum: String? = null,
)

data class SyncMetadata(
    val deviceId: String,
    val libraryId: String? = null,
    val lastSyncedAt: Instant? = null,
    val lastRemote: RemoteDocumentRef = RemoteDocumentRef(),
    val lastSyncedDocumentChecksum: String? = null,
)

data class RemoteLibrarySnapshot(
    val ref: RemoteDocumentRef,
    val document: LibraryDocument,
)

data class MergeStats(
    val uploaded: Int = 0,
    val downloaded: Int = 0,
    val conflicts: Int = 0,
    val deleted: Int = 0,
    val unchanged: Int = 0,
)

data class MergeResult(
    val merged: LibraryDocument,
    val conflicts: List<PublicationConflict> = emptyList(),
    val stats: MergeStats = MergeStats(),
    val needsUpload: Boolean = false,
)

data class PublicationConflict(
    val originalId: String,
    val conflictCopyId: String,
    val reason: ConflictReason,
    val keptTitle: String = "",
    val conflictCopyTitle: String = "",
)

enum class ConflictReason {
    BOTH_MODIFIED,
    LOCAL_MODIFIED_REMOTE_DELETED,
    LOCAL_DELETED_REMOTE_MODIFIED,
    NO_COMMON_BASE,
}
