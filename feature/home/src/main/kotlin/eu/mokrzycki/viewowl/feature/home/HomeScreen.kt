package eu.mokrzycki.viewowl.feature.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.mokrzycki.viewowl.core.designsystem.R as DesignSystemR
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.platform.testTag
import eu.mokrzycki.viewowl.core.designsystem.components.SectionCard
import eu.mokrzycki.viewowl.core.designsystem.components.StatusPill
import eu.mokrzycki.viewowl.core.designsystem.theme.MonoStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val HomeContentMaxWidth = 720.dp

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
            Column {
                HomeHeader(state = state, onRefresh = onRefresh)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding)
                .wrapContentWidth().widthIn(max = HomeContentMaxWidth).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                SectionCard(title = if (state.canInspect) "Ready" else "Setup") {
                    Text(
                        text = when {
                            !state.accessibilityEnabled -> "To inspect elements in other apps, enable ViewOwl in " +
                                "Android accessibility settings. On Android 13+ you may need to allow restricted settings first."
                            !state.controllerConnected -> "Waiting for the service to connect… " +
                                "If this continues, turn ViewOwl off and on in accessibility settings."
                            state.bubbleEnabled -> "Tap the owl handle over any app, then choose an element to see its details."
                            else -> "Turn on the side handle below to inspect another app, or tap Inspect previous app."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(Modifier.height(12.dp))
                    if (state.canInspect) {
                        Button(onClick = onStartPick) {
                            Icon(painterResource(DesignSystemR.drawable.ic_search), contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Inspect previous app")
                        }
                        TextButton(onClick = onOpenAccessibilitySettings) { Text("Accessibility settings") }
                    } else {
                        Button(onClick = onOpenAccessibilitySettings) {
                            Text("Open accessibility settings")
                        }
                    }
                }
            }

            item {
                SectionCard(title = "Side handle") {
                    Row(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            .toggleable(value = state.bubbleEnabled, role = Role.Switch, onValueChange = onToggleBubble),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Show handle on screen edge", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = "On by default. Drag the owl up or down along the screen edge; tap it to inspect.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(checked = state.bubbleEnabled, onCheckedChange = null)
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
            .background(MaterialTheme.colorScheme.surface)
            .windowInsetsPadding(WindowInsets.statusBars)
            .wrapContentWidth().widthIn(max = HomeContentMaxWidth).fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "ViewOwl",
            style = MaterialTheme.typography.titleLarge,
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
        IconButton(onClick = onRefresh) {
            Icon(painterResource(DesignSystemR.drawable.ic_refresh), contentDescription = "Refresh")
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
    val updateAvailable = state.update is UpdateUiState.Available
    val titlePrefix: (@Composable () -> Unit)? = if (updateAvailable) {
        { PulsingUpdateDot() }
    } else {
        null
    }
    SectionCard(
        title = "Updates",
        accentColor = if (updateAvailable) MaterialTheme.colorScheme.primary else null,
        titlePrefix = titlePrefix,
    ) {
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
                Button(onClick = onCheckUpdates) { Text("Retry") }
            }
        }
    }
}

@Composable
private fun PulsingUpdateDot() {
    val transition = rememberInfiniteTransition(label = "updateIndicator")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "updateIndicatorPulse",
    )
    Box(
        modifier = Modifier.size(14.dp).testTag("updateIndicator"),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(14.dp).graphicsLayer {
                val scale = 0.55f + pulse * 0.75f
                scaleX = scale
                scaleY = scale
                alpha = 0.35f * (1f - pulse)
            }.clip(CircleShape).background(MaterialTheme.colorScheme.primary),
        )
        Box(Modifier.size(7.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
    }
}

private fun formatTime(timestamp: Long): String =
    SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(timestamp))

private fun formatSize(bytes: Long): String =
    if (bytes <= 0) "size unknown" else String.format(Locale.US, "%.1f MB", bytes / 1024.0 / 1024.0)
