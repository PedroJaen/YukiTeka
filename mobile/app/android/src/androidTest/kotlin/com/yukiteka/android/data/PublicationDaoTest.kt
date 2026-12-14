package com.yukiteka.android.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yukiteka.android.data.local.YukiTekaDatabase
import com.yukiteka.shared.model.PartialDate
import com.yukiteka.shared.model.PublicationDraft
import com.yukiteka.shared.model.PublicationType
import com.yukiteka.shared.model.ReadingStatus
import com.yukiteka.shared.query.PublicationQuery
import com.yukiteka.shared.query.PublicationSort
import com.yukiteka.shared.service.PublicationService
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Instant

@RunWith(AndroidJUnit4::class)
class PublicationDaoTest {
    private lateinit var database: YukiTekaDatabase
    private lateinit var repository: RoomPublicationRepository
    private lateinit var service: PublicationService
    private var idCounter = 0

    private val fixedNow: Instant = Instant.parse("2026-12-12T10:00:00Z")

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, YukiTekaDatabase::class.java).build()
        repository = RoomPublicationRepository(database.publicationDao())
        service = PublicationService(
            repository = repository,
            now = { fixedNow },
            newId = {
                idCounter += 1
                "00000000-0000-4000-8000-${idCounter.toString().padStart(12, '0')}"
            },
            lastModifiedBy = "test",
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun searchMatchesNormalizedTokensAcrossUnicodeScripts() = runBlocking {
        seed()

        assertEquals(1, titles(PublicationQuery(search = "garcia")).size)
        assertEquals(1, titles(PublicationQuery(search = "anos")).size)
        assertEquals(1, titles(PublicationQuery(search = "asterix")).size)
        assertEquals(1, titles(PublicationQuery(search = "one piece")).size)
        assertEquals(0, titles(PublicationQuery(search = "one missing")).size)
    }

    @Test
    fun filtersApplyToTypeAndStatus() = runBlocking {
        seed()

        assertEquals(
            listOf("One Piece, Vol. 1"),
            titles(PublicationQuery(types = setOf(PublicationType.MANGA))),
        )
        assertEquals(
            listOf("Astérix le Gaulois", "Cien años de soledad"),
            titles(
                PublicationQuery(
                    statuses = setOf(ReadingStatus.READ),
                    sort = PublicationSort.TITLE_ASC,
                ),
            ),
        )
        assertEquals(
            0,
            titles(
                PublicationQuery(
                    types = setOf(PublicationType.MAGAZINE),
                ),
            ).size,
        )
    }

    @Test
    fun sortOrdersAreAppliedInSql() = runBlocking {
        seed()

        assertEquals(
            listOf("Astérix le Gaulois", "Cien años de soledad", "One Piece, Vol. 1"),
            titles(PublicationQuery(sort = PublicationSort.TITLE_ASC)),
        )
        assertEquals(
            listOf("One Piece, Vol. 1", "Cien años de soledad", "Astérix le Gaulois"),
            titles(PublicationQuery(sort = PublicationSort.TITLE_DESC)),
        )
    }

    @Test
    fun softDeletedPublicationsAreHiddenUnlessRequested() = runBlocking {
        seed()
        val target = repository.observe(PublicationQuery(search = "asterix")).first().single()

        assertTrue(service.delete(target.id))

        assertFalse(
            repository.observe(PublicationQuery(search = "asterix")).first()
                .any { it.id == target.id },
        )
        val tombstone = repository
            .observe(PublicationQuery(search = "asterix", includeDeleted = true))
            .first()
            .single()
        assertNotNull(tombstone.deletedAt)
        assertEquals(2, tombstone.revision)
    }

    @Test
    fun observeByIdReflectsUpdates() = runBlocking {
        seed()
        val target = repository.observe(PublicationQuery(search = "garcia")).first().single()

        val updated = service.update(
            target.id,
            PublicationDraft(
                title = "Cien años de soledad (edición revisada)",
                authors = target.authors,
                type = target.type,
                status = target.status,
            ),
        )

        assertNotNull(updated)
        val observed = repository.observeById(target.id).first()
        assertNotNull(observed)
        assertEquals(2, observed!!.revision)
        assertEquals("Cien años de soledad (edición revisada)", observed.title)
    }

    @Test
    fun findByIdReturnsNullForUnknownIdentifier() = runBlocking {
        assertNull(repository.findById("ffffffff-ffff-4fff-8fff-ffffffffffff"))
    }

    @Test
    fun deletedPublicationIsFoundByIdAsTombstone() = runBlocking {
        seed()
        val target = repository.observe(PublicationQuery(search = "garcia")).first().single()

        service.delete(target.id)

        val stored = repository.findById(target.id)
        assertNotNull(stored)
        assertNotNull(stored!!.deletedAt)
    }

    private suspend fun seed() {
        service.create(
            PublicationDraft(
                title = "Cien años de soledad",
                authors = listOf("Gabriel García Márquez"),
                publisher = "Sudamericana",
                publicationDate = PartialDate(year = 1967, month = 5, day = 30),
                type = PublicationType.BOOK,
                language = "es",
                status = ReadingStatus.READ,
                rating = 5,
                tags = listOf("realismo mágico"),
            ),
        )
        service.create(
            PublicationDraft(
                title = "One Piece, Vol. 1",
                authors = listOf("Eiichiro Oda"),
                type = PublicationType.MANGA,
                language = "ja",
                status = ReadingStatus.READING,
            ),
        )
        service.create(
            PublicationDraft(
                title = "Astérix le Gaulois",
                authors = listOf("René Goscinny"),
                type = PublicationType.COMIC,
                language = "fr",
                status = ReadingStatus.READ,
            ),
        )
    }

    private suspend fun titles(query: PublicationQuery): List<String> =
        repository.observe(query).first().map { it.title }
}
