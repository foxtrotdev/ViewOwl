package eu.mokrzycki.viewowl

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import eu.mokrzycki.viewowl.core.data.InspectorController
import eu.mokrzycki.viewowl.core.designsystem.theme.ViewOwlTheme
import eu.mokrzycki.viewowl.feature.home.HomeScreen
import eu.mokrzycki.viewowl.feature.home.HomeViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var controller: InspectorController
    private val viewModel: HomeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bars = SystemBarStyle.dark(Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        setContent {
            ViewOwlTheme {
                val state = viewModel.uiState.collectAsStateWithLifecycle().value
                HomeScreen(
                    state = state,
                    onRefresh = viewModel::refresh,
                    onOpenAccessibilitySettings = ::openAccessibilitySettings,
                    onToggleBubble = viewModel::setBubbleEnabled,
                    onStartPick = ::startPick,
                    onOpenLastInspection = ::openInspector,
                    onCheckUpdates = viewModel::checkForUpdates,
                    onDownloadUpdate = viewModel::downloadUpdate,
                    onInstallUpdate = viewModel::installUpdate,
                    onOpenGithub = ::openGithub,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refresh()
        controller.setBubbleVisible(false)
    }

    override fun onPause() {
        super.onPause()
        controller.setBubbleVisible(true)
    }

    private fun openAccessibilitySettings() {
        try {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        } catch (error: Exception) {
            Log.e("ViewOwl", "Cannot open accessibility settings", error)
            Toast.makeText(this, "Cannot open accessibility settings", Toast.LENGTH_SHORT).show()
        }
    }

    private fun startPick() {
        if (!controller.connected.value) {
            Toast.makeText(this, "Enable the ViewOwl accessibility service first", Toast.LENGTH_SHORT).show()
            return
        }
        controller.startPick(delayMs = 350)
        finish()
    }

    private fun openInspector() {
        startActivity(Intent(this, InspectorActivity::class.java))
    }

    private fun openGithub() {
        val url = viewModel.uiState.value.githubUrl.ifEmpty { "https://github.com/foxtrotdev/viewowl" }
        try {
            startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
        } catch (error: Exception) {
            Log.e("ViewOwl", "Cannot open GitHub", error)
            Toast.makeText(this, "Cannot open a browser", Toast.LENGTH_SHORT).show()
        }
    }
}
