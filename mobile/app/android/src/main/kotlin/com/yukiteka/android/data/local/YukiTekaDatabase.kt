package com.yukiteka.android.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [PublicationEntity::class],
    version = YukiTekaDatabase.VERSION,
    exportSchema = true,
)
abstract class YukiTekaDatabase : RoomDatabase() {
    abstract fun publicationDao(): PublicationDao

    companion object {
        const val VERSION = 2
        const val NAME = "yukiteka.db"

        /**
         * Adds the collection model to an existing library.
         *
         * Every existing row keeps its previous behaviour: it becomes a
         * standalone publication without units or a published total.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE publications ADD COLUMN kind TEXT NOT NULL DEFAULT 'SINGLE'",
                )
                db.execSQL(
                    "ALTER TABLE publications ADD COLUMN totalPublished INTEGER",
                )
                db.execSQL(
                    "ALTER TABLE publications ADD COLUMN unitsJson TEXT NOT NULL DEFAULT '[]'",
                )
                db.execSQL(
                    "ALTER TABLE publications ADD COLUMN collectionId TEXT",
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_publications_kind " +
                        "ON publications (kind)",
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_publications_collectionId " +
                        "ON publications (collectionId)",
                )
            }
        }

        fun build(context: Context, name: String = NAME): YukiTekaDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                YukiTekaDatabase::class.java,
                name,
            )
                .addMigrations(MIGRATION_1_2)
                .build()
    }
}
