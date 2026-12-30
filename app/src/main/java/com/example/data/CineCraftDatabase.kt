package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [VideoProjectEntity::class], version = 14, exportSchema = false)
abstract class CineCraftDatabase : RoomDatabase() {
    abstract fun videoProjectDao(): VideoProjectDao

    companion object {
        @Volatile
        private var INSTANCE: CineCraftDatabase? = null

        private val MIGRATION_13_14 = object : Migration(13, 14) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE video_projects ADD COLUMN audioTrackUri TEXT")
                db.execSQL("ALTER TABLE video_projects ADD COLUMN musicVolume REAL NOT NULL DEFAULT 0.65")
                db.execSQL("ALTER TABLE video_projects ADD COLUMN textOverlaysJson TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE video_projects ADD COLUMN hasSeenQuickGuide INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getDatabase(context: Context): CineCraftDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CineCraftDatabase::class.java,
                    "cinecraft_database"
                )
                    .addMigrations(MIGRATION_13_14)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
