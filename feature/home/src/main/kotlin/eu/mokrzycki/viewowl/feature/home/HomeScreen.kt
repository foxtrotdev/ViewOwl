package eu.mokrzycki.viewowl.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.mokrzycki.viewowl.core.designsystem.components.SectionCard
import eu.mokrzycki.viewowl.core.designsystem.components.StatusPill
import eu.mokrzycki.viewowl.core.designsystem.theme.MonoStyle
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
    onCheckUpdates: () -> Unit,
    onDownloadUpdate: () -> Unit,
    onInstallUpdate: () -> Unit,
    onOpenGithub: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HomeHeader(state = state, onRefresh = onRefresh)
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
                SectionCard(title = if (state.canInspect) "Ready" else "Setup") {
                    Text(
                        text = when {
                            !state.accessibilityEnabled -> "Enable ViewOwl in Android accessibility settings. " +
                                "On Android 13+ you may need to allow restricted settings first."
                            !state.controllerConnected -> "Waiting for the service to connect… " +
                                "If this continues, turn ViewOwl off and on in accessibility settings."
                            !state.bubbleEnabled -> "The floating lens is hidden. Turn it on below to inspect another app."
                            else -> "Open the app you want to inspect and tap the floating lens."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    if (!state.canInspect) {
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = onOpenAccessibilitySettings) {
                            Text("Open accessibility settings")
                        }
                    }
                }
            }

            item {
                SectionCard(title = "Floating lens") {
                    Row(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            .toggleable(value = state.bubbleEnabled, role = Role.Switch, onValueChange = onToggleBubble),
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
                        Switch(checked = state.bubbleEnabled, onCheckedChange = null)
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
                        text = "Shortcut: Inspect now closes ViewOwl and opens the inspector on the app below.",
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
                UpdatesSection(
                    state = state,
                    onCheckUpdates = onCheckUpdates,
                    onDownloadUpdate = onDownloadUpdate,
                    onInstallUpdate = onInstallUpdate,
                    onOpenGithub = onOpenGithub,
                )
            }

            item {
                AboutSection(version = state.currentVersion, onOpenGithub = onOpenGithub)
            }

            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
                    Text(
                        text = "No billing • No trial • No tracking",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Data stays on your device. The updater contacts GitHub only to look for releases.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/**
 * Header that grows with the system font size. The fixed-height TopAppBar
 * clipped its title and status pill at a 2.0x font scale.
 */
@Composable
private fun HomeHeader(
    state: HomeUiState,
    onRefresh: () -> Unit,
) {
    val compact = LocalDensity.current.fontScale >= 1.5f
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "ViewOwl",
            style = MaterialTheme.typography.titleLarge,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (!compact) {
            Spacer(Modifier.width(8.dp))
            StatusPill(
                text = if (state.accessibilityEnabled) "ACCESSIBILITY ON" else "ACCESSIBILITY OFF",
                active = state.accessibilityEnabled,
            )
        }
        TextButton(onClick = onRefresh) {
            Text("Refresh", maxLines = 1)
        }
    }
}

@Composable
private fun UpdatesSection(
    state: HomeUiState,
    onCheckUpdates: () -> Unit,
    onDownloadUpdate: () -> Unit,
    onInstallUpdate: () -> Unit,
    onOpenGithub: () -> Unit,
) {
    SectionCard(title = "Updates") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Installed ${state.currentVersion}",
                style = MaterialTheme.typography.bodyMedium,
            )
            TextButton(onClick = onOpenGithub) { Text("GitHub") }
        }
        Spacer(Modifier.height(6.dp))
        when (val update = state.update) {
            UpdateUiState.Idle -> {
                Text(
                    text = "Check whether a newer build is published on GitHub.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(10.dp))
                Button(onClick = onCheckUpdates) { Text("Check for updates") }
            }

            UpdateUiState.Checking -> Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                Text("Checking GitHub…", style = MaterialTheme.typography.bodySmall)
            }

            is UpdateUiState.UpToDate -> Text(
                text = "You are on the latest version.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            is UpdateUiState.Available -> {
                Text(
                    text = "Version ${update.version} is available (${formatSize(update.sizeBytes)}).",
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (update.notes.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = update.notes.take(280),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Button(onClick = onDownloadUpdate) { Text("Download update") }
            }

            is UpdateUiState.Downloading -> {
                Text(
                    text = "Downloading… ${(update.progress * 100).toInt()}%",
                    style = MaterialTheme.typography.bodySmall,
                )
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { update.progress },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            is UpdateUiState.Ready -> {
                Text(
                    text = "Version ${update.version} is downloaded and verified.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = onInstallUpdate) { Text("Install update") }
                    OutlinedButton(onClick = onCheckUpdates) { Text("Check again") }
                }
            }

            is UpdateUiState.Failed -> {
                Text(
                    text = update.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.tertiary,
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = onCheckUpdates) { Text("Retry") }
                    OutlinedButton(onClick = onOpenGithub) { Text("Open GitHub") }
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

private fun formatSize(bytes: Long): String =
    if (bytes <= 0) "size unknown" else String.format(Locale.US, "%.1f MB", bytes / 1024.0 / 1024.0)
