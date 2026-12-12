package com.yukiteka.shared.query

import com.yukiteka.shared.model.PublicationType
import com.yukiteka.shared.model.ReadingStatus

/**
 * Local query requested by the presentation layer.
 *
 * An empty [search] means no text filter. Empty [types] and [statuses] mean
 * that no restriction is applied for that dimension.
 */
data class PublicationQuery(
    val search: String = "",
    val types: Set<PublicationType> = emptySet(),
    val statuses: Set<ReadingStatus> = emptySet(),
    val sort: PublicationSort = PublicationSort.UPDATED_DESC,
    val includeDeleted: Boolean = false,
)

enum class PublicationSort {
    TITLE_ASC,
    TITLE_DESC,
    UPDATED_DESC,
    CREATED_DESC,
    RATING_DESC,
    PUBLICATION_DATE_DESC,
}
