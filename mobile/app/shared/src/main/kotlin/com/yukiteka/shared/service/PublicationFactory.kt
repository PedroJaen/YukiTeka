package com.yukiteka.shared.service

import com.yukiteka.shared.model.CollectionProgress
import com.yukiteka.shared.model.Publication
import com.yukiteka.shared.model.PublicationDraft
import com.yukiteka.shared.model.PublicationKind
import com.yukiteka.shared.model.PublicationUnit
import java.time.Instant

/**
 * Translates editable drafts into immutable domain records.
 *
 * Timestamps and revisions are derived here, never in the presentation layer.
 * A collection always derives its status from its units, so the summary can
 * never drift away from the volume-level states.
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
        status = statusFor(draft),
        rating = draft.rating,
        tags = draft.tags.toList(),
        customFields = draft.customFields.toMap(),
        createdAt = now,
        updatedAt = now,
        revision = 1,
        lastModifiedBy = lastModifiedBy,
        deletedAt = null,
        conflictOf = null,
        kind = draft.kind,
        totalPublished = totalFor(draft),
        units = unitsFor(draft),
        collectionId = collectionFor(draft),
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
        status = statusFor(draft),
        rating = draft.rating,
        tags = draft.tags.toList(),
        customFields = draft.customFields.toMap(),
        updatedAt = nextTimestamp(existing.updatedAt, now),
        revision = existing.revision + 1,
        lastModifiedBy = lastModifiedBy ?: existing.lastModifiedBy,
        kind = draft.kind,
        totalPublished = totalFor(draft),
        units = unitsFor(draft),
        collectionId = collectionFor(draft),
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
        kind = publication.kind,
        totalPublished = publication.totalPublished,
        units = publication.units,
        collectionId = publication.collectionId,
    )

    /**
     * Standalone publications keep the status chosen by the user. Collections
     * use the calculated summary so the stored status always reflects the
     * volume states.
     */
    private fun statusFor(draft: PublicationDraft) =
        if (draft.kind == PublicationKind.COLLECTION) {
            CollectionProgress.summaryStatus(normalizeUnits(draft.units))
        } else {
            draft.status
        }

    private fun totalFor(draft: PublicationDraft) =
        draft.totalPublished.takeIf { draft.kind == PublicationKind.COLLECTION }

    private fun unitsFor(draft: PublicationDraft) =
        if (draft.kind == PublicationKind.COLLECTION) {
            normalizeUnits(draft.units)
        } else {
            emptyList()
        }

    private fun collectionFor(draft: PublicationDraft) =
        draft.collectionId.takeIf { draft.kind == PublicationKind.SINGLE }

    private fun normalizeUnits(units: List<PublicationUnit>): List<PublicationUnit> =
        units.map { unit ->
            unit.copy(
                label = unit.label.trim(),
                formats = if (unit.owned) unit.formats else emptySet(),
            )
        }

    /**
     * Guarantees monotonic timestamps even if the device clock moves backwards,
     * so that ordering by `updatedAt` stays stable.
     */
    private fun nextTimestamp(previous: Instant, now: Instant): Instant =
        if (now.isAfter(previous)) now else previous.plusMillis(1)
}
