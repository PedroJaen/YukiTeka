package com.yukiteka.android.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RawQuery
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
}
