package com.yukiteka.android.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [PublicationEntity::class],
    version = YukiTekaDatabase.VERSION,
    exportSchema = true,
)
abstract class YukiTekaDatabase : RoomDatabase() {
    abstract fun publicationDao(): PublicationDao

    companion object {
        const val VERSION = 1
        const val NAME = "yukiteka.db"

        fun build(context: Context, name: String = NAME): YukiTekaDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                YukiTekaDatabase::class.java,
                name,
            ).build()
    }
}
