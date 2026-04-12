package com.example.project_readeck.ui

import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.project_readeck.domain.BookmarkActionsViewModel
import com.example.project_readeck.domain.BookmarkListUiState

@Composable
fun BookmarkListContent(
    uiState: BookmarkListUiState,
    navController: NavHostController,
    listFontScale: Float,
    emptyMessage: String = "Nothing here yet",
    actionsViewModel: BookmarkActionsViewModel = hiltViewModel()
) {
    val density = LocalDensity.current
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        actionsViewModel.message.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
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
                                BookmarkListItem(
                                    bookmark = bookmark,
                                    onClick = { navController.navigate("reader/${bookmark.id}") },
                                    onDelete = { actionsViewModel.deleteBookmark(bookmark.id) },
                                    onArchive = {
                                        if (bookmark.isArchived) actionsViewModel.unarchiveBookmark(bookmark.id)
                                        else actionsViewModel.archiveBookmark(bookmark.id)
                                    },
                                    onHighlights = {
                                        navController.navigate("reader/${bookmark.id}?scrollToHighlight=true")
                                    },
                                    onShare = {
                                        actionsViewModel.getShareUrl(bookmark.id) { url ->
                                            val intent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, url)
                                                putExtra(Intent.EXTRA_TITLE, bookmark.title ?: "")
                                            }
                                            context.startActivity(Intent.createChooser(intent, null))
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
