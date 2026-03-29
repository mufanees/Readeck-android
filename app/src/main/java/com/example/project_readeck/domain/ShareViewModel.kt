package com.example.project_readeck.domain

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.project_readeck.data.Bookmark
import com.example.project_readeck.data.ReadeckRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class ShareUiState {
    object Idle : ShareUiState()
    object Saving : ShareUiState()
    data class Success(val bookmark: Bookmark) : ShareUiState()
    data class Error(val message: String) : ShareUiState()
}

@HiltViewModel
class ShareViewModel @Inject constructor(
    private val repository: ReadeckRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ShareUiState>(ShareUiState.Idle)
    val uiState: StateFlow<ShareUiState> = _uiState

    fun saveUrl(url: String) {
        viewModelScope.launch {
            _uiState.value = ShareUiState.Saving
            try {
                val bookmark = repository.createBookmark(url)
                _uiState.value = ShareUiState.Success(bookmark)
            } catch (e: Exception) {
                _uiState.value = ShareUiState.Error(e.message ?: "Failed to save bookmark")
            }
        }
    }

    fun archiveBookmark(id: String) {
        viewModelScope.launch {
            try {
                repository.archiveBookmark(id)
                // Optionally update state if needed
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
}
