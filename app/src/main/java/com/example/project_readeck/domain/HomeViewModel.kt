package com.example.project_readeck.domain

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.project_readeck.data.ReadeckRepository
import com.example.project_readeck.data.datastore.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class SortOption(val apiValue: String?, val label: String) {
    DEFAULT(null, "Default"),
    NEWEST("-created", "Newest first"),
    OLDEST("created", "Oldest first"),
    TITLE_AZ("title", "Title A–Z"),
    TITLE_ZA("-title", "Title Z–A"),
    READING_TIME("duration", "Shortest first"),
    READING_TIME_DESC("-duration", "Longest first")
}

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: ReadeckRepository,
    private val prefsRepo: UserPreferencesRepository
) : ViewModel() {

    val listFontScale = prefsRepo.userPreferencesFlow
        .map { it.listFontScale }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1.0f)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _sortOption = MutableStateFlow(SortOption.DEFAULT)
    val sortOption = _sortOption.asStateFlow()

    // Drives the loading/error overlay for the default Room-backed view
    private val _isRefreshing = MutableStateFlow(true)
    private val _refreshError = MutableStateFlow<String?>(null)

    val uiState: StateFlow<BookmarkListUiState> =
        combine(_searchQuery, _sortOption) { q, s -> q to s }
            .debounce { (q, _) -> if (q.isBlank()) 0L else 300L }
            .flatMapLatest { (query, sort) ->
                if (query.isBlank() && sort == SortOption.DEFAULT) {
                    // Default view: Room cache as source of truth
                    combine(
                        repository.observeLibrary(),
                        _isRefreshing,
                        _refreshError
                    ) { books, refreshing, error ->
                        when {
                            books.isNotEmpty() -> BookmarkListUiState.Success(books)
                            refreshing -> BookmarkListUiState.Loading
                            error != null -> BookmarkListUiState.Error(error)
                            else -> BookmarkListUiState.Success(emptyList())
                        }
                    }
                } else {
                    // Search or non-default sort: call API directly (transient, not cached)
                    flow {
                        emit(BookmarkListUiState.Loading)
                        runCatching {
                            repository.searchBookmarks(
                                query = query.ifBlank { null },
                                sort = sort.apiValue
                            )
                        }
                            .onSuccess { emit(BookmarkListUiState.Success(it)) }
                            .onFailure { e ->
                                emit(
                                    BookmarkListUiState.Error(
                                        "Search failed: ${e.message ?: "Check connection."}"
                                    )
                                )
                            }
                    }
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BookmarkListUiState.Loading)

    init {
        viewModelScope.launch {
            prefsRepo.userPreferencesFlow
                .map { it.serverUrl to it.apiToken }
                .distinctUntilChanged()
                .collect { refresh() }
        }
    }

    fun setSearchQuery(query: String) { _searchQuery.value = query }
    fun setSortOption(option: SortOption) { _sortOption.value = option }

    fun saveUrl(url: String) {
        viewModelScope.launch { runCatching { repository.createBookmark(url) } }
    }

    fun refresh() {
        _isRefreshing.value = true
        _refreshError.value = null
        viewModelScope.launch {
            runCatching { repository.refreshBookmarks() }
                .onSuccess { _isRefreshing.value = false }
                .onFailure { e ->
                    _isRefreshing.value = false
                    _refreshError.value = "Could not connect to server.\n${e.message ?: "Check Settings."}"
                }
        }
    }
}
