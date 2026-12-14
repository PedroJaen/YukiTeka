package com.yukiteka.android.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yukiteka.android.data.local.YukiTekaDatabase
import com.yukiteka.shared.model.PublicationDraft
import com.yukiteka.shared.model.PublicationType
import com.yukiteka.shared.model.ReadingStatus
import com.yukiteka.shared.service.PublicationService
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Instant

@RunWith(AndroidJUnit4::class)
class DatabasePersistenceTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val databaseName = "yukiteka-persistence-test.db"

    @Before
    fun setUp() {
        context.deleteDatabase(databaseName)
    }

    @After
    fun tearDown() {
        context.deleteDatabase(databaseName)
    }

    @Test
    fun publicationSurvivesClosingAndReopeningTheDatabase() = runBlocking {
        val now = Instant.parse("2026-12-12T10:00:00Z")
        val id = "00000000-0000-4000-8000-000000000042"

        var database = YukiTekaDatabase.build(context, databaseName)
        try {
            val service = PublicationService(
                repository = RoomPublicationRepository(database.publicationDao()),
                now = { now },
                newId = { id },
                lastModifiedBy = "test",
            )
            service.create(
                PublicationDraft(
                    title = "Persistencia real",
                    authors = listOf("Autora de prueba"),
                    type = PublicationType.BOOK,
                    language = "es",
                    status = ReadingStatus.READING,
                ),
            )
        } finally {
            database.close()
        }

        database = YukiTekaDatabase.build(context, databaseName)
        try {
            val stored = RoomPublicationRepository(database.publicationDao()).findById(id)

            assertNotNull(stored)
            assertEquals("Persistencia real", stored!!.title)
            assertEquals(listOf("Autora de prueba"), stored.authors)
            assertEquals(ReadingStatus.READING, stored.status)
            assertEquals(now, stored.createdAt)
        } finally {
            database.close()
        }
    }
}
