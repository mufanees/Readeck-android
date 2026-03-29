package com.example.project_readeck.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.project_readeck.domain.BookmarkListUiState

@Composable
fun BookmarkListContent(
    uiState: BookmarkListUiState,
    navController: NavHostController,
    listFontScale: Float,
    emptyMessage: String = "Nothing here yet"
) {
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density, density.fontScale * listFontScale)) {
        when (uiState) {
            is BookmarkListUiState.Loading -> LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            is BookmarkListUiState.Error -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    uiState.message,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(24.dp)
                )
            }
            is BookmarkListUiState.Success -> {
                if (uiState.bookmarks.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(emptyMessage, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(top = 8.dp, bottom = 88.dp)
                    ) {
                        items(uiState.bookmarks, key = { it.id }) { bookmark ->
                            BookmarkListItem(bookmark = bookmark) {
                                navController.navigate("reader/${bookmark.id}")
                            }
                        }
                    }
                }
            }
        }
    }
}
