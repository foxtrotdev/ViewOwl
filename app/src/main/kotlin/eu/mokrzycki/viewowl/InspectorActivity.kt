package eu.mokrzycki.viewowl

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import eu.mokrzycki.viewowl.core.data.InspectorController
import eu.mokrzycki.viewowl.core.designsystem.theme.ViewOwlTheme
import eu.mokrzycki.viewowl.feature.inspector.InspectorScreen
import eu.mokrzycki.viewowl.feature.inspector.InspectorViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class InspectorActivity : ComponentActivity() {

    @Inject lateinit var controller: InspectorController
    private val viewModel: InspectorViewModel by viewModels()
    private var pendingJson: String? = null

    private val saveLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        val json = pendingJson
        if (uri == null || json == null) return@registerForActivityResult
        runCatching {
            contentResolver.openOutputStream(uri)?.use { out ->
                out.write(json.toByteArray(Charsets.UTF_8))
            }
        }.onSuccess {
            toast("Report saved")
        }.onFailure {
            toast("Could not save report")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bars = SystemBarStyle.dark(Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        setContent {
            ViewOwlTheme {
                val state = viewModel.uiState.collectAsStateWithLifecycle().value
                InspectorScreen(
                    state = state,
                    onClose = ::finish,
                    onPickAgain = ::pickAgain,
                    onSelectNode = viewModel::select,
                    onShowNode = viewModel::showNode,
                    onTabSelected = viewModel::setTab,
                    onCopyJson = {
                        viewModel.exportJson()?.let {
                            copyText("ViewOwl JSON", it)
                            toast("JSON copied")
                        }
                    },
                    onShareJson = {
                        viewModel.exportJson()?.let(::shareJson)
                    },
                    onSaveJson = {
                        viewModel.exportJson()?.let {
                            pendingJson = it
                            saveLauncher.launch("viewowl-${System.currentTimeMillis()}.json")
                        }
                    },
                    onOpenAppInfo = ::openAppInfo,
                    onUninstall = ::uninstall,
                    onCopyPackage = {
                        copyText("Package", it)
                        toast("Package copied")
                    },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        controller.setBubbleVisible(false)
    }

    override fun onPause() {
        super.onPause()
        controller.setBubbleVisible(true)
    }

    private fun pickAgain() {
        controller.startPick(delayMs = 400)
        finish()
    }

    private fun openAppInfo(packageName: String) {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            "package:$packageName".toUri(),
        )
        runCatching { startActivity(intent) }
            .onFailure { toast("Cannot open app info") }
    }

    private fun uninstall(packageName: String) {
        val intent = Intent(Intent.ACTION_DELETE, "package:$packageName".toUri())
        runCatching { startActivity(intent) }
            .onFailure { toast("Cannot open uninstall dialog") }
    }

    private fun shareJson(json: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "ViewOwl inspection")
            putExtra(Intent.EXTRA_TEXT, json)
        }
        runCatching {
            startActivity(Intent.createChooser(intent, "Share ViewOwl report"))
        }.onFailure { toast("No sharing app available") }
    }

    private fun copyText(label: String, text: String) {
        val clipboard = getSystemService(ClipboardManager::class.java)
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
