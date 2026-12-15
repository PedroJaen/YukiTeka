package com.yukiteka.shared.sync

import com.yukiteka.shared.model.LibraryDocument
import com.yukiteka.shared.model.Publication
import java.time.Instant
import java.util.UUID

class LibraryMergeEngine(
    private val idGenerator: () -> String = { UUID.randomUUID().toString() },
) {
    fun merge(
        local: LibraryDocument,
        remote: RemoteLibrarySnapshot?,
        lastSynced: LibraryDocument?,
        now: Instant,
        deviceId: String? = null,
    ): MergeResult {
        if (remote == null) {
            return MergeResult(
                merged = local.copy(updatedAt = maxOf(local.updatedAt, now)),
                stats = MergeStats(uploaded = local.publications.size),
                needsUpload = true,
            )
        }

        val remoteDoc = remote.document
        val localById = local.publications.associateBy { it.id }
        val remoteById = remoteDoc.publications.associateBy { it.id }
        val baseById = (lastSynced?.publications ?: emptyList()).associateBy { it.id }
        val allIds = linkedSetOf<String>().apply {
            addAll(localById.keys)
            addAll(remoteById.keys)
            addAll(baseById.keys)
        }

        val merged = linkedMapOf<String, Publication>()
        val conflicts = mutableListOf<PublicationConflict>()
        var uploaded = 0
        var downloaded = 0
        var deleted = 0
        var unchanged = 0

        for (id in allIds) {
            val localPub = localById[id]
            val remotePub = remoteById[id]
            val basePub = baseById[id]
            val outcome = mergePublication(localPub, remotePub, basePub, now, deviceId)
            outcome.publications.forEach { merged[it.id] = it }
            conflicts += outcome.conflicts
            when (outcome.kind) {
                MergeKind.UPLOAD -> uploaded++
                MergeKind.DOWNLOAD -> downloaded++
                MergeKind.DELETED -> deleted++
                MergeKind.CONFLICT -> { /* counted below */ }
                MergeKind.UNCHANGED -> unchanged++
            }
        }

        // Ensure conflict copies don't collide with existing ids.
        val finalPublications = merged.values.toList()
        val hasConflict = conflicts.isNotEmpty()
        val needsUpload = hasConflict || uploaded > 0 || localDiffersFromRemote(local, remoteDoc, finalPublications)
        val mergedDoc = local.copy(
            publications = finalPublications,
            updatedAt = maxOf(local.updatedAt, remoteDoc.updatedAt, now),
            generator = local.generator ?: remoteDoc.generator,
            checksum = null,
        )
        return MergeResult(
            merged = mergedDoc,
            conflicts = conflicts,
            stats = MergeStats(
                uploaded = uploaded,
                downloaded = downloaded,
                conflicts = conflicts.size,
                deleted = deleted,
                unchanged = unchanged,
            ),
            needsUpload = needsUpload,
        )
    }

    private fun localDiffersFromRemote(
        local: LibraryDocument,
        remote: LibraryDocument,
        merged: List<Publication>,
    ): Boolean {
        if (merged.size != remote.publications.size) return true
        val remoteById = remote.publications.associateBy { it.id }
        return merged.any { it != remoteById[it.id] } || local.libraryId != remote.libraryId
    }

    private fun mergePublication(
        local: Publication?,
        remote: Publication?,
        base: Publication?,
        now: Instant,
        deviceId: String?,
    ): PublicationMergeOutcome {
        if (local == null && remote == null) {
            return PublicationMergeOutcome(emptyList(), emptyList(), MergeKind.UNCHANGED)
        }
        if (remote == null) {
            // Exists locally only.
            return if (base == null) {
                PublicationMergeOutcome(listOf(checkNotNull(local)), emptyList(), MergeKind.UPLOAD)
            } else {
                // Remote missing (deleted remotely). Local may have changed.
                val localChanged = local != base
                if (!localChanged) {
                    PublicationMergeOutcome(emptyList(), emptyList(), MergeKind.DELETED)
                } else {
                    val localPub = checkNotNull(local)
                    val tombstone = tombstoneForMissing(localPub.id, base, now, deviceId)
                    val conflict = conflictCopy(
                        source = localPub,
                        kept = tombstone,
                        now = now,
                        deviceId = deviceId,
                        reason = ConflictReason.LOCAL_MODIFIED_REMOTE_DELETED,
                    )
                    PublicationMergeOutcome(listOf(tombstone, conflict.copy), listOf(conflict.ref), MergeKind.CONFLICT)
                }
            }
        }
        if (local == null) {
            return if (base == null) {
                PublicationMergeOutcome(listOf(remote), emptyList(), MergeKind.DOWNLOAD)
            } else {
                val remoteChanged = remote != base
                if (!remoteChanged) {
                    // Deleted locally (absent) and remote unchanged.
                    PublicationMergeOutcome(emptyList(), emptyList(), MergeKind.DELETED)
                } else {
                    val tombstone = tombstoneForMissing(remote.id, base, now, deviceId)
                    val conflict = conflictCopy(
                        source = remote,
                        kept = tombstone,
                        now = now,
                        deviceId = deviceId,
                        reason = ConflictReason.LOCAL_DELETED_REMOTE_MODIFIED,
                    )
                    PublicationMergeOutcome(listOf(tombstone, conflict.copy), listOf(conflict.ref), MergeKind.CONFLICT)
                }
            }
        }

        // Both exist.
        if (local == remote) {
            return PublicationMergeOutcome(listOf(local), emptyList(), MergeKind.UNCHANGED)
        }

        val localDeleted = local.deletedAt != null
        val remoteDeleted = remote.deletedAt != null

        if (base == null) {
            // No common base: be conservative.
            return noBaseMerge(local, remote, now, deviceId)
        }

        val localChanged = local != base
        val remoteChanged = remote != base

        if (!localChanged && remoteChanged) {
            return PublicationMergeOutcome(listOf(remote), emptyList(), if (remoteDeleted) MergeKind.DELETED else MergeKind.DOWNLOAD)
        }
        if (localChanged && !remoteChanged) {
            return PublicationMergeOutcome(listOf(local), emptyList(), if (localDeleted) MergeKind.DELETED else MergeKind.UPLOAD)
        }
        if (!localChanged && !remoteChanged) {
            return PublicationMergeOutcome(listOf(local), emptyList(), MergeKind.UNCHANGED)
        }

        // Both changed.
        if (localDeleted && remoteDeleted) {
            val winner = if ((local.updatedAt ?: Instant.EPOCH) >= (remote.updatedAt ?: Instant.EPOCH)) local else remote
            return PublicationMergeOutcome(listOf(winner), emptyList(), MergeKind.DELETED)
        }
        if (localDeleted && !remoteDeleted) {
            // Keep tombstone for original id and preserve remote edit as conflict copy.
            val tombstone = pickTombstone(local, remote, now, deviceId)
            val conflict = conflictCopy(
                source = remote,
                kept = tombstone,
                now = now,
                deviceId = deviceId,
                reason = ConflictReason.LOCAL_DELETED_REMOTE_MODIFIED,
            )
            return PublicationMergeOutcome(listOf(tombstone, conflict.copy), listOf(conflict.ref), MergeKind.CONFLICT)
        }
        if (!localDeleted && remoteDeleted) {
            val tombstone = pickTombstone(remote, local, now, deviceId)
            val conflict = conflictCopy(
                source = local,
                kept = tombstone,
                now = now,
                deviceId = deviceId,
                reason = ConflictReason.LOCAL_MODIFIED_REMOTE_DELETED,
            )
            return PublicationMergeOutcome(listOf(tombstone, conflict.copy), listOf(conflict.ref), MergeKind.CONFLICT)
        }

        // Both modified, both alive. Try disjoint field merge; fallback to conflict.
        val fieldMerged = tryDisjointMerge(base, local, remote, now, deviceId)
        if (fieldMerged != null) {
            return PublicationMergeOutcome(listOf(fieldMerged), emptyList(), MergeKind.UPLOAD)
        }
        val keptLocal = local.copy(
            revision = maxOf(local.revision, remote.revision) + 1,
            updatedAt = now,
            lastModifiedBy = deviceId ?: local.lastModifiedBy,
        )
        val conflict = conflictCopy(
            source = remote,
            kept = keptLocal,
            now = now,
            deviceId = deviceId,
            reason = ConflictReason.BOTH_MODIFIED,
        )
        return PublicationMergeOutcome(listOf(keptLocal, conflict.copy), listOf(conflict.ref), MergeKind.CONFLICT)
    }

    private fun noBaseMerge(
        local: Publication,
        remote: Publication,
        now: Instant,
        deviceId: String?,
    ): PublicationMergeOutcome {
        if (local == remote) return PublicationMergeOutcome(listOf(local), emptyList(), MergeKind.UNCHANGED)
        val localDeleted = local.deletedAt != null
        val remoteDeleted = remote.deletedAt != null
        if (localDeleted && remoteDeleted) {
            val winner = if (local.updatedAt >= remote.updatedAt) local else remote
            return PublicationMergeOutcome(listOf(winner), emptyList(), MergeKind.DELETED)
        }
        if (localDeleted || remoteDeleted) {
            val live = if (localDeleted) remote else local
            val reason = if (localDeleted) ConflictReason.LOCAL_DELETED_REMOTE_MODIFIED else ConflictReason.LOCAL_MODIFIED_REMOTE_DELETED
            val tombstone = if (localDeleted) local else remote
            val kept = tombstone.copy(updatedAt = maxOf(local.updatedAt, remote.updatedAt))
            val conflict = conflictCopy(live, kept, now, deviceId, reason)
            return PublicationMergeOutcome(listOf(kept), listOf(conflict.ref), MergeKind.CONFLICT)
        }
        // Both alive, different, no base.
        val keptLocal = local.copy(
            revision = maxOf(local.revision, remote.revision) + 1,
            updatedAt = now,
            lastModifiedBy = deviceId ?: local.lastModifiedBy,
        )
        val conflict = conflictCopy(remote, keptLocal, now, deviceId, ConflictReason.NO_COMMON_BASE)
        return PublicationMergeOutcome(listOf(keptLocal, conflict.copy), listOf(conflict.ref), MergeKind.CONFLICT)
    }

    private fun pickTombstone(
        deletion: Publication,
        other: Publication,
        now: Instant,
        deviceId: String?,
    ): Publication {
        val deletedAt = deletion.deletedAt ?: other.deletedAt ?: now
        return deletion.copy(
            deletedAt = deletedAt,
            updatedAt = maxOf(deletion.updatedAt, other.updatedAt, now),
            revision = maxOf(deletion.revision, other.revision) + 1,
            lastModifiedBy = deviceId ?: deletion.lastModifiedBy,
        )
    }

    private fun tombstoneForMissing(
        id: String,
        base: Publication,
        now: Instant,
        deviceId: String?,
    ): Publication {
        return base.copy(
            id = id,
            deletedAt = base.deletedAt ?: now,
            updatedAt = now,
            revision = base.revision + 1,
            lastModifiedBy = deviceId ?: base.lastModifiedBy,
        )
    }

    private fun conflictCopy(
        source: Publication,
        kept: Publication,
        now: Instant,
        deviceId: String?,
        reason: ConflictReason,
    ): ConflictCopy {
        val copyId = idGenerator()
        val copy = source.copy(
            id = copyId,
            conflictOf = source.id,
            deletedAt = null,
            updatedAt = now,
            revision = 1,
            lastModifiedBy = deviceId ?: source.lastModifiedBy,
        )
        return ConflictCopy(
            copy,
            PublicationConflict(
                originalId = source.id,
                conflictCopyId = copyId,
                reason = reason,
                keptTitle = kept.title,
                conflictCopyTitle = copy.title,
            ),
        )
    }

    private fun tryDisjointMerge(
        base: Publication,
        local: Publication,
        remote: Publication,
        now: Instant,
        deviceId: String?,
    ): Publication? {
        // Only merge if changed field sets are disjoint. Compare by field values.
        // For safety keep this explicit and conservative.
        var merged = base
        var localChanges = 0
        var remoteChanges = 0
        var conflicts = 0

        fun <T> apply(name: String, get: (Publication) -> T, set: (Publication, T) -> Publication) {
            val b = get(base)
            val l = get(local)
            val r = get(remote)
            val lChanged = l != b
            val rChanged = r != b
            when {
                lChanged && rChanged && l == r -> merged = set(merged, l)
                lChanged && rChanged -> conflicts++
                lChanged -> { merged = set(merged, l); localChanges++ }
                rChanged -> { merged = set(merged, r); remoteChanges++ }
            }
        }

        apply("title", { it.title }) { p, v -> p.copy(title = v) }
        apply("originalTitle", { it.originalTitle }) { p, v -> p.copy(originalTitle = v) }
        apply("authors", { it.authors }) { p, v -> p.copy(authors = v) }
        apply("publisher", { it.publisher }) { p, v -> p.copy(publisher = v) }
        apply("volume", { it.volume }) { p, v -> p.copy(volume = v) }
        apply("publicationDate", { it.publicationDate }) { p, v -> p.copy(publicationDate = v) }
        apply("type", { it.type }) { p, v -> p.copy(type = v) }
        apply("language", { it.language }) { p, v -> p.copy(language = v) }
        apply("isbn", { it.isbn }) { p, v -> p.copy(isbn = v) }
        apply("issn", { it.issn }) { p, v -> p.copy(issn = v) }
        apply("pageCount", { it.pageCount }) { p, v -> p.copy(pageCount = v) }
        apply("description", { it.description }) { p, v -> p.copy(description = v) }
        apply("notes", { it.notes }) { p, v -> p.copy(notes = v) }
        apply("cover", { it.cover }) { p, v -> p.copy(cover = v) }
        apply("status", { it.status }) { p, v -> p.copy(status = v) }
        apply("rating", { it.rating }) { p, v -> p.copy(rating = v) }
        apply("tags", { it.tags }) { p, v -> p.copy(tags = v) }
        apply("customFields", { it.customFields }) { p, v -> p.copy(customFields = v) }
        apply("deletedAt", { it.deletedAt }) { p, v -> p.copy(deletedAt = v) }
        apply("conflictOf", { it.conflictOf }) { p, v -> p.copy(conflictOf = v) }
        apply("kind", { it.kind }) { p, v -> p.copy(kind = v) }
        apply("totalPublished", { it.totalPublished }) { p, v -> p.copy(totalPublished = v) }
        apply("units", { it.units }) { p, v -> p.copy(units = v) }
        apply("collectionId", { it.collectionId }) { p, v -> p.copy(collectionId = v) }

        if (conflicts > 0) return null
        if (localChanges == 0 && remoteChanges == 0) return null
        return merged.copy(
            revision = maxOf(local.revision, remote.revision) + 1,
            updatedAt = now,
            lastModifiedBy = deviceId ?: local.lastModifiedBy ?: remote.lastModifiedBy,
        )
    }

    private data class PublicationMergeOutcome(
        val publications: List<Publication>,
        val conflicts: List<PublicationConflict>,
        val kind: MergeKind,
    )

    private data class ConflictCopy(
        val copy: Publication,
        val ref: PublicationConflict,
    )

    private enum class MergeKind { UPLOAD, DOWNLOAD, DELETED, CONFLICT, UNCHANGED }
}
