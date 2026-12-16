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
import androidx.core.content.FileProvider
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
                    onShareScreenshot = ::shareScreenshot,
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
                    onOpenPlayStore = ::openPlayStore,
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

    private fun openPlayStore(packageName: String) {
        val market = Intent(Intent.ACTION_VIEW, "market://details?id=$packageName".toUri())
        val opened = runCatching { startActivity(market) }.isSuccess
        if (!opened) {
            val web = Intent(
                Intent.ACTION_VIEW,
                "https://play.google.com/store/apps/details?id=$packageName".toUri(),
            )
            runCatching { startActivity(web) }.onFailure { toast("Cannot open Play Store") }
        }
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

    private fun shareScreenshot(path: String) {
        val source = java.io.File(path)
        if (!source.exists()) {
            toast("No screenshot available")
            return
        }
        val file = java.io.File(cacheDir, "viewowl-screenshot.png")
        val intent = runCatching {
            source.copyTo(file, overwrite = true)
            val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
            Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_SUBJECT, "ViewOwl screenshot")
                putExtra(Intent.EXTRA_TEXT, "ViewOwl screenshot (PNG attached).")
                putExtra(Intent.EXTRA_STREAM, uri)
                clipData = ClipData.newUri(contentResolver, "ViewOwl screenshot", uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }.onFailure {
            toast("Could not prepare screenshot PNG")
        }.getOrNull() ?: return
        runCatching {
            startActivity(Intent.createChooser(intent, "Share ViewOwl screenshot"))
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
