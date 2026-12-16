package com.yukiteka.android.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yukiteka.android.data.sync.AndroidSyncCoordinator
import com.yukiteka.android.data.sync.DriveConflictException
import com.yukiteka.android.data.sync.DriveHttpException
import com.yukiteka.android.data.sync.DriveNotConnectedException
import com.yukiteka.shared.json.LibraryJsonException
import com.yukiteka.shared.model.Publication
import com.yukiteka.shared.model.PublicationType
import com.yukiteka.shared.model.ReadingStatus
import com.yukiteka.shared.query.PublicationQuery
import com.yukiteka.shared.query.PublicationSort
import com.yukiteka.shared.repository.PublicationRepository
import com.yukiteka.shared.sync.PublicationConflict
import com.yukiteka.shared.sync.SyncException
import com.yukiteka.shared.sync.SyncRunResult
import java.io.IOException
import kotlinx.serialization.SerializationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LibraryUiState(
    val query: PublicationQuery = PublicationQuery(),
    val publications: List<Publication> = emptyList(),
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val isSyncing: Boolean = false,
    val syncStatus: SyncStatusMessage? = null,
    val canSync: Boolean = false,
    val isDriveSyncing: Boolean = false,
    val driveSyncStatus: SyncStatusMessage? = null,
    val canSyncDrive: Boolean = false,
) {
    val hasActiveFilters: Boolean
        get() = query.search.isNotBlank() ||
            query.types.isNotEmpty() ||
            query.statuses.isNotEmpty()
}

enum class SyncFailure {
    NONE,
    AUTHORIZATION,
    REMOTE_CONFLICT,
    NETWORK,
    INVALID_DATA,
    UNKNOWN,
}

data class SyncStatusMessage(
    val success: Boolean,
    val conflicts: Int = 0,
    val conflictDetails: List<PublicationConflict> = emptyList(),
    val failure: SyncFailure = SyncFailure.NONE,
    val detail: String? = null,
)

internal fun syncStatusFrom(result: Result<SyncRunResult>): SyncStatusMessage {
    return result.fold(
        onSuccess = { run ->
            SyncStatusMessage(
                success = true,
                conflicts = run.conflicts,
                conflictDetails = run.conflictDetails,
            )
        },
        onFailure = { error ->
            SyncStatusMessage(
                success = false,
                failure = classifySyncFailure(error),
                detail = syncFailureDetail(error),
            )
        },
    )
}

internal fun classifySyncFailure(error: Throwable): SyncFailure = when {
    error is DriveNotConnectedException -> SyncFailure.AUTHORIZATION
    error is DriveHttpException && (error.statusCode == 401 || error.statusCode == 403) -> SyncFailure.AUTHORIZATION
    error is DriveConflictException -> SyncFailure.REMOTE_CONFLICT
    error is IOException -> SyncFailure.NETWORK
    error is SyncException -> SyncFailure.INVALID_DATA
    error is LibraryJsonException -> SyncFailure.INVALID_DATA
    error is SerializationException -> SyncFailure.INVALID_DATA
    else -> SyncFailure.UNKNOWN
}

internal fun syncFailureDetail(error: Throwable): String {
    val type = error::class.simpleName ?: "Error"
    return when (error) {
        is DriveHttpException -> "$type HTTP ${error.statusCode}: ${error.message.orEmpty()}"
        else -> type
    }
}

class LibraryViewModel(
    private val repository: PublicationRepository,
    private val syncCoordinator: AndroidSyncCoordinator? = null,
    private val driveSyncCoordinator: AndroidSyncCoordinator? = null,
) : ViewModel() {
    private val queryState = MutableStateFlow(PublicationQuery())
    private val retryTrigger = MutableStateFlow(0)
    private val syncState = MutableStateFlow(SyncUiState(canSync = syncCoordinator != null, canSyncDrive = driveSyncCoordinator != null))

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<LibraryUiState> = combine(
        combine(queryState, retryTrigger) { query, _ -> query }
            .flatMapLatest { query ->
                repository.observe(query)
                    .map { publications ->
                        LibraryUiState(
                            query = query,
                            publications = publications,
                            isLoading = false,
                            hasError = false,
                        )
                    }
                    .onStart {
                        emit(LibraryUiState(query = query, isLoading = true))
                    }
                    .catch {
                        emit(LibraryUiState(query = query, isLoading = false, hasError = true))
                    }
            },
        syncState,
    ) { base, sync ->
        base.copy(
            isSyncing = sync.isSyncing,
            syncStatus = sync.status,
            canSync = sync.canSync,
            isDriveSyncing = sync.isDriveSyncing,
            driveSyncStatus = sync.driveStatus,
            canSyncDrive = sync.canSyncDrive,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LibraryUiState(canSync = syncCoordinator != null),
    )

    fun setSearch(value: String) {
        queryState.update { it.copy(search = value) }
    }

    fun toggleType(type: PublicationType) {
        queryState.update { query ->
            query.copy(types = query.types.toggle(type))
        }
    }

    fun toggleStatus(status: ReadingStatus) {
        queryState.update { query ->
            query.copy(statuses = query.statuses.toggle(status))
        }
    }

    fun setSort(sort: PublicationSort) {
        queryState.update { it.copy(sort = sort) }
    }

    fun clearFilters() {
        queryState.update { it.copy(search = "", types = emptySet(), statuses = emptySet()) }
    }

    fun retry() {
        retryTrigger.update { it + 1 }
    }

    fun syncNow() {
        val coordinator = syncCoordinator ?: return
        if (syncState.value.isSyncing) return
        viewModelScope.launch(Dispatchers.IO) {
            syncState.update { it.copy(isSyncing = true, status = null) }
            val status = syncStatusFrom(runCatching { coordinator.sync() })
            syncState.update { it.copy(isSyncing = false, status = status) }
        }
    }

    fun clearSyncStatus() {
        syncState.update { it.copy(status = null) }
    }

    fun syncDriveNow(onAuthError: () -> Unit = {}) {
        val coordinator = driveSyncCoordinator ?: return
        if (syncState.value.isDriveSyncing) return
        viewModelScope.launch(Dispatchers.IO) {
            syncState.update { it.copy(isDriveSyncing = true, driveStatus = null) }
            val result = runCatching { coordinator.sync() }
            val status = syncStatusFrom(result)
            if (status.failure == SyncFailure.AUTHORIZATION) onAuthError()
            syncState.update { it.copy(isDriveSyncing = false, driveStatus = status) }
        }
    }

    fun clearDriveSyncStatus() {
        syncState.update { it.copy(driveStatus = null) }
    }

    private fun <T> Set<T>.toggle(value: T): Set<T> =
        if (contains(value)) this - value else this + value

    private data class SyncUiState(
        val isSyncing: Boolean = false,
        val status: SyncStatusMessage? = null,
        val canSync: Boolean = false,
        val isDriveSyncing: Boolean = false,
        val driveStatus: SyncStatusMessage? = null,
        val canSyncDrive: Boolean = false,
    )

    class Factory(
        private val repository: PublicationRepository,
        private val syncCoordinator: AndroidSyncCoordinator? = null,
        private val driveSyncCoordinator: AndroidSyncCoordinator? = null,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(LibraryViewModel::class.java)) {
                "Unsupported ViewModel: ${modelClass.name}"
            }
            return LibraryViewModel(repository, syncCoordinator, driveSyncCoordinator) as T
        }
    }
}
