package com.yukiteka.android.ui.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yukiteka.shared.model.Cover
import com.yukiteka.shared.model.CoverKind
import com.yukiteka.shared.model.PartialDate
import com.yukiteka.shared.model.Publication
import com.yukiteka.shared.model.PublicationDraft
import com.yukiteka.shared.model.PublicationType
import com.yukiteka.shared.model.ReadingStatus
import com.yukiteka.shared.repository.PublicationRepository
import com.yukiteka.shared.service.PublicationService
import com.yukiteka.shared.service.PublicationValidationException
import com.yukiteka.shared.validation.ValidationCode
import com.yukiteka.shared.validation.ValidationIssue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PublicationForm(
    val title: String = "",
    val originalTitle: String = "",
    val authors: String = "",
    val publisher: String = "",
    val volume: String = "",
    val year: String = "",
    val month: String = "",
    val day: String = "",
    val type: PublicationType = PublicationType.BOOK,
    val language: String = "",
    val isbn: String = "",
    val issn: String = "",
    val pageCount: String = "",
    val description: String = "",
    val notes: String = "",
    val coverUrl: String = "",
    val removeCover: Boolean = false,
    val status: ReadingStatus = ReadingStatus.UNREAD,
    val rating: Int? = null,
    val tags: String = "",
)

data class PublicationEditUiState(
    val isNew: Boolean = true,
    val isLoading: Boolean = false,
    val loadFailed: Boolean = false,
    val isSaving: Boolean = false,
    val saveFailed: Boolean = false,
    val saved: Boolean = false,
    val hasCustomFields: Boolean = false,
    val hasCover: Boolean = false,
    val form: PublicationForm = PublicationForm(),
    val issues: List<ValidationIssue> = emptyList(),
)

