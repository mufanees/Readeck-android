package com.example.project_readeck.domain

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.project_readeck.data.Annotation
import com.example.project_readeck.data.Bookmark
import com.example.project_readeck.data.ReadeckRepository
import com.example.project_readeck.data.datastore.UserPreferences
import com.example.project_readeck.data.datastore.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface ReaderUiState {
    data object Loading : ReaderUiState
    data class Success(val bookmark: Bookmark, val content: String) : ReaderUiState
    data class Error(val message: String) : ReaderUiState
}

data class SelectionInfo(
    val text: String,
    val startSelector: String,
    val startOffset: Int,
    val endSelector: String,
    val endOffset: Int
)

@HiltViewModel
class ReaderViewModel @Inject constructor(
    private val repository: ReadeckRepository,
    private val prefsRepo: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ReaderUiState>(ReaderUiState.Loading)
    val uiState = _uiState.asStateFlow()

    val readingPrefs = prefsRepo.userPreferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    private val _progress = MutableStateFlow(0f)
    val progress = _progress.asStateFlow()

    private val _annotations = MutableStateFlow<List<Annotation>>(emptyList())
    val annotations = _annotations.asStateFlow()

    private val _currentSelection = MutableStateFlow<SelectionInfo?>(null)
    val currentSelection = _currentSelection.asStateFlow()

    private val _hasActiveSelection = MutableStateFlow(false)
    val hasActiveSelection = _hasActiveSelection.asStateFlow()

    private var selectionClearJob: Job? = null

    private val _highlightCreated = MutableStateFlow(false)
    val highlightCreated = _highlightCreated.asStateFlow()

    private val _highlightError = MutableStateFlow<String?>(null)
    val highlightError = _highlightError.asStateFlow()

    private val _archiveDone = MutableStateFlow(false)
    val archiveDone = _archiveDone.asStateFlow()

    private val _unarchiveDone = MutableStateFlow(false)
    val unarchiveDone = _unarchiveDone.asStateFlow()

    private val _isScrollingDown = MutableStateFlow(false)
    val isScrollingDown = _isScrollingDown.asStateFlow()

    private val _isFavorite = MutableStateFlow(false)
    val isFavorite = _isFavorite.asStateFlow()

    private val _isRead = MutableStateFlow(false)
    val isRead = _isRead.asStateFlow()

    private val _deleteDone = MutableStateFlow(false)
    val deleteDone = _deleteDone.asStateFlow()

    private val _shareLink = MutableStateFlow<String?>(null)
    val shareLink = _shareLink.asStateFlow()

    private val _actionError = MutableStateFlow<String?>(null)
    val actionError = _actionError.asStateFlow()

    private val _scrollToAnnotationId = MutableStateFlow<String?>(null)
    val scrollToAnnotationId = _scrollToAnnotationId.asStateFlow()

    fun scrollToAnnotation(id: String) {
        _scrollToAnnotationId.value = id
    }

    fun scrollToAnnotationHandled() {
        _scrollToAnnotationId.value = null
    }

    fun updateProgress(f: Float) {
        _progress.value = f
        if (f >= 0.95f && !_isRead.value) {
            val id = (uiState.value as? ReaderUiState.Success)?.bookmark?.id ?: return
            _isRead.value = true
            viewModelScope.launch {
                runCatching { repository.markAsRead(id) }
            }
        }
    }

    fun onScrollDirectionChanged(isDown: Boolean) { _isScrollingDown.value = isDown }

    fun onSelectionChanged(text: String, startSelector: String, startOffset: Int, endSelector: String, endOffset: Int) {
        selectionClearJob?.cancel()
        _currentSelection.value = SelectionInfo(text, startSelector, startOffset, endSelector, endOffset)
        _hasActiveSelection.value = true
    }

    fun onSelectionCleared() {
        // Keep currentSelection so createHighlight() can still use it if FAB is tapped
        // within the debounce window. Only hide the FAB after 500ms.
        selectionClearJob?.cancel()
        selectionClearJob = viewModelScope.launch {
            delay(500)
            _hasActiveSelection.value = false
        }
    }

    fun createHighlight() {
        val selection = _currentSelection.value ?: run {
            _highlightError.value = "No text selected"
            return
        }
        val bookmarkId = (uiState.value as? ReaderUiState.Success)?.bookmark?.id ?: return
        viewModelScope.launch {
            runCatching {
                repository.createAnnotation(bookmarkId, selection.startSelector, selection.startOffset, selection.endSelector, selection.endOffset)
                repository.getBookmarkAnnotations(bookmarkId)
            }.onSuccess { updated ->
                _annotations.value = updated
                _currentSelection.value = null
                selectionClearJob?.cancel()
                _hasActiveSelection.value = false
                _highlightCreated.value = true
            }.onFailure { e ->
                _highlightError.value = "Highlight failed: ${e.message}"
            }
        }
    }

    fun markAsReadOnClose() {
        if (_isRead.value) return
        val id = (uiState.value as? ReaderUiState.Success)?.bookmark?.id ?: return
        _isRead.value = true
        viewModelScope.launch {
            runCatching { repository.markAsRead(id) }
        }
    }

    fun highlightCreatedHandled() { _highlightCreated.value = false }
    fun highlightErrorHandled() { _highlightError.value = null }
    fun archiveDoneHandled() { _archiveDone.value = false }
    fun unarchiveDoneHandled() { _unarchiveDone.value = false }
    fun shareLinkHandled() { _shareLink.value = null }
    fun deleteDoneHandled() { _deleteDone.value = false }
    fun actionErrorHandled() { _actionError.value = null }

    fun archiveBookmark() {
        val bookmarkId = (uiState.value as? ReaderUiState.Success)?.bookmark?.id ?: return
        viewModelScope.launch {
            runCatching { repository.archiveBookmark(bookmarkId) }
                .onSuccess { _archiveDone.value = true }
                .onFailure { _highlightError.value = "Archive failed: ${it.message}" }
        }
    }

    fun unarchiveBookmark() {
        val current = uiState.value as? ReaderUiState.Success ?: return
        viewModelScope.launch {
            runCatching { repository.unarchiveBookmark(current.bookmark.id) }
                .onSuccess {
                    _uiState.value = current.copy(bookmark = current.bookmark.copy(isArchived = false))
                    _unarchiveDone.value = true
                }
                .onFailure { _highlightError.value = "Unarchive failed: ${it.message}" }
        }
    }

    fun toggleFavorite() {
        val id = (uiState.value as? ReaderUiState.Success)?.bookmark?.id ?: return
        val current = _isFavorite.value
        _isFavorite.value = !current
        viewModelScope.launch {
            runCatching { if (current) repository.unmarkFavorite(id) else repository.markFavorite(id) }
                .onFailure { _isFavorite.value = current; _actionError.value = "Failed: ${it.message}" }
        }
    }

    fun toggleRead() {
        val id = (uiState.value as? ReaderUiState.Success)?.bookmark?.id ?: return
        val current = _isRead.value
        _isRead.value = !current
        viewModelScope.launch {
            runCatching { if (current) repository.markAsUnread(id) else repository.markAsRead(id) }
                .onFailure { _isRead.value = current; _actionError.value = "Failed: ${it.message}" }
        }
    }

    fun deleteBookmark() {
        val id = (uiState.value as? ReaderUiState.Success)?.bookmark?.id ?: return
        viewModelScope.launch {
            runCatching { repository.deleteBookmark(id) }
                .onSuccess { _deleteDone.value = true }
                .onFailure { _actionError.value = "Delete failed: ${it.message}" }
        }
    }

    fun fetchShareLink() {
        val id = (uiState.value as? ReaderUiState.Success)?.bookmark?.id ?: return
        viewModelScope.launch {
            runCatching { repository.getShareLink(id) }
                .onSuccess { _shareLink.value = it.url }
                .onFailure { _actionError.value = "Share failed: ${it.message}" }
        }
    }

    fun loadArticle(id: String) {
        viewModelScope.launch {
            _uiState.value = ReaderUiState.Loading
            _progress.value = 0f
            _annotations.value = emptyList()
            runCatching {
                supervisorScope {
                    val detailsDeferred = async { repository.getBookmarkDetails(id) }
                    val contentDeferred = async { repository.getArticleContent(id) }
                    val annotationsDeferred = async {
                        runCatching { repository.getBookmarkAnnotations(id) }.getOrDefault(emptyList())
                    }
                    Triple(detailsDeferred.await(), contentDeferred.await(), annotationsDeferred.await())
                }
            }.onSuccess { (bookmark, content, annotations) ->
                _annotations.value = annotations
                if (content != null) {
                    _uiState.value = ReaderUiState.Success(bookmark, content)
                    _isFavorite.value = bookmark.isMarked
                    _isRead.value = bookmark.readProgress >= 100
                } else {
                    _uiState.value = ReaderUiState.Error("Article content is empty.")
                }
            }.onFailure { e ->
                _uiState.value = ReaderUiState.Error(e.message ?: "Unknown error.")
            }
        }
    }
}
