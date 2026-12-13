package com.yukiteka.shared.service

import com.yukiteka.shared.model.Publication
import com.yukiteka.shared.model.PublicationDraft
import com.yukiteka.shared.model.PublicationKind
import com.yukiteka.shared.model.PublicationUnit
import com.yukiteka.shared.model.ReadingStatus
import com.yukiteka.shared.model.UnitFormat
import com.yukiteka.shared.model.UnitType
import com.yukiteka.shared.query.PublicationQuery
import com.yukiteka.shared.repository.PublicationRepository
import com.yukiteka.shared.validation.ValidationCode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class PublicationServiceTest {
    private val fixedNow: Instant = Instant.parse("2026-12-12T10:00:00Z")
    private val fixedId = "11111111-2222-4333-8444-555555555555"

    @Test
    fun createAssignsIdentityAndMetadata() = runBlocking {
        val repository = FakePublicationRepository()
        val service = service(repository)

        val created = service.create(draft("Dune"))

        assertEquals(fixedId, created.id)
        assertEquals(1, created.revision)
        assertEquals(fixedNow, created.createdAt)
        assertEquals(fixedNow, created.updatedAt)
        assertEquals("android", created.lastModifiedBy)
        assertSame(created, repository.records[fixedId])
    }

    @Test
    fun createRejectsInvalidDraftsWithoutSaving() {
        val repository = FakePublicationRepository()
        val service = service(repository)

        val error = assertThrows(PublicationValidationException::class.java) {
            runBlocking { service.create(draft("   ")) }
        }

        assertTrue(error.issues.any { it.field == "title" && it.code == ValidationCode.REQUIRED })
        assertTrue(repository.records.isEmpty())
    }

    @Test
    fun validateReturnsIssuesWithoutSaving() {
        val repository = FakePublicationRepository()
        val service = service(repository)

        val issues = service.validate(draft(""))

        assertTrue(issues.any { it.field == "title" })
        assertTrue(repository.records.isEmpty())
    }

    @Test
    fun updateIncrementsRevisionAndPreservesCreationTime() = runBlocking {
        val repository = FakePublicationRepository()
        val created = service(repository).create(draft("Dune"))
        val later = fixedNow.plusSeconds(60)
        val updater = service(repository, now = { later })

        val updated = updater.update(created.id, draft("Dune Messiah"))

        assertNotNull(updated)
        assertEquals(2, updated!!.revision)
        assertEquals(created.createdAt, updated.createdAt)
        assertEquals(later, updated.updatedAt)
        assertEquals("Dune Messiah", updated.title)
    }

    @Test
    fun updateReturnsNullForMissingPublication() = runBlocking {
        val service = service(FakePublicationRepository())

        assertEquals(null, service.update("aaaaaaaa-bbbb-4ccc-8ddd-eeeeeeeeeeee", draft("Missing")))
    }

    @Test
    fun deleteCreatesATombstoneAndIsIdempotent() = runBlocking {
        val repository = FakePublicationRepository()
        val service = service(repository)
        val created = service.create(draft("Dune"))

        assertTrue(service.delete(created.id))
        val tombstone = repository.records.getValue(created.id)
        assertNotNull(tombstone.deletedAt)
        assertEquals(2, tombstone.revision)

        assertFalse(service.delete(created.id))
    }

    @Test
    fun updatesRemainMonotonicIfTheClockMovesBackwards() = runBlocking {
        val repository = FakePublicationRepository()
        val created = service(repository).create(draft("Dune"))
        val earlier = fixedNow.minusSeconds(3_600)
        val backwardsService = service(repository, now = { earlier })

        val updated = backwardsService.update(created.id, draft("Dune Messiah"))

        assertNotNull(updated)
        assertTrue(updated!!.updatedAt.isAfter(created.updatedAt))
    }

    @Test
    fun collectionStatusIsDerivedFromItsUnitsOnCreate() = runBlocking {
        val repository = FakePublicationRepository()
        val service = service(repository)

        val created = service.create(collectionDraft())

        assertEquals(PublicationKind.COLLECTION, created.kind)
        assertEquals(ReadingStatus.READING, created.status)
        assertEquals(2, created.units.size)
    }

    @Test
    fun collectionStatusCanBeAppliedToEveryUnit() = runBlocking {
        val repository = FakePublicationRepository()
        val service = service(repository)
        val created = service.create(collectionDraft())

        val updated = service.setCollectionStatus(created.id, ReadingStatus.READ)

        assertNotNull(updated)
        assertEquals(ReadingStatus.READ, updated!!.status)
        assertTrue(updated.units.all { it.status == ReadingStatus.READ })
        assertEquals(2, updated.revision)
    }

    @Test
    fun unitStatusUpdatesTheCollectionSummary() = runBlocking {
        val repository = FakePublicationRepository()
        val service = service(repository)
        val created = service.create(collectionDraft())

        val updated = service.setUnitStatus(created.id, "1", ReadingStatus.READ)

        assertNotNull(updated)
        assertEquals(ReadingStatus.READING, updated!!.status)
        assertEquals(1, updated.units.count { it.status == ReadingStatus.READ })
    }

    @Test
    fun unownedUnitClearsItsFormats() = runBlocking {
        val repository = FakePublicationRepository()
        val service = service(repository)
        val created = service.create(collectionDraft())

        val updated = service.setUnitOwnership(
            created.id,
            "1",
            owned = false,
            formats = setOf(UnitFormat.PHYSICAL, UnitFormat.DIGITAL),
        )

        assertNotNull(updated)
        val unit = updated!!.units.single { it.label == "1" }
        assertEquals(false, unit.owned)
        assertTrue(unit.formats.isEmpty())
    }

    @Test
    fun collectionOperationsReturnNullForStandalonePublications() = runBlocking {
        val repository = FakePublicationRepository()
        val service = service(repository)
        val created = service.create(draft("Dune"))

        assertEquals(null, service.setCollectionStatus(created.id, ReadingStatus.READ))
        assertEquals(null, service.setUnitStatus(created.id, "1", ReadingStatus.READ))
        assertEquals(
            null,
            service.setUnitOwnership(created.id, "1", owned = false, formats = emptySet()),
        )
    }

    private fun collectionDraft() = PublicationDraft(
        title = "Maga Tsuki",
        kind = PublicationKind.COLLECTION,
        totalPublished = 4,
        units = listOf(
            unit("1", ReadingStatus.READ),
            unit("2", ReadingStatus.READING),
        ),
    )

    private fun unit(label: String, status: ReadingStatus) = PublicationUnit(
        label = label,
        type = UnitType.MAIN,
        owned = true,
        formats = setOf(UnitFormat.PHYSICAL),
        status = status,
    )

    private fun service(
        repository: PublicationRepository,
        now: () -> Instant = { fixedNow },
    ) = PublicationService(
        repository = repository,
        now = now,
        newId = { fixedId },
        lastModifiedBy = "android",
    )

    private fun draft(title: String) = PublicationDraft(title = title)

    private class FakePublicationRepository : PublicationRepository {
        val records = linkedMapOf<String, Publication>()

        override fun observe(query: PublicationQuery): Flow<List<Publication>> =
            flowOf(records.values.toList())

        override fun observeById(id: String): Flow<Publication?> = flowOf(records[id])

        override suspend fun findById(id: String): Publication? = records[id]

        override suspend fun save(publication: Publication) {
            records[publication.id] = publication
        }
    }
}
