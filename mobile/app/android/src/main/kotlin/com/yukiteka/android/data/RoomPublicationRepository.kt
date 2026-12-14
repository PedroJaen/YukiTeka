package com.yukiteka.android.data

import com.yukiteka.android.data.local.PublicationDao
import com.yukiteka.android.data.sync.LocalLibrarySyncStore
import com.yukiteka.shared.model.LibraryDocument
import com.yukiteka.shared.model.Publication
import com.yukiteka.shared.query.PublicationQuery
import com.yukiteka.shared.repository.PublicationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant

class RoomPublicationRepository(
    private val dao: PublicationDao,
) : PublicationRepository, LocalLibrarySyncStore {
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

    override suspend fun snapshotLibrary(
        libraryId: String,
        createdAt: Instant,
        now: Instant,
    ): LibraryDocument {
        val publications = dao.findAll().map { it.toDomain() }
        return LibraryDocument(
            libraryId = libraryId,
            createdAt = createdAt,
            updatedAt = publications.maxOfOrNull { it.updatedAt } ?: now,
            publications = publications,
        )
    }

    override suspend fun replaceAll(publications: List<Publication>) {
        dao.replaceAll(publications.map { it.toEntity() })
    }
}
