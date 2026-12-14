package com.yukiteka.android.data.local

import androidx.room.ColumnInfo
import androidx.room.Index
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Physical representation of a publication.
 *
 * Consultable fields are real columns. Collections (authors, tags, custom
 * fields, cover) are stored as JSON in the same row, and [searchText] and
 * [titleSort] hold normalized derived values. The original text is never
 * replaced by its normalized form.
 */
@Entity(
    tableName = "publications",
    indices = [
        Index("updatedAtMillis"),
        Index("createdAtMillis"),
        Index("titleSort"),
        Index("type"),
        Index("status"),
        Index("kind"),
        Index("collectionId"),
        Index("deletedAtMillis"),
    ],
)
data class PublicationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val titleSort: String,
    val originalTitle: String?,
    val authorsJson: String,
    val publisher: String?,
    val volume: String?,
    val publicationYear: Int?,
    val publicationMonth: Int?,
    val publicationDay: Int?,
    val type: String,
    val language: String?,
    val isbn: String?,
    val issn: String?,
    val pageCount: Int?,
    val description: String?,
    val notes: String?,
    val coverJson: String?,
    val status: String,
    val rating: Int?,
    val tagsJson: String,
    val customFieldsJson: String,
    val searchText: String,
    val createdAt: String,
    val createdAtMillis: Long,
    val updatedAt: String,
    val updatedAtMillis: Long,
    val revision: Int,
    val lastModifiedBy: String?,
    val deletedAt: String?,
    val deletedAtMillis: Long?,
    val conflictOf: String?,
    @ColumnInfo(defaultValue = "'SINGLE'") val kind: String,
    val totalPublished: Int?,
    @ColumnInfo(defaultValue = "'[]'") val unitsJson: String,
    val collectionId: String?,
)
