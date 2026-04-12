package com.example.project_readeck.domain

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.project_readeck.data.ReadeckRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BookmarkActionsViewModel @Inject constructor(
    private val repository: ReadeckRepository
) : ViewModel() {

    private val _message = MutableSharedFlow<String>()
    val message = _message.asSharedFlow()

    fun deleteBookmark(id: String) {
        viewModelScope.launch {
            runCatching { repository.deleteBookmark(id) }
                .onFailure { _message.emit("Delete failed: ${it.message}") }
        }
    }

    fun archiveBookmark(id: String) {
        viewModelScope.launch {
            runCatching { repository.archiveBookmark(id) }
                .onFailure { _message.emit("Archive failed: ${it.message}") }
        }
    }

    fun unarchiveBookmark(id: String) {
        viewModelScope.launch {
            runCatching { repository.unarchiveBookmark(id) }
                .onFailure { _message.emit("Unarchive failed: ${it.message}") }
        }
    }

    fun getShareUrl(id: String, onUrl: (String) -> Unit) {
        viewModelScope.launch {
            runCatching { repository.getShareLink(id) }
                .onSuccess { onUrl(it.url) }
                .onFailure { _message.emit("Share failed: ${it.message}") }
        }
    }
}
