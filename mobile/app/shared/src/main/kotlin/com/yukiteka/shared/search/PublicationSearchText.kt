package com.yukiteka.shared.search

import com.yukiteka.shared.model.Publication
import com.yukiteka.shared.model.PublicationDraft

/**
 * Builds the normalized text used by the local search column.
 *
 * The searchable content covers the bibliographic fields that a user is likely
 * to type, plus personal tags and custom fields. Long personal notes are kept
 * out of the index to keep it small and focused.
 */
object PublicationSearchText {
    fun from(publication: Publication): String = build(
        title = publication.title,
        originalTitle = publication.originalTitle,
        authors = publication.authors,
        publisher = publication.publisher,
        volume = publication.volume,
        isbn = publication.isbn,
        issn = publication.issn,
        tags = publication.tags,
        customFields = publication.customFields,
        description = publication.description,
    )

    fun from(draft: PublicationDraft): String = build(
        title = draft.title,
        originalTitle = draft.originalTitle,
        authors = draft.authors,
        publisher = draft.publisher,
        volume = draft.volume,
        isbn = draft.isbn,
        issn = draft.issn,
        tags = draft.tags,
        customFields = draft.customFields,
        description = draft.description,
    )

    private fun build(
        title: String,
        originalTitle: String?,
        authors: List<String>,
        publisher: String?,
        volume: String?,
        isbn: String?,
        issn: String?,
        tags: List<String>,
        customFields: Map<String, String>,
        description: String?,
    ): String {
        val parts = buildList {
            add(title)
            originalTitle?.let(::add)
            addAll(authors)
            publisher?.let(::add)
            volume?.let(::add)
            isbn?.let(::add)
            issn?.let(::add)
            addAll(tags)
            customFields.forEach { (key, value) ->
                add(key)
                add(value)
            }
            description?.let(::add)
        }
        return SearchNormalizer.normalize(parts.filter { it.isNotBlank() }.joinToString(" "))
    }
}
