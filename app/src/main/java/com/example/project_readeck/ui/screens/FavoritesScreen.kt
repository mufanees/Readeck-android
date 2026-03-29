package com.example.project_readeck.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.project_readeck.domain.FavoritesViewModel
import com.example.project_readeck.ui.BookmarkListContent

@Composable
fun FavoritesScreen(navController: NavHostController, viewModel: FavoritesViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val listFontScale by viewModel.listFontScale.collectAsStateWithLifecycle()
    BookmarkListContent(
        uiState = uiState,
        navController = navController,
        listFontScale = listFontScale,
        emptyMessage = "No favorites yet"
    )
}
