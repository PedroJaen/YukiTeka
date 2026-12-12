package com.yukiteka.android.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yukiteka.shared.model.Publication
import com.yukiteka.shared.model.PublicationType
import com.yukiteka.shared.model.ReadingStatus
import com.yukiteka.shared.query.PublicationQuery
import com.yukiteka.shared.query.PublicationSort
import com.yukiteka.shared.repository.PublicationRepository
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

data class LibraryUiState(
    val query: PublicationQuery = PublicationQuery(),
    val publications: List<Publication> = emptyList(),
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
) {
    val hasActiveFilters: Boolean
        get() = query.search.isNotBlank() ||
            query.types.isNotEmpty() ||
            query.statuses.isNotEmpty()
}

class LibraryViewModel(
    private val repository: PublicationRepository,
) : ViewModel() {
    private val queryState = MutableStateFlow(PublicationQuery())
    private val retryTrigger = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<LibraryUiState> = combine(queryState, retryTrigger) { query, _ -> query }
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
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = LibraryUiState(),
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

    private fun <T> Set<T>.toggle(value: T): Set<T> =
        if (contains(value)) this - value else this + value

    class Factory(
        private val repository: PublicationRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(LibraryViewModel::class.java)) {
                "Unsupported ViewModel: ${modelClass.name}"
            }
            return LibraryViewModel(repository) as T
        }
    }
}
