package com.pc.devlens.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pc.devlens.core.designsystem.components.SectionCard
import com.pc.devlens.core.designsystem.components.StatusPill
import com.pc.devlens.core.designsystem.theme.MonoStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: HomeUiState,
    onRefresh: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onToggleBubble: (Boolean) -> Unit,
    onStartPick: () -> Unit,
    onOpenLastInspection: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "DevLens",
                            style = MaterialTheme.typography.titleLarge,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.width(8.dp))
                        StatusPill(
                            text = if (state.accessibilityEnabled) "ACCESSIBILITY ON" else "ACCESSIBILITY OFF",
                            active = state.accessibilityEnabled,
                        )
                    }
                },
                actions = {
                    TextButton(onClick = onRefresh) { Text("Refresh") }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "X-ray any Android app.",
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Text(
                        text = "Inspect view hierarchy, ids, bounds, states and accessibility data of the app on your screen. No root, no license, no account.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item {
                SectionCard(title = if (state.accessibilityEnabled) "Ready" else "Setup") {
                    if (state.accessibilityEnabled) {
                        Text(
                            text = "Accessibility service is connected. A floating lens button is available over other apps.",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    } else {
                        Text(
                            text = "Enable DevLens in Android accessibility settings. On Android 13+ you may need to allow restricted settings first.",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = onOpenAccessibilitySettings) {
                            Text("Open accessibility settings")
                        }
                    }
                    if (state.accessibilityEnabled && !state.controllerConnected) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Waiting for the service to connect…",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                    }
                }
            }

            item {
                SectionCard(title = "Floating lens") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Show lens over other apps", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = "Tap the lens to inspect. Tap × beside it to hide the lens.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(checked = state.bubbleEnabled, onCheckedChange = onToggleBubble)
                    }
                }
            }

            item {
                SectionCard(title = "How it works") {
                    Step(1, "Enable the accessibility service.")
                    Step(2, "Open any app and tap the floating lens.")
                    Step(3, "Tap an element to inspect its properties.")
                    HorizontalDivider(Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        text = "Shortcut: Inspect now closes DevLens and opens the inspector on the app below.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = onStartPick, enabled = state.canInspect) {
                            Text("Inspect now")
                        }
                        OutlinedButton(onClick = onOpenAccessibilitySettings) {
                            Text("Settings")
                        }
                    }
                }
            }

            state.lastInspection?.let { last ->
                item {
                    SectionCard(title = "Last inspection") {
                        Text(
                            text = last.label ?: last.packageName ?: "Unknown app",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = last.packageName.orEmpty(),
                            style = MonoStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "${last.nodeCount} nodes • ${formatTime(last.capturedAt)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = onOpenLastInspection) {
                            Text("Open full report")
                        }
                    }
                }
            }

            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
                    Text(
                        text = "No billing • No trial • No network",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Data is processed locally and only when you invoke the picker.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun Step(number: Int, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = number.toString().padStart(2, '0'),
            style = MonoStyle,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(text = text, style = MaterialTheme.typography.bodyMedium)
    }
}

private fun formatTime(timestamp: Long): String =
    SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(timestamp))
