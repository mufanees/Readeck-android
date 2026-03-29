package com.example.project_readeck.data

import com.google.gson.annotations.SerializedName

data class BookmarkCreateRequest(
    @SerializedName("url")
    val url: String,
    
    @SerializedName("is_archived")
    val isArchived: Boolean = false,
    
    @SerializedName("tags")
    val tags: List<String> = emptyList()
)
