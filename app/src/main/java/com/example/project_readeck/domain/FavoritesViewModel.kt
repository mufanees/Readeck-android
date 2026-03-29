package com.example.project_readeck.domain

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.project_readeck.data.ReadeckRepository
import com.example.project_readeck.data.datastore.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val repository: ReadeckRepository,
    private val prefsRepo: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<BookmarkListUiState>(BookmarkListUiState.Loading)
    val uiState = _uiState.asStateFlow()

    val listFontScale = prefsRepo.userPreferencesFlow
        .map { it.listFontScale }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1.0f)

    private var refreshDone = false

    init {
        viewModelScope.launch {
            repository.observeMarked().collect { bookmarks ->
                if (bookmarks.isNotEmpty()) {
                    _uiState.value = BookmarkListUiState.Success(bookmarks)
                } else if (refreshDone) {
                    _uiState.value = BookmarkListUiState.Success(emptyList())
                }
            }
        }
        refresh()
    }

    fun refresh() {
        refreshDone = false
        viewModelScope.launch {
            runCatching { repository.refreshBookmarks() }
                .onSuccess { refreshDone = true }
                .onFailure { e ->
                    refreshDone = true
                    if (_uiState.value is BookmarkListUiState.Loading) {
                        _uiState.value = BookmarkListUiState.Error(e.message ?: "Could not load favorites.")
                    }
                }
        }
    }
}
