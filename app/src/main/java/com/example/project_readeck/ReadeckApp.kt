package com.example.project_readeck

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.BorderColor
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.project_readeck.domain.ArchiveViewModel
import com.example.project_readeck.domain.BookmarkListUiState
import com.example.project_readeck.domain.HomeViewModel
import com.example.project_readeck.domain.ReaderUiState
import com.example.project_readeck.domain.ReaderViewModel
import com.example.project_readeck.domain.SortOption
import com.example.project_readeck.ui.BookmarkListContent
import com.example.project_readeck.ui.BookmarkListItem
import com.example.project_readeck.ui.ReadableContentView
import com.example.project_readeck.ui.screens.CustomizationSheet
import com.example.project_readeck.ui.screens.FavoritesScreen
import com.example.project_readeck.ui.screens.HighlightsScreen
import com.example.project_readeck.ui.screens.SettingsScreen
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat


@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ReadeckApp() {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = "main",
        modifier = Modifier.fillMaxSize()
    ) {
        composable("main") {
            MainScreen(navController = navController)
        }
        composable(
            route = "reader/{bookmarkId}?scrollToHighlight={scrollToHighlight}",
            arguments = listOf(
                navArgument("bookmarkId") { type = NavType.StringType },
                navArgument("scrollToHighlight") { type = NavType.BoolType; defaultValue = false }
            )
        ) { backStackEntry ->
            val bookmarkId = backStackEntry.arguments?.getString("bookmarkId") ?: ""
            val scrollToHighlight = backStackEntry.arguments?.getBoolean("scrollToHighlight") ?: false
            ReaderScreen(bookmarkId = bookmarkId, scrollToHighlight = scrollToHighlight, onBack = { navController.popBackStack() })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun MainScreen(navController: NavHostController) {
    val rootPagerState = rememberPagerState(pageCount = { 3 })
    val rootScope = rememberCoroutineScope()
    val homeViewModel: HomeViewModel = hiltViewModel()

    val isOnLibraryTab = rootPagerState.currentPage == 0
    val searchQuery by homeViewModel.searchQuery.collectAsStateWithLifecycle()
    val sortOption by homeViewModel.sortOption.collectAsStateWithLifecycle()
    var searchActive by rememberSaveable { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }

    // Auto-focus the text field when search becomes active
    LaunchedEffect(searchActive) {
        if (searchActive) {
            runCatching { focusRequester.requestFocus() }
        }
    }
    // Close search when navigating away from Library tab
    LaunchedEffect(isOnLibraryTab) {
        if (!isOnLibraryTab && searchActive) {
            searchActive = false
            homeViewModel.setSearchQuery("")
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                navigationIcon = {
                    if (searchActive) {
                        IconButton(onClick = {
                            searchActive = false
                            homeViewModel.setSearchQuery("")
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Close search")
                        }
                    }
                },
                title = {
                    if (searchActive) {
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { homeViewModel.setSearchQuery(it) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            decorationBox = { innerTextField ->
                                Box(contentAlignment = Alignment.CenterStart) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            "Search library…",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    innerTextField()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester)
                        )
                    } else {
                        Text("Readeck", fontWeight = FontWeight.Bold)
                    }
                },
                actions = {
                    if (searchActive && searchQuery.isNotBlank()) {
                        IconButton(onClick = { homeViewModel.setSearchQuery("") }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search")
                        }
                    }
                    if (isOnLibraryTab && !searchActive) {
                        IconButton(onClick = { searchActive = true }) {
                            Icon(Icons.Filled.Search, contentDescription = "Search")
                        }
                    }
                    if (isOnLibraryTab) {
                        Box {
                            IconButton(onClick = { showSortMenu = true }) {
                                Icon(
                                    Icons.AutoMirrored.Filled.Sort,
                                    contentDescription = "Sort",
                                    tint = if (sortOption != SortOption.DEFAULT)
                                        MaterialTheme.colorScheme.primary
                                    else
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            DropdownMenu(
                                expanded = showSortMenu,
                                onDismissRequest = { showSortMenu = false }
                            ) {
                                SortOption.entries.forEach { option ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                option.label,
                                                fontWeight = if (option == sortOption) FontWeight.SemiBold else FontWeight.Normal,
                                                color = if (option == sortOption) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                            )
                                        },
                                        onClick = {
                                            homeViewModel.setSortOption(option)
                                            showSortMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            )
        },
        bottomBar = {
            val navItemColors = NavigationBarItemDefaults.colors(
                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
                    label = { Text("Library") },
                    selected = rootPagerState.currentPage == 0,
                    onClick = { rootScope.launch { rootPagerState.animateScrollToPage(0) } },
                    colors = navItemColors
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Favorite, contentDescription = "Favorites") },
                    label = { Text("Favorites") },
                    selected = rootPagerState.currentPage == 1,
                    onClick = { rootScope.launch { rootPagerState.animateScrollToPage(1) } },
                    colors = navItemColors
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Settings, contentDescription = "Settings") },
                    label = { Text("Settings") },
                    selected = rootPagerState.currentPage == 2,
                    onClick = { rootScope.launch { rootPagerState.animateScrollToPage(2) } },
                    colors = navItemColors
                )
            }
        }
    ) { innerPadding ->
        HorizontalPager(
            state = rootPagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) { page ->
            when (page) {
                0 -> HomeScreen(navController = navController, searchActive = searchActive)
                1 -> FavoritesScreen(navController = navController)
                2 -> SettingsScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    navController: NavHostController,
    searchActive: Boolean = false,
    viewModel: HomeViewModel = hiltViewModel(),
    archiveViewModel: ArchiveViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val archiveState by archiveViewModel.uiState.collectAsStateWithLifecycle()
    val listFontScale by viewModel.listFontScale.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    val isSearching = searchActive && searchQuery.isNotBlank()

    val tabs = listOf("Library", "Archive", "Highlights")
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val coroutineScope = rememberCoroutineScope()
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var addUrl by rememberSaveable { mutableStateOf("") }

    Box(modifier = Modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.surfaceContainerLowest)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (isSearching) {
                // Full-screen search results, no tabs
                BookmarkListContent(
                    uiState = uiState,
                    navController = navController,
                    listFontScale = listFontScale,
                    emptyMessage = "No results for \"$searchQuery\""
                )
            } else {
                PrimaryTabRow(selectedTabIndex = pagerState.currentPage) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = pagerState.currentPage == index,
                            onClick = { coroutineScope.launch { pagerState.animateScrollToPage(index) } },
                            text = {
                                Text(
                                    title,
                                    color = if (pagerState.currentPage == index) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = if (pagerState.currentPage == index) FontWeight.SemiBold else FontWeight.Normal
                                )
                            }
                        )
                    }
                }
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.weight(1f)
                ) { page ->
                    when (page) {
                        0 -> BookmarkListContent(uiState, navController, listFontScale)
                        1 -> BookmarkListContent(archiveState, navController, listFontScale, emptyMessage = "Archive is empty")
                        2 -> HighlightsTabContent(navController)
                    }
                }
            }
        }

        if (!isSearching) {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(24.dp),
                shape = MaterialTheme.shapes.extraLarge,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add article", tint = Color.White)
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false; addUrl = "" },
            title = { Text("Add Article") },
            text = {
                OutlinedTextField(
                    value = addUrl,
                    onValueChange = { addUrl = it },
                    label = { Text("URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (addUrl.isNotBlank()) {
                        viewModel.saveUrl(addUrl)
                        showAddDialog = false
                        addUrl = ""
                    }
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false; addUrl = "" }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun HighlightsTabContent(navController: NavHostController) {
    HighlightsScreen(navController = navController)
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    bookmarkId: String,
    scrollToHighlight: Boolean = false,
    onBack: () -> Unit = {},
    viewModel: ReaderViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val prefs by viewModel.readingPrefs.collectAsStateWithLifecycle()
    val resolvedReaderTheme = if (prefs.theme == "system") {
        val nightMode = androidx.compose.ui.platform.LocalConfiguration.current.uiMode and
            android.content.res.Configuration.UI_MODE_NIGHT_MASK
        if (nightMode == android.content.res.Configuration.UI_MODE_NIGHT_YES) "dark" else "light"
    } else {
        prefs.theme
    }
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val annotations by viewModel.annotations.collectAsStateWithLifecycle()
    val highlightError by viewModel.highlightError.collectAsStateWithLifecycle()
    val archiveDone by viewModel.archiveDone.collectAsStateWithLifecycle()
    val unarchiveDone by viewModel.unarchiveDone.collectAsStateWithLifecycle()
    val isArchived = (uiState as? ReaderUiState.Success)?.bookmark?.isArchived ?: false
    val isScrollingDown by viewModel.isScrollingDown.collectAsStateWithLifecycle()
    val currentSelection by viewModel.currentSelection.collectAsStateWithLifecycle()
    val hasActiveSelection by viewModel.hasActiveSelection.collectAsStateWithLifecycle()
    val isFavorite by viewModel.isFavorite.collectAsStateWithLifecycle()
    val isRead by viewModel.isRead.collectAsStateWithLifecycle()
    val deleteDone by viewModel.deleteDone.collectAsStateWithLifecycle()
    val shareLink by viewModel.shareLink.collectAsStateWithLifecycle()
    val actionError by viewModel.actionError.collectAsStateWithLifecycle()
    val scrollToAnnotationId by viewModel.scrollToAnnotationId.collectAsStateWithLifecycle()

    var showCustomization by rememberSaveable { mutableStateOf(false) }
    var showHighlights by rememberSaveable { mutableStateOf(false) }
    var showReaderMenu by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(bookmarkId) { viewModel.loadArticle(bookmarkId) }

    val view = LocalView.current
    val insetsController = remember {
        val window = (view.context as Activity).window
        WindowInsetsControllerCompat(window, view)
    }
    // Set behavior so user can peek at status bar by swiping
    DisposableEffect(Unit) {
        insetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        onDispose { insetsController.show(WindowInsetsCompat.Type.statusBars()) }
    }
    // Tie status bar visibility to scroll direction — no abrupt hide on entry
    LaunchedEffect(isScrollingDown) {
        if (isScrollingDown) {
            delay(150) // Only hide after sustained scroll-down; brief toggles cancel
            insetsController.hide(WindowInsetsCompat.Type.statusBars())
        } else {
            insetsController.show(WindowInsetsCompat.Type.statusBars())
        }
    }
    val readerScope = rememberCoroutineScope()
    val handleBack = {
        readerScope.launch {
            viewModel.markAsReadOnClose()
            val wasHidden = isScrollingDown
            // Reset scroll state so no pending LaunchedEffect can re-hide the bar
            viewModel.onScrollDirectionChanged(false)
            insetsController.show(WindowInsetsCompat.Type.statusBars())
            // If bar was hidden, give it a moment to appear before animation starts
            if (wasHidden) delay(200)
            onBack()
        }
        Unit
    }

    LaunchedEffect(highlightError) {
        val msg = highlightError
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.highlightErrorHandled()
        }
    }

    LaunchedEffect(archiveDone) {
        if (archiveDone) {
            viewModel.archiveDoneHandled()
            handleBack()
        }
    }

    LaunchedEffect(unarchiveDone) {
        if (unarchiveDone) {
            snackbarHostState.showSnackbar("Moved to Library")
            viewModel.unarchiveDoneHandled()
        }
    }

    LaunchedEffect(shareLink) {
        val link = shareLink
        if (link != null) {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                putExtra(Intent.EXTRA_TEXT, link)
                type = "text/plain"
            }
            context.startActivity(Intent.createChooser(sendIntent, null))
            viewModel.shareLinkHandled()
        }
    }

    LaunchedEffect(deleteDone) {
        if (deleteDone) {
            viewModel.deleteDoneHandled()
            handleBack()
        }
    }

    LaunchedEffect(actionError) {
        val msg = actionError
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.actionErrorHandled()
        }
    }

    // Capture status bar height once (status bar is visible on entry now).
    // Read the inset in composable scope, then freeze in remember.
    val density = LocalDensity.current
    val statusBarTopPx = WindowInsets.systemBars.getTop(density)
    val statusBarHeightDp = remember {
        with(density) { statusBarTopPx.toDp() }
    }
    val topContentPadding = remember {
        ((statusBarHeightDp + 52.dp + 4.dp + 16.dp).value).toInt()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0)
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            when (val state = uiState) {
                is ReaderUiState.Loading -> LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                is ReaderUiState.Error -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) { Text(state.message, modifier = Modifier.padding(24.dp)) }

                is ReaderUiState.Success -> {
                    val bookmark = state.bookmark
                    val domain = Uri.parse(bookmark.url).host ?: ""
                    val articleTitle = bookmark.title ?: ""

                    val siteUrl = Uri.parse(bookmark.url).let { uri -> "${uri.scheme}://${uri.host}" }
                    val metaHtml = buildMetaHtml(
                        title = bookmark.title,
                        author = bookmark.authors?.firstOrNull(),
                        siteName = bookmark.siteName ?: domain,
                        siteUrl = siteUrl,
                        published = bookmark.published?.let { formatDate(it) },
                        readingTime = bookmark.readingTime
                    )
                    val fullContent = metaHtml + state.content + "</div>"

                    ReadableContentView(
                        htmlContent = fullContent,
                        fontSize = prefs.fontSize,
                        lineHeight = prefs.lineHeight,
                        fontFamily = prefs.fontFamily,
                        theme = resolvedReaderTheme,
                        annotations = annotations,
                        onProgressChanged = { viewModel.updateProgress(it) },
                        onScrollDirectionChanged = { viewModel.onScrollDirectionChanged(it) },
                        onSelectionChanged = { text, ss, so, es, eo -> viewModel.onSelectionChanged(text, ss, so, es, eo) },
                        onSelectionCleared = { viewModel.onSelectionCleared() },
                        onHighlightRequested = { viewModel.createHighlight() },
                        scrollToFirstHighlight = scrollToHighlight,
                        scrollToAnnotationId = scrollToAnnotationId,
                        onScrollToAnnotationHandled = { viewModel.scrollToAnnotationHandled() },
                        topContentPadding = topContentPadding,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Unified top bar: slides up by totalTopBarHeight so only the progress bar remains visible
            val titleBarHeight = 52.dp
            val totalTopBarHeight = statusBarHeightDp + titleBarHeight

            val topBarOffsetDp by animateDpAsState(
                targetValue = if (isScrollingDown) -totalTopBarHeight else 0.dp,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "topBarOffset"
            )
            val titleAlpha by animateFloatAsState(
                targetValue = if (isScrollingDown) 0f else 1f,
                animationSpec = tween(durationMillis = 150),
                label = "titleAlpha"
            )

            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .offset(y = topBarOffsetDp)
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Title bar area: status bar spacer + back/title/menu row
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(totalTopBarHeight)
                            .graphicsLayer { alpha = titleAlpha },
                        contentAlignment = Alignment.BottomStart
                    ) {
                        // Status bar space is at the top; content sits in the bottom 52dp
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .height(titleBarHeight),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            IconButton(
                                onClick = handleBack,
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .padding(start = 4.dp)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            // Article title
                            val articleTitleForBar = (uiState as? ReaderUiState.Success)?.bookmark?.title ?: ""
                            Text(
                                text = articleTitleForBar,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .padding(start = 56.dp, end = 56.dp)
                                    .fillMaxWidth()
                            )

                            // Right: 3-dot menu
                            Box(modifier = Modifier.align(Alignment.CenterEnd).padding(end = 4.dp)) {
                                IconButton(onClick = { showReaderMenu = true }) {
                                    Icon(
                                        Icons.Filled.MoreVert,
                                        contentDescription = "Options",
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                DropdownMenu(
                                    expanded = showReaderMenu,
                                    onDismissRequest = { showReaderMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text(if (isArchived) "Move to Library" else "Move to Archive") },
                                        onClick = {
                                            showReaderMenu = false
                                            if (isArchived) viewModel.unarchiveBookmark() else viewModel.archiveBookmark()
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Highlights") },
                                        onClick = { showReaderMenu = false; showHighlights = true }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Delete", color = MaterialTheme.colorScheme.error) },
                                        onClick = { showReaderMenu = false; showDeleteConfirm = true }
                                    )
                                }
                            }
                        }
                    }

                    // Progress bar — sits directly below the title area
                    // When column slides up by totalTopBarHeight, this bar lands at y=0 (pinned to top)
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp),
                        strokeCap = StrokeCap.Round,
                        color = Color(0xFF1152D4),
                        trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    )
                }
            }

            // Bottom overlays
            if (uiState is ReaderUiState.Success) {
                val fabBottomPadding by animateDpAsState(
                    targetValue = if (isScrollingDown) 36.dp else 110.dp,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium),
                    label = "fabBottom"
                )

                // New bottom action bar
                AnimatedVisibility(
                    visible = !isScrollingDown,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f), RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                            .padding(horizontal = 8.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ReaderActionBtn(Icons.Filled.IosShare, "Share") { viewModel.fetchShareLink() }
                        ReaderActionBtn(
                            icon = if (isRead) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                            label = if (isRead) "Unmark read" else "Mark as read",
                            tint = if (isRead) Color(0xFF1A72FF) else Color(0xFF94A3B8)
                        ) { viewModel.toggleRead() }
                        ReaderActionBtn(
                            icon = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            label = if (isFavorite) "Unfavorite" else "Favorite",
                            tint = if (isFavorite) Color(0xFFE53935) else Color(0xFF94A3B8)
                        ) { viewModel.toggleFavorite() }
                        ReaderActionBtn(Icons.Filled.TextFields, "Text settings") { showCustomization = true }
                        ReaderActionBtn(Icons.Filled.Download, "Export") { /* TODO epub */ }
                    }
                }

                // Highlight FAB
                AnimatedVisibility(
                    visible = hasActiveSelection,
                    enter = scaleIn() + fadeIn(),
                    exit = scaleOut() + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 20.dp, bottom = fabBottomPadding)
                ) {
                    FloatingActionButton(
                        onClick = { viewModel.createHighlight() },
                        shape = MaterialTheme.shapes.extraLarge,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ) {
                        Icon(
                            Icons.Filled.BorderColor,
                            contentDescription = "Create highlight",
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Article") },
            text = { Text("This will permanently delete the article. This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = { showDeleteConfirm = false; viewModel.deleteBookmark() }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }

    if (showCustomization) {
        CustomizationSheet(onDismiss = { showCustomization = false })
    }

    if (showHighlights) {
        ArticleHighlightsSheet(
            annotations = annotations,
            onDismiss = { showHighlights = false },
            onHighlightClick = { ann ->
                showHighlights = false
                viewModel.scrollToAnnotation(ann.id)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ArticleHighlightsSheet(
    annotations: List<com.example.project_readeck.data.Annotation>,
    onDismiss: () -> Unit,
    onHighlightClick: (com.example.project_readeck.data.Annotation) -> Unit = {}
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(bottom = 24.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Highlights in this article",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "${annotations.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(8.dp))
            if (annotations.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No highlights yet — select text and tap Highlight",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            } else {
                LazyColumn {
                    items(annotations) { ann ->
                        ArticleHighlightRow(ann, onScrollTo = { onHighlightClick(ann) })
                    }
                }
            }
        }
    }
}

@Composable
private fun ArticleHighlightRow(
    ann: com.example.project_readeck.data.Annotation,
    onScrollTo: () -> Unit = {}
) {
    val accentColor = Color(0xFF1152D4)
    val clipboardManager = LocalClipboardManager.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onScrollTo() }
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawLine(
                        color = accentColor,
                        start = Offset(0f, 0f),
                        end = Offset(0f, size.height),
                        strokeWidth = 3.dp.toPx()
                    )
                }
                .padding(start = 12.dp, top = 2.dp, bottom = 2.dp)
        ) {
            Text(
                text = "\u201C${ann.text}\u201D",
                style = MaterialTheme.typography.bodyMedium,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            IconButton(
                onClick = {
                    clipboardManager.setText(AnnotatedString(ann.text))
                },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    Icons.Filled.ContentCopy,
                    contentDescription = "Copy highlight",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        HorizontalDivider(modifier = Modifier.padding(top = 4.dp), thickness = 0.5.dp)
    }
}

@Composable
private fun ReaderActionBtn(
    icon: ImageVector,
    label: String,
    tint: Color = Color(0xFF94A3B8),
    onClick: () -> Unit
) {
    IconButton(onClick = onClick, modifier = Modifier.size(56.dp)) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(28.dp))
    }
}

private fun buildMetaHtml(
    title: String?,
    author: String?,
    siteName: String,
    siteUrl: String,
    published: String?,
    readingTime: Int?
): String {
    val siteLink = "<a href='$siteUrl' style='color:#1152d4;font-weight:500;text-decoration:none;'>$siteName</a>"
    val authorLine = if (author != null) {
        "<span style='font-weight:600'>$author</span> in $siteLink"
    } else {
        siteLink
    }
    val datePart = if (published != null) " • $published" else ""
    val readPart = if (readingTime != null) " • $readingTime min read" else ""
    val displayTitle = title ?: "Untitled"

    return """
<div style="padding:0 24px 0 24px;">
  <h1 style="font-size:2em;font-weight:700;line-height:1.2;margin:0 0 20px 0;">$displayTitle</h1>
  <div style="display:flex;align-items:flex-start;gap:8px;margin-bottom:20px;">
    <div style="flex:1;min-width:0;">
      <div style="font-size:0.82em;line-height:1.4;">$authorLine</div>
      <div style="font-size:0.78em;opacity:0.6;margin-top:4px;line-height:1.4;">$datePart$readPart</div>
    </div>
  </div>
  <hr style="border:none;border-top:1px solid rgba(128,128,128,0.15);margin:0 0 24px 0;">
</div>
<div id="article-body" style="padding:0 24px;">
""".trimIndent()
}

private fun formatDate(dateString: String): String {
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
        parser.timeZone = TimeZone.getTimeZone("UTC")
        val date = parser.parse(dateString)
        if (date != null) {
            val formatter = SimpleDateFormat("MMMM d, yyyy", Locale.US)
            formatter.format(date)
        } else {
            dateString
        }
    } catch (e: Exception) {
        dateString
    }
}
