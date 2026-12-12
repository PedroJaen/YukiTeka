package com.yukiteka.shared.service

import com.yukiteka.shared.model.Publication
import com.yukiteka.shared.model.PublicationDraft
import java.time.Instant

/**
 * Translates editable drafts into immutable domain records.
 *
 * Timestamps and revisions are derived here, never in the presentation layer.
 */
object PublicationFactory {
    fun create(
        draft: PublicationDraft,
        id: String,
        now: Instant,
        lastModifiedBy: String?,
    ): Publication = Publication(
        id = id,
        title = draft.title,
        originalTitle = draft.originalTitle,
        authors = draft.authors.toList(),
        publisher = draft.publisher,
        volume = draft.volume,
        publicationDate = draft.publicationDate,
        type = draft.type,
        language = draft.language,
        isbn = draft.isbn,
        issn = draft.issn,
        pageCount = draft.pageCount,
        description = draft.description,
        notes = draft.notes,
        cover = draft.cover,
        status = draft.status,
        rating = draft.rating,
        tags = draft.tags.toList(),
        customFields = draft.customFields.toMap(),
        createdAt = now,
        updatedAt = now,
        revision = 1,
        lastModifiedBy = lastModifiedBy,
        deletedAt = null,
        conflictOf = null,
    )

    fun update(
        existing: Publication,
        draft: PublicationDraft,
        now: Instant,
        lastModifiedBy: String?,
    ): Publication = existing.copy(
        title = draft.title,
        originalTitle = draft.originalTitle,
        authors = draft.authors.toList(),
        publisher = draft.publisher,
        volume = draft.volume,
        publicationDate = draft.publicationDate,
        type = draft.type,
        language = draft.language,
        isbn = draft.isbn,
        issn = draft.issn,
        pageCount = draft.pageCount,
        description = draft.description,
        notes = draft.notes,
        cover = draft.cover,
        status = draft.status,
        rating = draft.rating,
        tags = draft.tags.toList(),
        customFields = draft.customFields.toMap(),
        updatedAt = nextTimestamp(existing.updatedAt, now),
        revision = existing.revision + 1,
        lastModifiedBy = lastModifiedBy ?: existing.lastModifiedBy,
    )

    fun markDeleted(
        existing: Publication,
        now: Instant,
        lastModifiedBy: String?,
    ): Publication {
        val timestamp = nextTimestamp(existing.updatedAt, now)
        return existing.copy(
            updatedAt = timestamp,
            revision = existing.revision + 1,
            lastModifiedBy = lastModifiedBy ?: existing.lastModifiedBy,
            deletedAt = timestamp,
        )
    }

    fun toDraft(publication: Publication): PublicationDraft = PublicationDraft(
        title = publication.title,
        originalTitle = publication.originalTitle,
        authors = publication.authors,
        publisher = publication.publisher,
        volume = publication.volume,
        publicationDate = publication.publicationDate,
        type = publication.type,
        language = publication.language,
        isbn = publication.isbn,
        issn = publication.issn,
        pageCount = publication.pageCount,
        description = publication.description,
        notes = publication.notes,
        cover = publication.cover,
        status = publication.status,
        rating = publication.rating,
        tags = publication.tags,
        customFields = publication.customFields,
    )

    /**
     * Guarantees monotonic timestamps even if the device clock moves backwards,
     * so that ordering by `updatedAt` stays stable.
     */
    private fun nextTimestamp(previous: Instant, now: Instant): Instant =
        if (now.isAfter(previous)) now else previous.plusMillis(1)
}
