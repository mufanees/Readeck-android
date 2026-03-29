package com.example.project_readeck.domain

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.project_readeck.data.Annotation
import com.example.project_readeck.data.ReadeckRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface HighlightsUiState {
    data object Loading : HighlightsUiState
    data class Success(val annotations: List<Annotation>) : HighlightsUiState
    data class Error(val message: String) : HighlightsUiState
}

@HiltViewModel
class HighlightsViewModel @Inject constructor(
    private val repository: ReadeckRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<HighlightsUiState>(HighlightsUiState.Loading)
    val uiState = _uiState.asStateFlow()

    init {
        load()
    }

    fun load(showLoading: Boolean = true) {
        viewModelScope.launch {
            if (showLoading) _uiState.value = HighlightsUiState.Loading
            runCatching { repository.getAnnotations() }
                .onSuccess { _uiState.value = HighlightsUiState.Success(it) }
                .onFailure { _uiState.value = HighlightsUiState.Error(it.message ?: "Could not load highlights.") }
        }
    }

    fun refresh() = load(showLoading = false)
}
