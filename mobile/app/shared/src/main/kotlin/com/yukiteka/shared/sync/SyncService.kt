package com.yukiteka.shared.sync

interface SyncService {
    suspend fun synchronize(): SyncResult
}

sealed interface SyncResult {
    data class Success(
        val uploaded: Boolean,
        val downloaded: Boolean,
    ) : SyncResult

    data class Failure(val error: SyncError) : SyncResult
}

sealed interface SyncError {
    data object NotAuthenticated : SyncError
    data object Offline : SyncError
    data class Remote(val message: String) : SyncError
    data class CorruptRemote(val message: String) : SyncError
    data class Conflict(val conflictingIds: List<String>) : SyncError
}
