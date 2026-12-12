package com.yukiteka.shared.service

import com.yukiteka.shared.model.Publication
import com.yukiteka.shared.model.PublicationDraft
import com.yukiteka.shared.repository.PublicationRepository
import com.yukiteka.shared.validation.PublicationValidator
import com.yukiteka.shared.validation.ValidationIssue
import java.time.Instant
import java.util.UUID

/**
 * Use cases for creating, updating and softly deleting publications.
 *
 * The service owns identity, timestamps and revisions. The repository only
 * persists already validated records.
 */
class PublicationService(
    private val repository: PublicationRepository,
    private val now: () -> Instant = Instant::now,
    private val newId: () -> String = { UUID.randomUUID().toString() },
    private val lastModifiedBy: String? = null,
) {
    /**
     * Validates a draft without persisting it, so the form can show field
     * issues before attempting to save.
     */
    fun validate(draft: PublicationDraft): List<ValidationIssue> {
        val candidate = PublicationFactory.create(draft, newId(), now(), lastModifiedBy)
        return PublicationValidator.validate(candidate)
    }

    suspend fun create(draft: PublicationDraft): Publication {
        val publication = PublicationFactory.create(draft, newId(), now(), lastModifiedBy)
        val issues = PublicationValidator.validate(publication)
        if (issues.isNotEmpty()) {
            throw PublicationValidationException(issues)
        }
        repository.save(publication)
        return publication
    }

    /**
     * Updates an existing publication.
     *
     * @return the stored record, or `null` when the identifier does not exist.
     */
    suspend fun update(id: String, draft: PublicationDraft): Publication? {
        val existing = repository.findById(id) ?: return null
        val updated = PublicationFactory.update(existing, draft, now(), lastModifiedBy)
        val issues = PublicationValidator.validate(updated)
        if (issues.isNotEmpty()) {
            throw PublicationValidationException(issues)
        }
        repository.save(updated)
        return updated
    }

    /**
     * Applies a logical delete. The record is kept as a tombstone so that a
     * future synchronization phase can propagate the deletion.
     *
     * @return `true` when the tombstone was written, `false` when the
     * publication does not exist or was already deleted.
     */
    suspend fun delete(id: String): Boolean {
        val existing = repository.findById(id) ?: return false
        if (existing.deletedAt != null) return false
        repository.save(PublicationFactory.markDeleted(existing, now(), lastModifiedBy))
        return true
    }

    suspend fun find(id: String): Publication? = repository.findById(id)
}
