package eu.mokrzycki.viewowl.core.data

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SharedPrefsSettingsRepository @Inject constructor(
    @ApplicationContext context: Context,
) : SettingsRepository {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _bubbleEnabled = MutableStateFlow(prefs.getBoolean(KEY_BUBBLE, false))
    override val bubbleEnabled: StateFlow<Boolean> = _bubbleEnabled.asStateFlow()

    override fun setBubbleEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BUBBLE, enabled).apply()
        _bubbleEnabled.value = enabled
    }

    override fun bubblePosition(): BubblePosition =
        BubblePosition(prefs.getInt(KEY_X, 0), prefs.getInt(KEY_Y, 0))

    override fun setBubblePosition(x: Int, y: Int) {
        prefs.edit().putInt(KEY_X, x).putInt(KEY_Y, y).apply()
    }

    private companion object {
        const val PREFS_NAME = "viewowl_settings"
        const val KEY_BUBBLE = "bubble_enabled"
        const val KEY_X = "bubble_x"
        const val KEY_Y = "bubble_y"
    }
}
