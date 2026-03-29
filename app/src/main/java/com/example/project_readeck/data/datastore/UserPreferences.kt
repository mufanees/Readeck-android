package com.example.project_readeck.data.datastore

data class UserPreferences(
    val serverUrl: String = "",
    val apiToken: String = "",
    val fontSize: Float = 18f,
    val lineHeight: Float = 1.6f,
    val fontFamily: String = "serif",   // "serif" | "sans"
    val theme: String = "light",        // "light" | "sepia" | "dark"
    val appTheme: String = "system",    // "light" | "dark" | "system"
    val listFontScale: Float = 1.0f     // multiplier for list view text size
)
