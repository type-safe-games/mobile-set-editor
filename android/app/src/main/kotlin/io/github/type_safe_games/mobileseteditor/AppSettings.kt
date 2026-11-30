// Mobile Set Editor - the app's settings, kept on the device (#100)
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.type_safe_games.mobileseteditor

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

/** Light or dark: as the device is set, or always one of them */
enum class ThemeMode(val label: String) { System("Device default"), Light("Light"), Dark("Dark") }

/** The settings as Compose state: reading one recomposes when it changes; setting one saves it */
class AppSettings(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("settings", Context.MODE_PRIVATE)

    private var themeState by mutableStateOf(
        ThemeMode.entries.firstOrNull { it.name == prefs.getString(THEME, null) } ?: ThemeMode.System,
    )
    var theme: ThemeMode
        get() = themeState
        set(mode) { themeState = mode; prefs.edit().putString(THEME, mode.name).apply() }

    private var renderTimesState by mutableStateOf(prefs.getBoolean(RENDER_TIMES, false))
    /** Show how long a keystroke takes to show on the Card (#99) */
    var showRenderTimes: Boolean
        get() = renderTimesState
        set(on) { renderTimesState = on; prefs.edit().putBoolean(RENDER_TIMES, on).apply() }

    private companion object {
        const val THEME = "theme"
        const val RENDER_TIMES = "show-render-times"
    }
}

/** The app's settings; null where none are provided (screens composed on their own, as in tests): the defaults */
val LocalSettings = staticCompositionLocalOf<AppSettings?> { null }
