package com.example.project_readeck.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferencesRepository(private val context: Context) {

    companion object {
        val SERVER_URL = stringPreferencesKey("server_url")
        val API_TOKEN = stringPreferencesKey("api_token")
        val FONT_SIZE = floatPreferencesKey("font_size")
        val LINE_HEIGHT = floatPreferencesKey("line_height")
        val FONT_FAMILY = stringPreferencesKey("font_family")
        val THEME = stringPreferencesKey("theme")
        val APP_THEME = stringPreferencesKey("app_theme")
        val LIST_FONT_SCALE = floatPreferencesKey("list_font_scale")
    }

    val userPreferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            serverUrl = prefs[SERVER_URL] ?: com.example.project_readeck.AppConstants.DEFAULT_SERVER_URL,
            apiToken = prefs[API_TOKEN] ?: "",
            fontSize = prefs[FONT_SIZE] ?: 18f,
            lineHeight = prefs[LINE_HEIGHT] ?: 1.6f,
            fontFamily = prefs[FONT_FAMILY] ?: "serif",
            theme = prefs[THEME] ?: "light",
            appTheme = prefs[APP_THEME] ?: "system",
            listFontScale = prefs[LIST_FONT_SCALE] ?: 1.0f
        )
    }

    suspend fun updateServerUrl(url: String) { context.dataStore.edit { it[SERVER_URL] = url } }
    suspend fun updateApiToken(token: String) { context.dataStore.edit { it[API_TOKEN] = token.filter { it.code in 0x21..0x7E } } }
    suspend fun updateFontSize(size: Float) { context.dataStore.edit { it[FONT_SIZE] = size } }
    suspend fun updateLineHeight(height: Float) { context.dataStore.edit { it[LINE_HEIGHT] = height } }
    suspend fun updateFontFamily(family: String) { context.dataStore.edit { it[FONT_FAMILY] = family } }
    suspend fun updateTheme(theme: String) { context.dataStore.edit { it[THEME] = theme } }
    suspend fun updateAppTheme(theme: String) { context.dataStore.edit { it[APP_THEME] = theme } }
    suspend fun updateListFontScale(scale: Float) { context.dataStore.edit { it[LIST_FONT_SCALE] = scale.coerceIn(0.8f, 1.6f) } }
}