class PublicationEditViewModel(
    private val repository: PublicationRepository,
    private val service: PublicationService,
    private val id: String?,
) : ViewModel() {
    private val _state = MutableStateFlow(
        PublicationEditUiState(
            isNew = id == null,
            isLoading = id != null,
            form = PublicationForm(),
        ),
    )
    val state: StateFlow<PublicationEditUiState> = _state.asStateFlow()

    private var existing: Publication? = null

    init {
        if (id != null) {
            load(id)
        }
    }

    fun updateForm(form: PublicationForm) {
        _state.update { it.copy(form = form) }
    }

    fun save() {
        val current = _state.value
        if (current.isSaving || current.isLoading || current.loadFailed) return

        val parsed = buildDraft(current.form)
        if (parsed.issues.isNotEmpty()) {
            _state.update { it.copy(issues = parsed.issues, saveFailed = false) }
            return
        }

        val validationIssues = service.validate(parsed.draft)
        if (validationIssues.isNotEmpty()) {
            _state.update { it.copy(issues = validationIssues, saveFailed = false) }
            return
        }

        _state.update { it.copy(isSaving = true, issues = emptyList(), saveFailed = false) }
        viewModelScope.launch {
            try {
                if (id == null) {
                    existing = service.create(parsed.draft)
                } else {
                    val updated = service.update(id, parsed.draft)
                    if (updated == null) {
                        _state.update { it.copy(isSaving = false, loadFailed = true) }
                        return@launch
                    }
                    existing = updated
                }
                _state.update { it.copy(isSaving = false, saved = true) }
            } catch (error: PublicationValidationException) {
                _state.update { it.copy(isSaving = false, issues = error.issues) }
            } catch (error: Exception) {
                _state.update { it.copy(isSaving = false, saveFailed = true) }
            }
        }
    }

    fun retryLoad() {
        val currentId = id ?: return
        _state.update { it.copy(isLoading = true, loadFailed = false) }
        load(currentId)
    }

    private fun load(publicationId: String) {
        viewModelScope.launch {
            val publication = try {
                repository.findById(publicationId)
            } catch (error: Exception) {
                null
            }
            if (publication == null) {
                _state.update { it.copy(isLoading = false, loadFailed = true) }
                return@launch
            }
            existing = publication
            _state.update {
                it.copy(
                    isLoading = false,
                    loadFailed = false,
                    form = publication.toForm(),
                    hasCustomFields = publication.customFields.isNotEmpty(),
                    hasCover = publication.cover != null,
                )
            }
        }
    }

    private fun buildDraft(form: PublicationForm): ParsedDraft {
        val issues = mutableListOf<ValidationIssue>()

        val year = parseOptionalInt(form.year, "publicationDate.year", issues)
        val month = parseOptionalInt(form.month, "publicationDate.month", issues)
        val day = parseOptionalInt(form.day, "publicationDate.day", issues)
        if (year == null && (form.month.isNotBlank() || form.day.isNotBlank())) {
            issues += ValidationIssue(
                field = "publicationDate.year",
                code = ValidationCode.REQUIRED,
                message = "Year is required when a month or day is provided.",
            )
        }
        val publicationDate = year?.let { PartialDate(year = it, month = month, day = day) }

        val pageCount = parseOptionalInt(form.pageCount, "pageCount", issues)

        val cover = when {
            form.removeCover -> null
            form.coverUrl.isNotBlank() -> Cover(
                kind = CoverKind.URL,
                url = form.coverUrl.trim(),
            )

            else -> existing?.cover
        }

        val draft = PublicationDraft(
            title = form.title,
            originalTitle = form.originalTitle.takeIf { it.isNotBlank() },
            authors = splitList(form.authors),
            publisher = form.publisher.takeIf { it.isNotBlank() },
            volume = form.volume.takeIf { it.isNotBlank() },
            publicationDate = publicationDate,
            type = form.type,
            language = form.language.takeIf { it.isNotBlank() },
            isbn = form.isbn.takeIf { it.isNotBlank() },
            issn = form.issn.takeIf { it.isNotBlank() },
            pageCount = pageCount,
            description = form.description.takeIf { it.isNotBlank() },
            notes = form.notes.takeIf { it.isNotBlank() },
            cover = cover,
            status = form.status,
            rating = form.rating,
            tags = splitList(form.tags),
            customFields = existing?.customFields.orEmpty(),
        )
        return ParsedDraft(draft = draft, issues = issues)
    }

    private fun parseOptionalInt(
        text: String,
        field: String,
        issues: MutableList<ValidationIssue>,
    ): Int? {
        if (text.isBlank()) return null
        val value = text.trim().toIntOrNull()
        if (value == null) {
            issues += ValidationIssue(
                field = field,
                code = ValidationCode.INVALID_FORMAT,
                message = "Value must be a whole number.",
            )
        }
        return value
    }

    private fun splitList(value: String): List<String> = value
        .split(',')
        .map { it.trim() }
        .filter { it.isNotEmpty() }

    private data class ParsedDraft(
        val draft: PublicationDraft,
        val issues: List<ValidationIssue>,
    )

    class Factory(
        private val repository: PublicationRepository,
        private val service: PublicationService,
        private val id: String?,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(PublicationEditViewModel::class.java)) {
                "Unsupported ViewModel: ${modelClass.name}"
            }
            return PublicationEditViewModel(repository, service, id) as T
        }
    }
}

private fun Publication.toForm(): PublicationForm = PublicationForm(
    title = title,
    originalTitle = originalTitle.orEmpty(),
    authors = authors.joinToString(", "),
    publisher = publisher.orEmpty(),
    volume = volume.orEmpty(),
    year = publicationDate?.year?.toString().orEmpty(),
    month = publicationDate?.month?.toString().orEmpty(),
    day = publicationDate?.day?.toString().orEmpty(),
    type = type,
    language = language.orEmpty(),
    isbn = isbn.orEmpty(),
    issn = issn.orEmpty(),
    pageCount = pageCount?.toString().orEmpty(),
    description = description.orEmpty(),
    notes = notes.orEmpty(),
    coverUrl = cover?.url.orEmpty(),
    removeCover = false,
    status = status,
    rating = rating,
    tags = tags.joinToString(", "),
)
