package com.yukiteka.shared.service

import com.yukiteka.shared.model.Publication
import com.yukiteka.shared.model.PublicationDraft
import com.yukiteka.shared.model.PublicationKind
import com.yukiteka.shared.model.PublicationUnit
import com.yukiteka.shared.model.ReadingStatus
import com.yukiteka.shared.model.UnitFormat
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

    /**
     * Applies one status to every unit of a collection. The collection summary
     * is recalculated by the factory, so the stored record stays consistent.
     *
     * @return the stored record, or `null` when the identifier does not exist
     * or does not identify a collection.
     */
    suspend fun setCollectionStatus(id: String, status: ReadingStatus): Publication? {
        val existing = repository.findById(id) ?: return null
        if (existing.kind != PublicationKind.COLLECTION) return null
        return saveUnits(existing, existing.units.map { it.copy(status = status) })
    }

    /**
     * Updates the reading status of one unit, addressed by its label.
     *
     * @return the stored record, or `null` when the collection or the unit does
     * not exist.
     */
    suspend fun setUnitStatus(id: String, label: String, status: ReadingStatus): Publication? {
        val existing = repository.findById(id) ?: return null
        if (existing.kind != PublicationKind.COLLECTION) return null
        val index = existing.units.indexOfFirst { it.label == label }
        if (index < 0) return null
        val units = existing.units.toMutableList().apply {
            this[index] = this[index].copy(status = status)
        }
        return saveUnits(existing, units)
    }

    /**
     * Updates ownership and formats of one unit. When a unit stops being owned
     * the formats are cleared so the record cannot describe a format that the
     * user does not own.
     *
     * @return the stored record, or `null` when the collection or the unit does
     * not exist.
     */
    suspend fun setUnitOwnership(
        id: String,
        label: String,
        owned: Boolean,
        formats: Set<UnitFormat>,
    ): Publication? {
        val existing = repository.findById(id) ?: return null
        if (existing.kind != PublicationKind.COLLECTION) return null
        val index = existing.units.indexOfFirst { it.label == label }
        if (index < 0) return null
        val units = existing.units.toMutableList().apply {
            this[index] = this[index].copy(
                owned = owned,
                formats = if (owned) formats else emptySet(),
            )
        }
        return saveUnits(existing, units)
    }

    private suspend fun saveUnits(
        existing: Publication,
        units: List<PublicationUnit>,
    ): Publication {
        val draft = PublicationFactory.toDraft(existing).copy(units = units)
        val updated = PublicationFactory.update(existing, draft, now(), lastModifiedBy)
        val issues = PublicationValidator.validate(updated)
        if (issues.isNotEmpty()) {
            throw PublicationValidationException(issues)
        }
        repository.save(updated)
        return updated
    }

    suspend fun find(id: String): Publication? = repository.findById(id)
}
