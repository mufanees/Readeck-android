package com.example.project_readeck.data

import com.google.gson.annotations.SerializedName

/**
 * Represents a bookmark from the Readeck API.
 */
data class Bookmark(
    @SerializedName("id")
    val id: String = "",

    @SerializedName("title")
    val title: String? = null,

    @SerializedName("url")
    val url: String = "",

    @SerializedName("description")
    val description: String? = null,

    @SerializedName("authors")
    val authors: List<String>? = null,

    @SerializedName("published")
    val published: String? = null,

    @SerializedName("reading_time")
    val readingTime: Int? = null,

    @SerializedName("site_name")
    val siteName: String? = null,

    @SerializedName("is_archived")
    val isArchived: Boolean = false,

    @SerializedName("is_marked")
    val isMarked: Boolean = false,

    @SerializedName("read_progress")
    val readProgress: Int = 0,

    @SerializedName("word_count")
    val wordCount: Int? = null,

    @SerializedName("resources")
    private val resources: BookmarkResources? = null
) {
    val thumbnailUrl: String?
        get() = resources?.thumbnail?.src

    val iconUrl: String?
        get() = resources?.icon?.src
}

data class BookmarkResources(
    @SerializedName("thumbnail")
    val thumbnail: Thumbnail,
    @SerializedName("icon")
    val icon: BookmarkIcon? = null
)

data class Thumbnail(
    @SerializedName("src")
    val src: String
)

data class BookmarkIcon(
    @SerializedName("src")
    val src: String
)
