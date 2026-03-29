package com.example.project_readeck.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.project_readeck.data.Bookmark
import com.example.project_readeck.data.BookmarkIcon
import com.example.project_readeck.data.BookmarkResources
import com.example.project_readeck.data.Thumbnail

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val id: String,
    val title: String?,
    val url: String,
    val description: String?,
    val authors: String?,
    val published: String?,
    val thumbnailUrl: String?,
    val iconUrl: String?,
    val isArchived: Boolean = false,
    val isMarked: Boolean = false,
    val readProgress: Int = 0
)

fun BookmarkEntity.toBookmark() = Bookmark(
    id = id,
    title = title,
    url = url,
    description = description,
    authors = if (authors.isNullOrEmpty()) null else authors.split(","),
    published = published,
    isArchived = isArchived,
    isMarked = isMarked,
    readProgress = readProgress,
    resources = if (thumbnailUrl != null) {
        BookmarkResources(
            thumbnail = Thumbnail(thumbnailUrl),
            icon = iconUrl?.let { BookmarkIcon(it) }
        )
    } else null
)

fun Bookmark.toEntity() = BookmarkEntity(
    id = id,
    title = title,
    url = url,
    description = description,
    authors = authors?.joinToString(",") ?: "",
    published = published,
    thumbnailUrl = thumbnailUrl,
    iconUrl = iconUrl,
    isArchived = isArchived,
    isMarked = isMarked,
    readProgress = readProgress
)
