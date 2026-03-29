package com.example.project_readeck.data

import com.google.gson.annotations.SerializedName

data class Annotation(
    @SerializedName("id") val id: String,
    @SerializedName("text") val text: String,
    @SerializedName("created") val created: String? = null,
    // annotationInfo (per-bookmark) fields
    @SerializedName("start_selector") val startSelector: String? = null,
    @SerializedName("start_offset") val startOffset: Int = 0,
    @SerializedName("end_selector") val endSelector: String? = null,
    @SerializedName("end_offset") val endOffset: Int = 0,
    // annotationSummary (global list) fields
    @SerializedName("bookmark_id") val bookmarkId: String? = null,
    @SerializedName("bookmark_title") val bookmarkTitle: String? = null,
    @SerializedName("bookmark_site_name") val bookmarkSiteName: String? = null,
)
