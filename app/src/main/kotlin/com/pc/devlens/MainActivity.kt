package com.pc.devlens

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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pc.devlens.core.data.InspectorController
import com.pc.devlens.core.designsystem.theme.DevLensTheme
import com.pc.devlens.feature.home.HomeScreen
import com.pc.devlens.feature.home.HomeViewModel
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
            DevLensTheme {
                val state = viewModel.uiState.collectAsStateWithLifecycle().value
                HomeScreen(
                    state = state,
                    onRefresh = viewModel::refresh,
                    onOpenAccessibilitySettings = ::openAccessibilitySettings,
                    onToggleBubble = viewModel::setBubbleEnabled,
                    onStartPick = ::startPick,
                    onOpenLastInspection = ::openInspector,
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
            Log.e("DevLens", "Cannot open accessibility settings", error)
            Toast.makeText(this, "Cannot open accessibility settings", Toast.LENGTH_SHORT).show()
        }
    }

    private fun startPick() {
        if (!controller.connected.value) {
            Toast.makeText(this, "Enable the DevLens accessibility service first", Toast.LENGTH_SHORT).show()
            return
        }
        controller.startPick(delayMs = 350)
        finish()
    }

    private fun openInspector() {
        startActivity(Intent(this, InspectorActivity::class.java))
    }
}
