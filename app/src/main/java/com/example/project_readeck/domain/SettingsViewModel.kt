package com.example.project_readeck.domain

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.project_readeck.data.datastore.UserPreferences
import com.example.project_readeck.data.datastore.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val prefsRepo: UserPreferencesRepository
) : ViewModel() {

    val prefs = prefsRepo.userPreferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    fun saveServerUrl(url: String) {
        viewModelScope.launch { prefsRepo.updateServerUrl(url) }
    }

    fun saveApiToken(token: String) {
        viewModelScope.launch { prefsRepo.updateApiToken(token) }
    }

    fun saveAppTheme(theme: String) {
        viewModelScope.launch { prefsRepo.updateAppTheme(theme) }
    }

    fun saveListFontScale(scale: Float) {
        viewModelScope.launch { prefsRepo.updateListFontScale(scale) }
    }
}
