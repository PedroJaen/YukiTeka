package com.yukiteka.android.data

import androidx.sqlite.db.SimpleSQLiteQuery
import androidx.sqlite.db.SupportSQLiteProgram
import com.yukiteka.shared.model.PublicationType
import com.yukiteka.shared.model.ReadingStatus
import com.yukiteka.shared.query.PublicationQuery
import com.yukiteka.shared.query.PublicationSort
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PublicationQuerySqlTest {
    @Test
    fun defaultQueryHidesDeletedRecordsAndSortsByUpdateTime() {
        val query = PublicationQuerySql.build(PublicationQuery())

        assertEquals(
            "SELECT * FROM publications WHERE deletedAt IS NULL " +
                "ORDER BY updatedAtMillis DESC, id ASC",
            query.sql,
        )
        assertEquals(0, query.argCount)
    }

    @Test
    fun includeDeletedRemovesTheTombstoneFilter() {
        val query = PublicationQuerySql.build(PublicationQuery(includeDeleted = true))

        assertEquals(
            "SELECT * FROM publications ORDER BY updatedAtMillis DESC, id ASC",
            query.sql,
        )
    }

    @Test
    fun searchProducesOneBoundArgumentPerToken() {
        val query = PublicationQuerySql.build(
            PublicationQuery(search = "García Márquez"),
        )

        assertTrue(query.sql.contains("searchText LIKE ? ESCAPE '\\'"))
        assertEquals(2, query.argCount)
        assertEquals(listOf("%garcia%", "%marquez%"), query.boundArguments())
    }

    @Test
    fun searchEscapesLikeWildcards() {
        val query = PublicationQuerySql.build(PublicationQuery(search = "100%_"))

        assertEquals(listOf("%100\\%\\_%"), query.boundArguments())
    }

    @Test
    fun filtersBecomeBoundArguments() {
        val query = PublicationQuerySql.build(
            PublicationQuery(
                types = setOf(PublicationType.BOOK, PublicationType.MANGA),
                statuses = setOf(ReadingStatus.READ),
            ),
        )

        assertTrue(query.sql.contains("type IN (?,?)"))
        assertTrue(query.sql.contains("status IN (?)"))
        assertEquals(listOf("BOOK", "MANGA", "READ"), query.boundArguments())
    }

    @Test
    fun collectionFilterIsBoundAsAnArgument() {
        val query = PublicationQuerySql.build(
            PublicationQuery(collectionId = "f6a7b8c9-d0e1-4f2a-8b3c-4d5e6f708192"),
        )

        assertEquals(
            "SELECT * FROM publications WHERE deletedAt IS NULL AND collectionId = ? " +
                "ORDER BY updatedAtMillis DESC, id ASC",
            query.sql,
        )
        assertEquals(
            listOf("f6a7b8c9-d0e1-4f2a-8b3c-4d5e6f708192"),
            query.boundArguments(),
        )
    }

    @Test
    fun everySortOrderIsMapped() {
        assertEquals(
            "SELECT * FROM publications WHERE deletedAt IS NULL ORDER BY titleSort ASC, id ASC",
            PublicationQuerySql.build(PublicationQuery(sort = PublicationSort.TITLE_ASC)).sql,
        )
        assertEquals(
            "SELECT * FROM publications WHERE deletedAt IS NULL ORDER BY titleSort DESC, id ASC",
            PublicationQuerySql.build(PublicationQuery(sort = PublicationSort.TITLE_DESC)).sql,
        )
        assertEquals(
            "SELECT * FROM publications WHERE deletedAt IS NULL " +
                "ORDER BY createdAtMillis DESC, id ASC",
            PublicationQuerySql.build(PublicationQuery(sort = PublicationSort.CREATED_DESC)).sql,
        )
        assertEquals(
            "SELECT * FROM publications WHERE deletedAt IS NULL " +
                "ORDER BY rating IS NULL, rating DESC, titleSort ASC, id ASC",
            PublicationQuerySql.build(PublicationQuery(sort = PublicationSort.RATING_DESC)).sql,
        )
        assertTrue(
            PublicationQuerySql.build(PublicationQuery(sort = PublicationSort.PUBLICATION_DATE_DESC))
                .sql
                .contains("publicationYear IS NULL, publicationYear DESC"),
        )
    }

    private fun SimpleSQLiteQuery.boundArguments(): List<String> {
        val program = RecordingProgram()
        bindTo(program)
        return program.arguments.values.map { it.toString() }
    }

    private class RecordingProgram : SupportSQLiteProgram {
        val arguments = sortedMapOf<Int, Any?>()

        override fun bindNull(index: Int) {
            arguments[index] = null
        }

        override fun bindLong(index: Int, value: Long) {
            arguments[index] = value
        }

        override fun bindDouble(index: Int, value: Double) {
            arguments[index] = value
        }

        override fun bindString(index: Int, value: String) {
            arguments[index] = value
        }

        override fun bindBlob(index: Int, value: ByteArray) {
            arguments[index] = value
        }

        override fun clearBindings() {
            arguments.clear()
        }

        override fun close() = Unit
    }
}
