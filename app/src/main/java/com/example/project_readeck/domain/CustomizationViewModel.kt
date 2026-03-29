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
class CustomizationViewModel @Inject constructor(
    private val prefsRepo: UserPreferencesRepository
) : ViewModel() {

    val prefs = prefsRepo.userPreferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    fun setFontSize(size: Float) { viewModelScope.launch { prefsRepo.updateFontSize(size) } }
    fun setLineHeight(height: Float) { viewModelScope.launch { prefsRepo.updateLineHeight(height) } }
    fun setFontFamily(family: String) { viewModelScope.launch { prefsRepo.updateFontFamily(family) } }
    fun setTheme(theme: String) { viewModelScope.launch { prefsRepo.updateTheme(theme) } }
}
