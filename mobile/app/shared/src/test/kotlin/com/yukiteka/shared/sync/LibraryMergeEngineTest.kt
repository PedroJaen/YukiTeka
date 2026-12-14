package com.yukiteka.shared.sync

import com.yukiteka.shared.model.LibraryDocument
import com.yukiteka.shared.model.Publication
import com.yukiteka.shared.model.PublicationKind
import com.yukiteka.shared.model.PublicationType
import com.yukiteka.shared.model.ReadingStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class LibraryMergeEngineTest {
    private val now = Instant.parse("2026-12-14T12:00:00Z")
    private val baseTime = Instant.parse("2026-12-10T10:00:00Z")
    private val localTime = Instant.parse("2026-12-11T10:00:00Z")
    private val remoteTime = Instant.parse("2026-12-11T11:00:00Z")
    private val engine = LibraryMergeEngine(idGenerator = { "conflict-copy-1" })

    @Test
    fun noRemoteUploadsLocal() {
        val local = library(pub("1", "Dune", revision = 1, updatedAt = localTime))

        val result = engine.merge(local, null, null, now, "android")

        assertTrue(result.needsUpload)
        assertEquals(1, result.stats.uploaded)
        assertEquals(1, result.merged.publications.size)
        assertEquals("Dune", result.merged.publications.single().title)
    }

    @Test
    fun remoteOnlyDownloads() {
        val local = library()
        val remote = snapshot(library(pub("1", "Dune", revision = 1, updatedAt = remoteTime)))

        val result = engine.merge(local, remote, null, now, "android")

        assertFalse(result.needsUpload)
        assertEquals("Dune", result.merged.publications.single().title)
        assertEquals(1, result.stats.downloaded)
    }

    @Test
    fun identicalRecordsAreUnchanged() {
        val p = pub("1", "Dune", revision = 1, updatedAt = baseTime)
        val base = library(p)
        val local = library(p)
        val remote = snapshot(library(p))

        val result = engine.merge(local, remote, base, now, "android")

        assertFalse(result.needsUpload)
        assertEquals(1, result.stats.unchanged)
        assertEquals(0, result.conflicts.size)
    }

    @Test
    fun localModifiedRemoteUnchangedUploads() {
        val basePub = pub("1", "Dune", revision = 1, updatedAt = baseTime)
        val localPub = basePub.copy(title = "Dune Messiah", revision = 2, updatedAt = localTime)
        val result = engine.merge(library(localPub), snapshot(library(basePub)), library(basePub), now, "android")

        assertTrue(result.needsUpload)
        assertEquals(1, result.stats.uploaded)
        assertEquals("Dune Messiah", result.merged.publications.single().title)
    }

    @Test
    fun remoteModifiedLocalUnchangedDownloads() {
        val basePub = pub("1", "Dune", revision = 1, updatedAt = baseTime)
        val remotePub = basePub.copy(title = "Dune Messiah", revision = 2, updatedAt = remoteTime)
        val result = engine.merge(library(basePub), snapshot(library(remotePub)), library(basePub), now, "android")

        assertFalse(result.needsUpload)
        assertEquals(1, result.stats.downloaded)
        assertEquals("Dune Messiah", result.merged.publications.single().title)
    }

    @Test
    fun bothModifiedDifferentFieldsMerges() {
        val basePub = pub("1", "Dune", revision = 1, updatedAt = baseTime, notes = null, rating = null)
        val localPub = basePub.copy(notes = "Local note", revision = 2, updatedAt = localTime)
        val remotePub = basePub.copy(rating = 5, revision = 2, updatedAt = remoteTime)

        val result = engine.merge(library(localPub), snapshot(library(remotePub)), library(basePub), now, "android")

        assertTrue(result.needsUpload)
        assertEquals(0, result.conflicts.size)
        val merged = result.merged.publications.single()
        assertEquals("Local note", merged.notes)
        assertEquals(5, merged.rating)
        assertEquals(3, merged.revision)
    }

    @Test
    fun bothModifiedSameFieldCreatesConflict() {
        val basePub = pub("1", "Dune", revision = 1, updatedAt = baseTime)
        val localPub = basePub.copy(title = "Local title", revision = 2, updatedAt = localTime)
        val remotePub = basePub.copy(title = "Remote title", revision = 2, updatedAt = remoteTime)

        val result = engine.merge(library(localPub), snapshot(library(remotePub)), library(basePub), now, "android")

        assertEquals(1, result.conflicts.size)
        assertEquals(2, result.merged.publications.size)
        val original = result.merged.publications.first { it.id == "1" }
        val copy = result.merged.publications.first { it.id == "conflict-copy-1" }
        assertEquals("Local title", original.title)
        assertEquals("Remote title", copy.title)
        assertEquals("1", copy.conflictOf)
        assertNull(copy.deletedAt)
    }

    @Test
    fun localDeleteRemoteUnchangedPropagatesTombstone() {
        val basePub = pub("1", "Dune", revision = 1, updatedAt = baseTime)
        val localPub = basePub.copy(deletedAt = localTime, revision = 2, updatedAt = localTime)

        val result = engine.merge(library(localPub), snapshot(library(basePub)), library(basePub), now, "android")

        assertTrue(result.needsUpload)
        assertEquals(1, result.merged.publications.size)
        assertNotNull(result.merged.publications.single().deletedAt)
    }

    @Test
    fun remoteDeleteLocalUnchangedAppliesTombstone() {
        val basePub = pub("1", "Dune", revision = 1, updatedAt = baseTime)
        val remotePub = basePub.copy(deletedAt = remoteTime, revision = 2, updatedAt = remoteTime)

        val result = engine.merge(library(basePub), snapshot(library(remotePub)), library(basePub), now, "android")

        assertFalse(result.needsUpload)
        val merged = result.merged.publications.single()
        assertNotNull(merged.deletedAt)
        assertEquals(2, merged.revision)
    }

    @Test
    fun localDeletedRemoteModifiedCreatesConflict() {
        val basePub = pub("1", "Dune", revision = 1, updatedAt = baseTime)
        val localPub = basePub.copy(deletedAt = localTime, revision = 2, updatedAt = localTime)
        val remotePub = basePub.copy(title = "Remote edit", revision = 2, updatedAt = remoteTime)

        val result = engine.merge(library(localPub), snapshot(library(remotePub)), library(basePub), now, "android")

        assertEquals(1, result.conflicts.size)
        val tombstone = result.merged.publications.first { it.id == "1" }
        val copy = result.merged.publications.first { it.id == "conflict-copy-1" }
        assertNotNull(tombstone.deletedAt)
        assertEquals("Remote edit", copy.title)
        assertEquals("1", copy.conflictOf)
        assertNull(copy.deletedAt)
    }

    @Test
    fun localModifiedRemoteDeletedCreatesConflict() {
        val basePub = pub("1", "Dune", revision = 1, updatedAt = baseTime)
        val localPub = basePub.copy(title = "Local edit", revision = 2, updatedAt = localTime)
        val remotePub = basePub.copy(deletedAt = remoteTime, revision = 2, updatedAt = remoteTime)

        val result = engine.merge(library(localPub), snapshot(library(remotePub)), library(basePub), now, "android")

        assertEquals(1, result.conflicts.size)
        val tombstone = result.merged.publications.first { it.id == "1" }
        val copy = result.merged.publications.first { it.id == "conflict-copy-1" }
        assertNotNull(tombstone.deletedAt)
        assertEquals("Local edit", copy.title)
        assertEquals("1", copy.conflictOf)
    }

    @Test
    fun noBaseDifferentRecordsCreatesConflict() {
        val localPub = pub("1", "Local", revision = 1, updatedAt = localTime)
        val remotePub = pub("1", "Remote", revision = 1, updatedAt = remoteTime)

        val result = engine.merge(library(localPub), snapshot(library(remotePub)), null, now, "android")

        assertEquals(1, result.conflicts.size)
        assertEquals(2, result.merged.publications.size)
        assertTrue(result.merged.publications.any { it.title == "Local" && it.id == "1" })
        assertTrue(result.merged.publications.any { it.title == "Remote" && it.conflictOf == "1" })
    }

    private fun library(vararg publications: Publication): LibraryDocument {
        return LibraryDocument(
            libraryId = "library-1",
            createdAt = baseTime,
            updatedAt = publications.maxOfOrNull { it.updatedAt } ?: baseTime,
            publications = publications.toList(),
        )
    }

    private fun snapshot(document: LibraryDocument): RemoteLibrarySnapshot {
        return RemoteLibrarySnapshot(RemoteDocumentRef(fileId = "file-1", checksum = document.checksum?.value), document)
    }

    private fun pub(
        id: String,
        title: String,
        revision: Int,
        updatedAt: Instant,
        notes: String? = null,
        rating: Int? = null,
        deletedAt: Instant? = null,
    ): Publication {
        return Publication(
            id = id,
            title = title,
            type = PublicationType.BOOK,
            kind = PublicationKind.SINGLE,
            status = ReadingStatus.UNREAD,
            notes = notes,
            rating = rating,
            createdAt = baseTime,
            updatedAt = updatedAt,
            revision = revision,
            deletedAt = deletedAt,
        )
    }
}
