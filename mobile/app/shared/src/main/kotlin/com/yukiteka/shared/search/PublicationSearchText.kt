package com.yukiteka.shared.search

import com.yukiteka.shared.model.Publication
import com.yukiteka.shared.model.PublicationDraft
import com.yukiteka.shared.model.PublicationUnit

/**
 * Builds the normalized text used by the local search column.
 *
 * The searchable content covers the bibliographic fields that a user is likely
 * to type, plus personal tags, custom fields and the labels of collection
 * units. Long personal notes are kept out of the index to keep it small and
 * focused.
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
        units = publication.units,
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
        units = draft.units,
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
        units: List<PublicationUnit>,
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
            units.forEach { add(it.label) }
        }
        return SearchNormalizer.normalize(parts.filter { it.isNotBlank() }.joinToString(" "))
    }
}
