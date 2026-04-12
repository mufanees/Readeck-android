package com.example.project_readeck.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.project_readeck.domain.CustomizationViewModel

private val Primary = Color(0xFF1152D4)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomizationSheet(
    onDismiss: () -> Unit,
    viewModel: CustomizationViewModel = hiltViewModel()
) {
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState()

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            Text("Reading View", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)

            // Font Family — segmented button
            Column {
                SectionLabel("Font Family")
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                ) {
                    FontSegment(
                        label = "Sans Serif",
                        selected = prefs.fontFamily == "sans",
                        fontFamily = FontFamily.SansSerif,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.setFontFamily("sans") }
                    )
                    Box(Modifier.width(1.dp).height(48.dp).background(MaterialTheme.colorScheme.outline))
                    FontSegment(
                        label = "Serif",
                        selected = prefs.fontFamily == "serif",
                        fontFamily = FontFamily.Serif,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.setFontFamily("serif") }
                    )
                }
            }

            // Font Size — slider
            Column {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    SectionLabel("Font Size", modifier = Modifier.weight(1f))
                    Text("${prefs.fontSize.toInt()}sp", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("A", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Slider(
                        value = prefs.fontSize,
                        onValueChange = { viewModel.setFontSize(it) },
                        valueRange = 12f..28f,
                        steps = 7,
                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                    )
                    Text("A", fontSize = 22.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Theme — 2×2 grid
            Column {
                SectionLabel("Theme")
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ThemeCard("Light",  prefs.theme == "light",  bgColor = Color(0xFFFFFFFF), textColor = Color(0xFF1E293B), Modifier.weight(1f)) { viewModel.setTheme("light") }
                    ThemeCard("Sepia",  prefs.theme == "sepia",  bgColor = Color(0xFFFBF0D9), textColor = Color(0xFF3D2B1F), Modifier.weight(1f)) { viewModel.setTheme("sepia") }
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ThemeCard("Dark",   prefs.theme == "dark",   bgColor = Color(0xFF0F172A), textColor = Color(0xFFE2E8F0), Modifier.weight(1f)) { viewModel.setTheme("dark") }
                    ThemeCard("System", prefs.theme == "system", bgColor = Color(0xFF1E293B), textColor = Color(0xFFFFFFFF), Modifier.weight(1f), isSystem = true) { viewModel.setTheme("system") }
                }
            }

            // Line Spacing — slider
            Column {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    SectionLabel("Line Spacing", modifier = Modifier.weight(1f))
                    Text("%.1f".format(prefs.lineHeight), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(4.dp))
                Slider(
                    value = prefs.lineHeight,
                    onValueChange = { viewModel.setLineHeight(it) },
                    valueRange = 1.2f..2.2f,
                    steps = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium, modifier = modifier)
}

@Composable
private fun FontSegment(
    label: String,
    selected: Boolean,
    fontFamily: FontFamily,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .background(if (selected) Primary else Color.Transparent)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = rememberRipple()
            ) { onClick() }
            .padding(vertical = 13.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = fontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun ThemeCard(
    label: String,
    selected: Boolean,
    bgColor: Color,
    textColor: Color,
    modifier: Modifier,
    isSystem: Boolean = false,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) Primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = rememberRipple()
            ) { onClick() }
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Mini page preview — split half/half for System, solid for others
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(8.dp))
        ) {
            if (isSystem) {
                Row(Modifier.fillMaxSize()) {
                    Box(Modifier.weight(1f).fillMaxSize().background(Color(0xFFFFFFFF)))
                    Box(Modifier.weight(1f).fillMaxSize().background(Color(0xFF0F172A)))
                }
                Row(
                    Modifier.matchParentSize().padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)).background(Color(0xFF1E293B).copy(alpha = 0.3f)))
                        Box(Modifier.fillMaxWidth(0.7f).height(4.dp).clip(RoundedCornerShape(2.dp)).background(Color(0xFF1E293B).copy(alpha = 0.2f)))
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)).background(Color(0xFFE2E8F0).copy(alpha = 0.3f)))
                        Box(Modifier.fillMaxWidth(0.7f).height(4.dp).clip(RoundedCornerShape(2.dp)).background(Color(0xFFE2E8F0).copy(alpha = 0.2f)))
                    }
                }
            } else {
                Box(
                    Modifier.matchParentSize().background(bgColor).padding(8.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)).background(textColor.copy(alpha = 0.3f)))
                        Box(Modifier.fillMaxWidth(0.7f).height(4.dp).clip(RoundedCornerShape(2.dp)).background(textColor.copy(alpha = 0.2f)))
                        Box(Modifier.fillMaxWidth(0.85f).height(4.dp).clip(RoundedCornerShape(2.dp)).background(textColor.copy(alpha = 0.15f)))
                    }
                }
            }
        }
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Primary else MaterialTheme.colorScheme.onSurface
        )
    }
}
