package com.example.project_readeck.domain

import com.example.project_readeck.data.Bookmark

sealed interface BookmarkListUiState {
    data object Loading : BookmarkListUiState
    data class Success(val bookmarks: List<Bookmark>) : BookmarkListUiState
    data class Error(val message: String) : BookmarkListUiState
}
