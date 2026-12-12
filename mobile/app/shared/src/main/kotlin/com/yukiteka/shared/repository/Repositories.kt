package com.yukiteka.shared.repository

import com.yukiteka.shared.model.LibraryDocument
import com.yukiteka.shared.model.Publication
import com.yukiteka.shared.query.PublicationQuery
import kotlinx.coroutines.flow.Flow

interface PublicationRepository {
    fun observe(query: PublicationQuery): Flow<List<Publication>>
    fun observeById(id: String): Flow<Publication?>
    suspend fun findById(id: String): Publication?
    suspend fun save(publication: Publication)
}

interface LibraryRepository {
    suspend fun load(): LibraryDocument?
    suspend fun save(document: LibraryDocument)
}
