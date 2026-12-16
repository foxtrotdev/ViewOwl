package eu.mokrzycki.viewowl

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import eu.mokrzycki.viewowl.core.designsystem.theme.ViewOwlTheme
import eu.mokrzycki.viewowl.feature.home.HomeScreen
import eu.mokrzycki.viewowl.feature.home.HomeUiState
import eu.mokrzycki.viewowl.feature.home.UpdateUiState
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Renders the home screen with fixed state, so update states can be checked
 * without network access or a running inspector service.
 */
@RunWith(AndroidJUnit4::class)
class HomeScreenTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun showsInstalledVersionAndGithubLink() {
        show(HomeUiState(currentVersion = "1.3.0"))

        scrollTo("Installed 1.3.0")
        compose.onNodeWithText("Installed 1.3.0").assertIsDisplayed()
        compose.onNodeWithText("GitHub").assertIsDisplayed()
    }

    @Test
    fun showsAvailableUpdateWithDownloadAction() {
        show(
            HomeUiState(
                currentVersion = "1.3.0",
                update = UpdateUiState.Available(
                    version = "1.4.0",
                    notes = "Faster captures",
                    sizeBytes = 5_000_000,
                ),
            ),
        )

        scrollTo("Download update")
        compose.onNodeWithTag("updateIndicator").assertExists()
        compose.onNodeWithText("Version 1.4.0 is available", substring = true).assertIsDisplayed()
        compose.onNodeWithText("Faster captures").assertIsDisplayed()
        compose.onNodeWithText("Download update").assertIsDisplayed()
    }

    @Test
    fun downloadStartsFromTheVisibleButton() {
        var downloads = 0
        show(
            HomeUiState(
                currentVersion = "1.3.0",
                update = UpdateUiState.Available("1.4.0", "", 0),
            ),
            onDownloadUpdate = { downloads++ },
        )

        scrollTo("Download update")
        compose.onNodeWithText("Download update").performClick()

        assertTrue(downloads == 1)
    }

    @Test
    fun showsDownloadProgressAndInstallAction() {
        show(
            HomeUiState(
                currentVersion = "1.3.0",
                update = UpdateUiState.Ready("1.4.0"),
            ),
        )

        scrollTo("Install update")
        compose.onNodeWithText("Version 1.4.0 is downloaded and verified.").assertIsDisplayed()
        compose.onNodeWithText("Install update").assertIsDisplayed()
    }

    @Test
    fun showsFailureWithRetry() {
        show(
            HomeUiState(
                currentVersion = "1.3.0",
                update = UpdateUiState.Failed("No internet connection"),
            ),
        )

        scrollTo("Retry")
        compose.onNodeWithText("No internet connection").assertIsDisplayed()
        compose.onNodeWithText("Retry").assertIsDisplayed()
    }

    @Test
    fun hidesStatusPillAtLargeFontScale() {
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(density = 1f, fontScale = 2f)) {
                ViewOwlTheme {
                    HomeScreen(
                        state = HomeUiState(currentVersion = "1.4.0"),
                        onRefresh = {},
                        onOpenAccessibilitySettings = {},
                        onToggleBubble = {},
                        onStartPick = {},
                        onOpenLastInspection = {},
                        onCheckUpdates = {},
                        onDownloadUpdate = {},
                        onInstallUpdate = {},
                        onOpenGithub = {},
                    )
                }
            }
        }

        // Regression: at 2.0x the fixed TopAppBar wrapped the pill over the title.
        compose.onNodeWithText("ACCESSIBILITY OFF").assertDoesNotExist()
        compose.onNodeWithText("ViewOwl").assertIsDisplayed()
        compose.onNodeWithContentDescription("Refresh").assertIsDisplayed()
    }

    @Test
    fun showsMitLicenceFromAboutSection() {
        show(HomeUiState(currentVersion = "1.3.0"))

        scrollTo("Licenses")
        compose.onNodeWithText("Licenses").performClick()

        compose.onNodeWithText("Permission is hereby granted", substring = true)
            .assertIsDisplayed()
    }

    @Test
    fun reportsAccessibilityState() {
        show(HomeUiState(accessibilityEnabled = false))

        compose.onNodeWithText("ACCESSIBILITY OFF").assertIsDisplayed()
    }

    @Test
    fun readyExplainsSideHandleWhenItIsOff() {
        show(HomeUiState(accessibilityEnabled = true, controllerConnected = true, bubbleEnabled = false))

        compose.onNodeWithText("Turn on the side handle below to inspect another app", substring = true)
            .assertIsDisplayed()
        scrollTo("SIDE HANDLE")
        compose.onNodeWithText("SIDE HANDLE").assertIsDisplayed()
    }

    @Test
    fun tappingTheHandleSettingTurnsItOffByDefaultOn() {
        var enabled = true
        show(HomeUiState(bubbleEnabled = true), onToggleBubble = { enabled = it })

        compose.onNode(hasText("Show handle on screen edge") and isToggleable()).performClick()
        assertTrue(!enabled)
    }

    @Test
    fun waitsForServiceBeforeReportingReady() {
        show(HomeUiState(accessibilityEnabled = true, controllerConnected = false))

        compose.onNodeWithText("Waiting for the service to connect", substring = true).assertIsDisplayed()
        compose.onNodeWithText("READY").assertDoesNotExist()
        compose.onNodeWithText("Open accessibility settings").assertIsDisplayed()
    }

    /** LazyColumn composes only visible items, so the card must be scrolled into view first. */
    private fun scrollTo(text: String) {
        compose.onNode(hasScrollAction()).performScrollToNode(hasText(text, substring = true))
    }

    private fun show(
        state: HomeUiState,
        onDownloadUpdate: () -> Unit = {},
        onToggleBubble: (Boolean) -> Unit = {},
    ) {
        compose.setContent {
            ViewOwlTheme {
                HomeScreen(
                    state = state,
                    onRefresh = {},
                    onOpenAccessibilitySettings = {},
                    onToggleBubble = onToggleBubble,
                    onStartPick = {},
                    onOpenLastInspection = {},
                    onCheckUpdates = {},
                    onDownloadUpdate = onDownloadUpdate,
                    onInstallUpdate = {},
                    onOpenGithub = {},
                )
            }
        }
    }
}
