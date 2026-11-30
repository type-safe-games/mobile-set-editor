// Mobile Set Editor - Settings: the theme choice is kept; render times show while typing (#100)
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.type_safe_games.mobileseteditor

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.type_safe_games.mobileseteditor.editor.CardEditorScreen
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsTest {
    companion object {
        @BeforeClass
        @JvmStatic
        fun start() = TestFixture.start()
    }

    @get:Rule
    val compose = createComposeRule()

    private val settings = AppSettings(TestFixture.app)

    @After
    fun reset() {
        settings.theme = ThemeMode.System
        settings.showRenderTimes = false
    }

    @Test
    fun theChosenThemeIsKept() {
        compose.setContent { CompositionLocalProvider(LocalSettings provides settings) { SettingsScreen(onBack = {}) } }
        compose.onNodeWithTag("theme-system").assertIsSelected()
        compose.onNodeWithTag("theme-dark").performClick()
        compose.onNodeWithTag("theme-dark").assertIsSelected()
        // read again, as after a restart
        assertEquals(ThemeMode.Dark, AppSettings(TestFixture.app).theme)
    }

    @Test
    fun renderTimesShowWhileTypingOnTheCard() {
        val model = SetViewModel(TestFixture.app.applicationContext as Application)
        var editing by mutableStateOf(false)
        compose.setContent {
            CompositionLocalProvider(LocalSettings provides settings) {
                if (editing) CardEditorScreen(model, onBack = {}) else SettingsScreen(onBack = { editing = true })
            }
        }
        compose.onNodeWithTag("show-render-times").performClick()
        assertEquals(true, AppSettings(TestFixture.app).showRenderTimes)
        editing = true
        model.open(Uri.fromFile(TestFixture.zip("times.mse-set", TestFixture.assetFiles("sets/fixture-cards.mse-set"))))
        compose.waitUntil(30_000) { model.state.value.card != null }
        val card = model.state.value.card!!
        val name = card.regions.first { it.field == "name" }
        compose.waitUntil(30_000) { compose.onAllNodesWithTag("card-${card.uid}").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("card-${card.uid}").performTouchInput {
            val scale = width.toFloat() / card.bitmap.width
            click(Offset(((name.x + name.width / 2) * scale).toFloat(), ((name.y + name.height / 2) * scale).toFloat()))
        }
        compose.waitUntil(30_000) { compose.onAllNodesWithTag("render-time").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("field-text").performTextInput("x")
        compose.waitUntil(30_000) {
            runCatching { compose.onNodeWithTag("render-time").assertTextContains(" ms", substring = true) }.isSuccess
        }
    }
}
