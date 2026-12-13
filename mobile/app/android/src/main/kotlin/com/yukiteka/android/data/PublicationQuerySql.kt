package com.yukiteka.android.data

import androidx.sqlite.db.SimpleSQLiteQuery
import com.yukiteka.shared.query.PublicationQuery
import com.yukiteka.shared.query.PublicationSort
import com.yukiteka.shared.search.SearchNormalizer

/**
 * Builds the SQL used by the local list query.
 *
 * Sort orders come from a closed enum and filters are bound as arguments, so
 * user input never becomes SQL text.
 */
internal object PublicationQuerySql {
    fun build(query: PublicationQuery): SimpleSQLiteQuery {
        val conditions = mutableListOf<String>()
        val arguments = mutableListOf<Any?>()

        if (!query.includeDeleted) {
            conditions += "deletedAt IS NULL"
        }

        SearchNormalizer.tokenize(query.search).forEach { token ->
            conditions += "searchText LIKE ? ESCAPE '\\'"
            arguments += "%${escapeLike(token)}%"
        }

        if (query.types.isNotEmpty()) {
            conditions += "type IN (${query.types.joinToString(",") { "?" }})"
            query.types.forEach { arguments += it.name }
        }

        if (query.statuses.isNotEmpty()) {
            conditions += "status IN (${query.statuses.joinToString(",") { "?" }})"
            query.statuses.forEach { arguments += it.name }
        }

        query.collectionId?.let { collectionId ->
            conditions += "collectionId = ?"
            arguments += collectionId
        }

        val sql = buildString {
            append("SELECT * FROM publications")
            if (conditions.isNotEmpty()) {
                append(" WHERE ")
                append(conditions.joinToString(" AND "))
            }
            append(" ORDER BY ")
            append(orderBy(query.sort))
        }

        return SimpleSQLiteQuery(sql, arguments.toTypedArray())
    }

    private fun escapeLike(value: String): String = value
        .replace("\\", "\\\\")
        .replace("%", "\\%")
        .replace("_", "\\_")

    private fun orderBy(sort: PublicationSort): String = when (sort) {
        PublicationSort.TITLE_ASC -> "titleSort ASC, id ASC"
        PublicationSort.TITLE_DESC -> "titleSort DESC, id ASC"
        PublicationSort.UPDATED_DESC -> "updatedAtMillis DESC, id ASC"
        PublicationSort.CREATED_DESC -> "createdAtMillis DESC, id ASC"
        PublicationSort.RATING_DESC -> "rating IS NULL, rating DESC, titleSort ASC, id ASC"
        PublicationSort.PUBLICATION_DATE_DESC ->
            "publicationYear IS NULL, publicationYear DESC, publicationMonth DESC, " +
                "publicationDay DESC, titleSort ASC, id ASC"
    }
}
