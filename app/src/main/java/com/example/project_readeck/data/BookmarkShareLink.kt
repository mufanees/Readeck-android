package com.example.project_readeck.data

import com.google.gson.annotations.SerializedName

data class BookmarkShareLink(
    @SerializedName("url") val url: String,
    @SerializedName("expires") val expires: String? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("id") val id: String? = null
)
