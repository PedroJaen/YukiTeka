package com.yukiteka.shared.sync

import com.yukiteka.shared.json.LibraryChecksum
import com.yukiteka.shared.json.LibraryJson
import com.yukiteka.shared.model.Checksum
import com.yukiteka.shared.model.LibraryDocument
import java.time.Instant

class SyncException(message: String, cause: Throwable? = null) : Exception(message, cause)

class SyncOrchestrator(
    private val remote: SyncRemoteGateway,
    private val stateStore: SyncStateStore,
    private val mergeEngine: LibraryMergeEngine = LibraryMergeEngine(),
) {
    suspend fun sync(request: SyncRequest): SyncRunResult {
        val now = Instant.ofEpochMilli(request.nowEpochMillis)
        val metadata = stateStore.readMetadata() ?: SyncMetadata(deviceId = request.deviceId)
        val lastSynced = stateStore.readLastSyncedSnapshot()

        val remoteSnapshot = remote.read()
        if (remoteSnapshot != null) {
            validateRemote(remoteSnapshot.document)
        }

        val merge = mergeEngine.merge(
            local = request.local,
            remote = remoteSnapshot,
            lastSynced = lastSynced,
            now = now,
            deviceId = request.deviceId,
        )

        val mergedWithChecksum = withChecksum(merge.merged)
        var remoteRef = remoteSnapshot?.ref
        var uploaded = false

        if (merge.needsUpload || remoteSnapshot == null) {
            remoteRef = remote.write(mergedWithChecksum, remoteSnapshot?.ref)
            uploaded = true
        }

        val newMetadata = metadata.copy(
            deviceId = request.deviceId,
            libraryId = request.local.libraryId,
            lastSyncedAt = now,
            lastRemote = remoteRef ?: metadata.lastRemote,
            lastSyncedDocumentChecksum = mergedWithChecksum.checksum?.value,
        )
        stateStore.writeLastSyncedSnapshot(mergedWithChecksum)
        stateStore.writeMetadata(newMetadata)

        return SyncRunResult(
            merged = mergedWithChecksum,
            metadata = newMetadata,
            uploaded = uploaded,
            downloaded = merge.stats.downloaded > 0 || (remoteSnapshot != null && !merge.needsUpload),
            conflicts = merge.conflicts.size,
            remote = remoteRef,
            conflictDetails = merge.conflicts,
        )
    }

    private fun validateRemote(document: LibraryDocument) {
        if (document.minReaderVersion > LibraryDocument.CURRENT_MIN_READER_VERSION) {
            throw SyncException(
                "Remote library requires minReaderVersion ${document.minReaderVersion}, but this client supports ${LibraryDocument.CURRENT_MIN_READER_VERSION}.",
            )
        }
        if (!LibraryChecksum.matches(document)) {
            throw SyncException("Remote library checksum is invalid.")
        }
    }

    private fun withChecksum(document: LibraryDocument): LibraryDocument {
        val value = LibraryChecksum.compute(document.publications)
        return document.copy(checksum = Checksum("SHA-256", value))
    }
}
