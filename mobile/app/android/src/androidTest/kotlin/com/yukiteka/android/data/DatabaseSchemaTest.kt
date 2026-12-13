package com.yukiteka.android.data

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.yukiteka.android.data.local.YukiTekaDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Validates the exported schema of the current database version and the real
 * migration from version 1.
 */
@RunWith(AndroidJUnit4::class)
class DatabaseSchemaTest {
    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        YukiTekaDatabase::class.java,
    )

    @Test
    fun currentSchemaContainsExpectedTableColumnsAndIndices() {
        val database = helper.createDatabase(DATABASE_NAME, YukiTekaDatabase.VERSION)
        helper.closeWhenFinished(database)

        val tables = database.query(
            "SELECT name FROM sqlite_master WHERE type = 'table' AND name = ?",
            arrayOf("publications"),
        ).use { cursor ->
            buildList {
                while (cursor.moveToNext()) add(cursor.getString(0))
            }
        }
        assertEquals(listOf("publications"), tables)

        val columns = database.query("PRAGMA table_info('publications')").use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    add(cursor.getString(cursor.getColumnIndexOrThrow("name")))
                }
            }
        }
        assertEquals(EXPECTED_COLUMNS, columns)

        val indices = database.query("PRAGMA index_list('publications')").use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    val name = cursor.getString(cursor.getColumnIndexOrThrow("name"))
                    if (!name.startsWith("sqlite_autoindex")) add(name)
                }
            }
        }
        assertEquals(EXPECTED_INDICES.sorted(), indices.sorted())
    }

    @Test
    fun migrationFromVersion1PreservesRowsAndAddsCollectionColumns() {
        helper.createDatabase(DATABASE_NAME, 1).apply {
            execSQL(
                """
                INSERT INTO publications (
                    id, title, titleSort, originalTitle, authorsJson, publisher, volume,
                    publicationYear, publicationMonth, publicationDay, type, language,
                    isbn, issn, pageCount, description, notes, coverJson, status, rating,
                    tagsJson, customFieldsJson, searchText, createdAt, createdAtMillis,
                    updatedAt, updatedAtMillis, revision, lastModifiedBy, deletedAt,
                    deletedAtMillis, conflictOf
                ) VALUES (
                    ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?,
                    ?, ?, ?, ?, ?, ?, ?, ?, ?, ?
                )
                """.trimIndent(),
                arrayOf<Any?>(
                    "a1b2c3d4-e5f6-4a7b-8c9d-0e1f2a3b4c5d",
                    "Dune",
                    "dune",
                    null,
                    "[]",
                    null,
                    null,
                    1965,
                    null,
                    null,
                    "BOOK",
                    "en",
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    "UNREAD",
                    null,
                    "[]",
                    "{}",
                    "dune",
                    "2026-12-12T10:00:00Z",
                    1L,
                    "2026-12-12T10:00:00Z",
                    1L,
                    1,
                    null,
                    null,
                    null,
                    null,
                ),
            )
            close()
        }

        val database = helper.runMigrationsAndValidate(
            DATABASE_NAME,
            YukiTekaDatabase.VERSION,
            true,
            YukiTekaDatabase.MIGRATION_1_2,
        )
        helper.closeWhenFinished(database)

        database.query(
            "SELECT kind, totalPublished, unitsJson, collectionId FROM publications",
        ).use { cursor ->
            assertEquals(1, cursor.count)
            cursor.moveToFirst()
            assertEquals("SINGLE", cursor.getString(0))
            assertNull(cursor.getString(1))
            assertEquals("[]", cursor.getString(2))
            assertNull(cursor.getString(3))
        }
    }

    private companion object {
        const val DATABASE_NAME = "schema-version-test.db"

        val EXPECTED_COLUMNS = listOf(
            "id",
            "title",
            "titleSort",
            "originalTitle",
            "authorsJson",
            "publisher",
            "volume",
            "publicationYear",
            "publicationMonth",
            "publicationDay",
            "type",
            "language",
            "isbn",
            "issn",
            "pageCount",
            "description",
            "notes",
            "coverJson",
            "status",
            "rating",
            "tagsJson",
            "customFieldsJson",
            "searchText",
            "createdAt",
            "createdAtMillis",
            "updatedAt",
            "updatedAtMillis",
            "revision",
            "lastModifiedBy",
            "deletedAt",
            "deletedAtMillis",
            "conflictOf",
            "kind",
            "totalPublished",
            "unitsJson",
            "collectionId",
        )

        val EXPECTED_INDICES = listOf(
            "index_publications_updatedAtMillis",
            "index_publications_createdAtMillis",
            "index_publications_titleSort",
            "index_publications_type",
            "index_publications_status",
            "index_publications_kind",
            "index_publications_collectionId",
            "index_publications_deletedAtMillis",
        )
    }
}
