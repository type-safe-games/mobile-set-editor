// Mobile Set Editor - the Settings screen: the theme, and diagnostics (#100)
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.type_safe_games.mobileseteditor

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val settings = LocalSettings.current ?: return
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(16.dp).testTag("settings"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedButton(onClick = onBack) { Text("‹ Back") }
        Text("Settings", style = MaterialTheme.typography.headlineSmall)

        Text("Theme", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
        Column(Modifier.selectableGroup()) {
            for (mode in ThemeMode.entries) {
                Row(
                    Modifier.fillMaxWidth()
                        .selectable(selected = settings.theme == mode, onClick = { settings.theme = mode }, role = Role.RadioButton)
                        .padding(vertical = 4.dp)
                        .testTag("theme-${mode.name.lowercase()}"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = settings.theme == mode, onClick = null)
                    Text(mode.label, modifier = Modifier.padding(start = 12.dp))
                }
            }
        }

        HorizontalDivider(Modifier.padding(vertical = 8.dp))
        Text("Diagnostics", style = MaterialTheme.typography.titleMedium)
        Row(
            Modifier.fillMaxWidth()
                .toggleable(value = settings.showRenderTimes, onValueChange = { settings.showRenderTimes = it }, role = Role.Switch)
                .padding(vertical = 4.dp)
                .testTag("show-render-times"),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("Show render times")
                Text(
                    "While editing a Card, how long a change takes to show on it",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = settings.showRenderTimes, onCheckedChange = null)
        }
    }
}
