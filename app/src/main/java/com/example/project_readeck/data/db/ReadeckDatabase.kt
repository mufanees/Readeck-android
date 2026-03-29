package com.example.project_readeck.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [BookmarkEntity::class], version = 4, exportSchema = false)
abstract class ReadeckDatabase : RoomDatabase() {
    abstract fun bookmarkDao(): BookmarkDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE bookmarks ADD COLUMN isArchived INTEGER NOT NULL DEFAULT 0")
            }
        }

        // v2→v3: column nullability changed (title, description, authors, thumbnailUrl).
        // SQLite cannot ALTER column types; use destructive migration — data re-fetched from API.
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE bookmarks ADD COLUMN isMarked INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE bookmarks ADD COLUMN readProgress INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE bookmarks_new (
                        `id` TEXT NOT NULL,
                        `title` TEXT,
                        `url` TEXT NOT NULL,
                        `description` TEXT,
                        `authors` TEXT,
                        `published` TEXT,
                        `thumbnailUrl` TEXT,
                        `iconUrl` TEXT,
                        `isArchived` INTEGER NOT NULL DEFAULT 0,
                        PRIMARY KEY(`id`)
                    )
                """.trimIndent())
                db.execSQL("""
                    INSERT OR IGNORE INTO bookmarks_new
                    SELECT id, title, url, description, authors, published, thumbnailUrl, iconUrl, isArchived
                    FROM bookmarks
                """.trimIndent())
                db.execSQL("DROP TABLE bookmarks")
                db.execSQL("ALTER TABLE bookmarks_new RENAME TO bookmarks")
            }
        }
    }
}
