package com.yukiteka.android.data.sync

import com.yukiteka.shared.sync.LibraryMergeEngine
import com.yukiteka.shared.sync.SyncOrchestrator
import com.yukiteka.shared.sync.SyncRemoteGateway
import com.yukiteka.shared.sync.SyncRequest
import com.yukiteka.shared.sync.SyncRunResult
import com.yukiteka.shared.sync.SyncStateStore
import java.time.Instant
import java.util.UUID
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class AndroidSyncCoordinator(
    private val localStore: LocalLibrarySyncStore,
    private val remote: SyncRemoteGateway,
    private val stateStore: SyncStateStore,
    private val deviceIdProvider: () -> String = { "android" },
    private val nowProvider: () -> Instant = { Instant.now() },
    private val libraryIdProvider: () -> String = { UUID.randomUUID().toString() },
    mergeEngine: LibraryMergeEngine = LibraryMergeEngine(),
) {
    private val orchestrator = SyncOrchestrator(remote, stateStore, mergeEngine)
    private val mutex = Mutex()

    suspend fun sync(): SyncRunResult = mutex.withLock {
        val now = nowProvider()
        val metadata = stateStore.readMetadata()
        val libraryId = metadata?.libraryId ?: libraryIdProvider()
        val local = localStore.snapshotLibrary(
            libraryId = libraryId,
            createdAt = metadata?.lastSyncedAt ?: now,
            now = now,
        )
        // Safety backup of local state before applying a merged result.
        stateStore.writeBackupSnapshot(local, "pre-sync-${now.toEpochMilli()}")
        val result = orchestrator.sync(
            SyncRequest(
                local = local,
                deviceId = deviceIdProvider(),
                nowEpochMillis = now.toEpochMilli(),
            ),
        )
        localStore.replaceAll(result.merged.publications)
        // Ensure metadata keeps libraryId if it was newly created.
        if (result.metadata.libraryId == null) {
            stateStore.writeMetadata(result.metadata.copy(libraryId = libraryId))
        }
        result
    }
}
