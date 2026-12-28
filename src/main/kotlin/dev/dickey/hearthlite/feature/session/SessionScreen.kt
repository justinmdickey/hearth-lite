package dev.dickey.hearthlite.feature.session

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.dickey.hearthlite.feature.shell.Services
import dev.dickey.hearthlite.model.ChatMessage
import dev.dickey.hearthlite.model.Session
import dev.dickey.hearthlite.runner.CliAgentRunner
import dev.dickey.hearthlite.ui.theme.Hearth
import kotlinx.coroutines.CoroutineScope

@Composable
fun SessionScreen(session: Session, services: Services, scope: CoroutineScope, onClose: () -> Unit) {
    val settings = remember { services.settingsStore.load() }
    val controller = remember(session.id) {
        SessionController(session, services.sessionStore, CliAgentRunner(settings.agentPath), scope)
    }
    val state by controller.state.collectAsState()
    var draft by remember(session.id) { mutableStateOf("") }

    val c = Hearth.colors
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(session.title, style = Hearth.type.sectionTitle, color = c.text, modifier = Modifier.weight(1f))
            Text(session.agent, style = Hearth.type.caption, color = c.textMuted)
            if (state.running) {
                Text("  running", style = Hearth.type.caption, color = c.accent)
                TextButton(onClick = controller::stop) { Text("Stop", color = c.accent) }
            }
            TextButton(onClick = onClose) { Text("Close", color = c.textSecondary) }
        }
        Text(session.folder, style = Hearth.type.caption, color = c.textMuted)
        Spacer(Modifier.height(12.dp))
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
        ) {
            state.messages.forEach { MessageLine(it) }
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Ask ${session.agent}…", color = c.textMuted) },
            )
            Spacer(Modifier.widthIn(8.dp))
            Button(
                onClick = {
                    controller.send(draft)
                    draft = ""
                },
                enabled = draft.isNotBlank() && !state.running,
                colors = ButtonDefaults.buttonColors(containerColor = c.accent, contentColor = c.onAccent),
            ) {
                Text("Send")
            }
        }
    }
}

@Composable
private fun MessageLine(message: ChatMessage) {
    val c = Hearth.colors
    when (message.role) {
        "user" -> Text(
            message.text,
            style = Hearth.type.body,
            color = c.text,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
        )
        "event" -> Text(
            message.text,
            style = Hearth.type.caption,
            color = c.textMuted,
            modifier = Modifier.padding(vertical = 2.dp),
        )
        else -> Text(
            message.text,
            style = Hearth.type.body,
            color = c.textSecondary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
        )
    }
}