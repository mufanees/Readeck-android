package com.example.project_readeck.data

import com.google.gson.annotations.SerializedName

data class AnnotationRequest(
    @SerializedName("start_selector") val startSelector: String,
    @SerializedName("start_offset") val startOffset: Int,
    @SerializedName("end_selector") val endSelector: String,
    @SerializedName("end_offset") val endOffset: Int,
    @SerializedName("color") val color: String = "yellow"
)
