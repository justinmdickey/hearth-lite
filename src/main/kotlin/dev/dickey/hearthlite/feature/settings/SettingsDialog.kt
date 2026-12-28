package dev.dickey.hearthlite.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.dickey.hearthlite.data.Settings
import dev.dickey.hearthlite.ui.theme.AccentChoice
import dev.dickey.hearthlite.ui.theme.Hearth
import dev.dickey.hearthlite.ui.theme.ThemeChoice

@Composable
fun SettingsDialog(settings: Settings, onDismiss: () -> Unit, onSave: (Settings) -> Unit) {
    val c = Hearth.colors
    var agentPath by remember { mutableStateOf(settings.agentPath) }
    var apiKey by remember { mutableStateOf(settings.apiKey.orEmpty()) }
    var theme by remember { mutableStateOf(ThemeChoice.from(settings.theme)) }
    var accent by remember { mutableStateOf(AccentChoice.from(settings.accent)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Settings", style = Hearth.type.sectionTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = agentPath,
                    onValueChange = { agentPath = it },
                    label = { Text("Agent command") },
                    placeholder = { Text("claude") },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    label = { Text("API key (for API mode)") },
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("Theme", style = Hearth.type.settingsLabel, color = c.textMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeChoice.entries.forEach { choice ->
                        FilterChip(
                            selected = theme == choice,
                            onClick = { theme = choice },
                            label = { Text(choice.label) },
                            colors = chipColors(c),
                        )
                    }
                }
                Text("Accent", style = Hearth.type.settingsLabel, color = c.textMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AccentChoice.entries.forEach { choice ->
                        FilterChip(
                            selected = accent == choice,
                            onClick = { accent = choice },
                            label = { Text(choice.label) },
                            colors = chipColors(c),
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        Settings(
                            agentPath = agentPath.ifBlank { "claude" },
                            apiKey = apiKey.trim().ifEmpty { null },
                            model = settings.model,
                            theme = theme.name,
                            accent = accent.name,
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = c.accent, contentColor = c.onAccent),
            ) {
                Text("Save")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = c.textSecondary) } },
    )
}

@Composable
private fun chipColors(c: dev.dickey.hearthlite.ui.theme.HearthColors) = FilterChipDefaults.filterChipColors(
    selectedContainerColor = c.accentMuted,
    selectedLabelColor = c.text,
    labelColor = c.textSecondary,
)