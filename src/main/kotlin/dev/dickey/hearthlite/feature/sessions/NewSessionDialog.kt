package dev.dickey.hearthlite.feature.sessions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import dev.dickey.hearthlite.ui.theme.Hearth

@Composable
fun NewSessionDialog(defaultAgent: String, onDismiss: () -> Unit, onCreate: (folder: String, title: String) -> Unit) {
    val c = Hearth.colors
    var folder by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New session", style = Hearth.type.sectionTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Runs $defaultAgent in a folder on this machine.", style = Hearth.type.caption, color = c.textSecondary)
                OutlinedTextField(
                    value = folder,
                    onValueChange = { folder = it },
                    label = { Text("Working folder") },
                    placeholder = { Text("/home/example/code/project") },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Name (optional)") },
                    placeholder = { Text(SessionsLogic.defaultTitle(folder)) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(folder.trim(), title.trim()) },
                enabled = folder.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = c.accent, contentColor = c.onAccent),
            ) {
                Text("Create")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = c.textSecondary) } },
    )
}