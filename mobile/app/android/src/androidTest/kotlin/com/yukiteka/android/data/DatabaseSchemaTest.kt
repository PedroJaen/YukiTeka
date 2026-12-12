package com.yukiteka.android.data

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.yukiteka.android.data.local.YukiTekaDatabase
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Validates the exported schema of the current database version.
 *
 * There is still no historical migration. The first real migration test will
 * be added together with the first schema change. Until then this test proves
 * that the exported version 1 schema can be created and contains the expected
 * table and indices.
 */
@RunWith(AndroidJUnit4::class)
class DatabaseSchemaTest {
    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        YukiTekaDatabase::class.java,
    )

    @Test
    fun version1SchemaCanBeCreatedFromExportedJson() {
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
        )

        val EXPECTED_INDICES = listOf(
            "index_publications_updatedAtMillis",
            "index_publications_createdAtMillis",
            "index_publications_titleSort",
            "index_publications_type",
            "index_publications_status",
            "index_publications_deletedAtMillis",
        )
    }
}
