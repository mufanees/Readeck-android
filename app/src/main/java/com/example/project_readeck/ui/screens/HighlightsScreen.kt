package com.example.project_readeck.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material3.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.project_readeck.data.Annotation
import com.example.project_readeck.domain.HighlightsUiState
import com.example.project_readeck.domain.HighlightsViewModel
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HighlightsScreen(
    navController: NavHostController,
    viewModel: HighlightsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.refresh() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Highlights", fontWeight = FontWeight.SemiBold) },
                colors = TopAppBarDefaults.topAppBarColors()
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (val state = uiState) {
                is HighlightsUiState.Loading -> LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                is HighlightsUiState.Success -> {
                    if (state.annotations.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("No highlights yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                                Spacer(Modifier.height(8.dp))
                                Text("Select text while reading to create one", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            items(state.annotations, key = { it.id }) { annotation ->
                                HighlightCard(annotation, onOpen = {
                                    annotation.bookmarkId?.let { navController.navigate("reader/$it?scrollToHighlight=true") }
                                })
                            }
                        }
                    }
                }
                is HighlightsUiState.Error -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) { Text(state.message, modifier = Modifier.padding(24.dp)) }
            }
        }
    }
}

@Composable
private fun HighlightCard(annotation: Annotation, onOpen: () -> Unit) {
    val accentColor = MaterialTheme.colorScheme.primary

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        // Source row: article title + timestamp
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = annotation.bookmarkTitle ?: "Unknown source",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = annotation.created?.let { timeAgo(it) } ?: "",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(8.dp))

        // Blockquote highlight text with left accent bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawLine(
                        color = accentColor,
                        start = Offset(0f, 0f),
                        end = Offset(0f, size.height),
                        strokeWidth = 4.dp.toPx()
                    )
                }
                .padding(start = 14.dp, top = 2.dp, bottom = 2.dp)
        ) {
            Text(
                text = "\u201C${annotation.text}\u201D",
                style = MaterialTheme.typography.bodyLarge,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        if (annotation.bookmarkId != null) {
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.weight(1f))
                AssistChip(
                    onClick = onOpen,
                    label = { Text("Open article") },
                    trailingIcon = {
                        Icon(
                            Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    shape = RoundedCornerShape(50)
                )
            }
        }

        HorizontalDivider(modifier = Modifier.padding(top = 12.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
    }
}

private fun timeAgo(dateString: String): String {
    return try {
        val dt = OffsetDateTime.parse(dateString).atZoneSameInstant(ZoneId.systemDefault())
        val now = java.time.ZonedDateTime.now()
        val mins = ChronoUnit.MINUTES.between(dt, now)
        val hours = ChronoUnit.HOURS.between(dt, now)
        val days = ChronoUnit.DAYS.between(dt, now)
        when {
            mins < 1    -> "Just now"
            mins < 60   -> "${mins}m ago"
            hours < 24  -> "${hours}h ago"
            days == 1L  -> "Yesterday"
            days < 7    -> "${days}d ago"
            else        -> "${days / 7}w ago"
        }
    } catch (e: Exception) { "" }
}
