package com.example.project_readeck.data.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {

    @Query("SELECT * FROM bookmarks WHERE isArchived = 0 ORDER BY title ASC")
    fun observeLibrary(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks WHERE isArchived = 1 ORDER BY title ASC")
    fun observeArchived(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks WHERE id = :id")
    suspend fun getById(id: String): BookmarkEntity?

    @Upsert
    suspend fun upsertAll(bookmarks: List<BookmarkEntity>)

    @Query("UPDATE bookmarks SET isArchived = :archived WHERE id = :id")
    suspend fun setArchived(id: String, archived: Boolean)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM bookmarks WHERE isMarked = 1 AND isArchived = 0 ORDER BY title ASC")
    fun observeMarked(): Flow<List<BookmarkEntity>>

    @Query("UPDATE bookmarks SET isMarked = :marked WHERE id = :id")
    suspend fun setMarked(id: String, marked: Boolean)

    @Query("UPDATE bookmarks SET readProgress = :progress WHERE id = :id")
    suspend fun setReadProgress(id: String, progress: Int)
}
