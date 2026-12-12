package com.yukiteka.android.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yukiteka.shared.model.Publication
import com.yukiteka.shared.repository.PublicationRepository
import com.yukiteka.shared.service.PublicationService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DetailUiState(
    val publication: Publication? = null,
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val isDeleting: Boolean = false,
    val deleteFailed: Boolean = false,
)

class PublicationDetailViewModel(
    repository: PublicationRepository,
    private val service: PublicationService,
    private val id: String,
) : ViewModel() {
    private val deleteState = MutableStateFlow(DeleteState())
    private val retryTrigger = MutableStateFlow(0)

    val uiState: StateFlow<DetailUiState> =
        combine(
            repository.observeById(id),
            deleteState,
            retryTrigger,
        ) { publication, delete, _ ->
            DetailUiState(
                publication = publication,
                isLoading = false,
                hasError = false,
                isDeleting = delete.isDeleting,
                deleteFailed = delete.failed,
            )
        }
            .onStart { emit(DetailUiState(isLoading = true)) }
            .catch { emit(DetailUiState(isLoading = false, hasError = true)) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = DetailUiState(),
            )

    fun retry() {
        retryTrigger.value += 1
    }

    fun delete() {
        if (deleteState.value.isDeleting) return
        deleteState.value = DeleteState(isDeleting = true)
        viewModelScope.launch {
            val deleted = try {
                service.delete(id)
            } catch (error: Exception) {
                false
            }
            deleteState.value = DeleteState(isDeleting = false, failed = !deleted)
        }
    }

    private data class DeleteState(
        val isDeleting: Boolean = false,
        val failed: Boolean = false,
    )

    class Factory(
        private val repository: PublicationRepository,
        private val service: PublicationService,
        private val id: String,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(PublicationDetailViewModel::class.java)) {
                "Unsupported ViewModel: ${modelClass.name}"
            }
            return PublicationDetailViewModel(repository, service, id) as T
        }
    }
}
