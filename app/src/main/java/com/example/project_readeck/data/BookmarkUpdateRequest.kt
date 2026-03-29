package com.example.project_readeck.data

import com.google.gson.annotations.SerializedName

data class BookmarkUpdateRequest(
    @SerializedName("is_marked") val isMarked: Boolean? = null,
    @SerializedName("is_archived") val isArchived: Boolean? = null,
    @SerializedName("is_deleted") val isDeleted: Boolean? = null,
    @SerializedName("read_progress") val readProgress: Int? = null,
    @SerializedName("read_anchor") val readAnchor: String? = null,
)
