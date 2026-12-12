package com.yukiteka.android.data

import com.yukiteka.android.data.local.PublicationDao
import com.yukiteka.shared.model.Publication
import com.yukiteka.shared.query.PublicationQuery
import com.yukiteka.shared.repository.PublicationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomPublicationRepository(
    private val dao: PublicationDao,
) : PublicationRepository {
    override fun observe(query: PublicationQuery): Flow<List<Publication>> =
        dao.observeRaw(PublicationQuerySql.build(query))
            .map { entities -> entities.map { it.toDomain() } }

    override fun observeById(id: String): Flow<Publication?> =
        dao.observeById(id).map { it?.toDomain() }

    override suspend fun findById(id: String): Publication? =
        dao.findById(id)?.toDomain()

    override suspend fun save(publication: Publication) {
        dao.upsert(publication.toEntity())
    }
}
