package com.yukiteka.android.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RawQuery
import androidx.room.Transaction
import androidx.sqlite.db.SupportSQLiteQuery
import kotlinx.coroutines.flow.Flow

@Dao
interface PublicationDao {
    @Query("SELECT * FROM publications WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<PublicationEntity?>

    @Query("SELECT * FROM publications WHERE id = :id LIMIT 1")
    suspend fun findById(id: String): PublicationEntity?

    @RawQuery(observedEntities = [PublicationEntity::class])
    fun observeRaw(query: SupportSQLiteQuery): Flow<List<PublicationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: PublicationEntity)

    @Query("SELECT * FROM publications")
    suspend fun findAll(): List<PublicationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<PublicationEntity>)

    @Query("DELETE FROM publications WHERE id NOT IN (:ids)")
    suspend fun deleteMissing(ids: List<String>)

    @Transaction
    suspend fun replaceAll(entities: List<PublicationEntity>) {
        upsertAll(entities)
        if (entities.isEmpty()) {
            deleteMissing(emptyList())
        } else {
            deleteMissing(entities.map { it.id })
        }
    }
}
