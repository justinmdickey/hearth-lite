package dev.dickey.hearthlite.feature.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import dev.dickey.hearthlite.data.SessionStore
import dev.dickey.hearthlite.data.Settings
import dev.dickey.hearthlite.data.SettingsStore
import dev.dickey.hearthlite.feature.session.SessionController
import dev.dickey.hearthlite.feature.session.SessionScreen
import dev.dickey.hearthlite.feature.sessions.FolderGroup
import dev.dickey.hearthlite.feature.sessions.SessionsLogic
import dev.dickey.hearthlite.feature.settings.SettingsDialog
import dev.dickey.hearthlite.feature.sessions.NewSessionDialog
import dev.dickey.hearthlite.model.Session
import dev.dickey.hearthlite.runner.CliAgentRunner
import dev.dickey.hearthlite.ui.theme.AccentChoice
import dev.dickey.hearthlite.ui.theme.Hearth
import dev.dickey.hearthlite.ui.theme.HearthTheme
import dev.dickey.hearthlite.ui.theme.ThemeChoice
import java.nio.file.Path
import java.nio.file.Paths
import kotlinx.coroutines.Dispatchers

class Services(
    val sessionStore: SessionStore,
    val settingsStore: SettingsStore,
    val home: Path,
) {
    companion object {
        fun default(): Services {
            val home = Paths.get(System.getProperty("user.home"), ".hearth-lite")
            return Services(SessionStore(home.resolve("sessions")), SettingsStore(home.resolve("settings.json")), home)
        }
    }
}

@Composable
fun AppRoot() {
    val services = remember { Services.default() }
    var settings by remember { mutableStateOf(services.settingsStore.load()) }
    var sessions by remember { mutableStateOf(services.sessionStore.list()) }
    var selectedId by remember { mutableStateOf<String?>(null) }
    var showNew by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    HearthTheme(ThemeChoice.from(settings.theme), AccentChoice.from(settings.accent)) {
        Row(Modifier.fillMaxSize()) {
            SessionsSidebar(
                groups = SessionsLogic.group(sessions),
                selectedId = selectedId,
                nowMs = System.currentTimeMillis(),
                onSelect = { selectedId = it },
                onNew = { showNew = true },
                onSettings = { showSettings = true },
            )
            Box(Modifier.weight(1f).fillMaxSize()) {
                val session = sessions.firstOrNull { it.id == selectedId }
                if (session == null) {
                    EmptyState()
                } else {
                    SessionScreen(
                        session = session,
                        services = services,
                        scope = scope,
                        onClose = { selectedId = null },
                    )
                }
            }
        }
    }

    if (showNew) {
        NewSessionDialog(
            defaultAgent = settings.agentPath,
            onDismiss = { showNew = false },
            onCreate = { folder, title ->
                val session = SessionController.newSession(folder = folder, agent = settings.agentPath, title = title)
                services.sessionStore.save(session)
                sessions = services.sessionStore.list()
                selectedId = session.id
                showNew = false
            },
        )
    }

    if (showSettings) {
        SettingsDialog(
            settings = settings,
            onDismiss = { showSettings = false },
            onSave = { updated ->
                settings = updated
                services.settingsStore.save(updated)
                showSettings = false
            },
        )
    }
}

@Composable
private fun SessionsSidebar(
    groups: List<FolderGroup>,
    selectedId: String?,
    nowMs: Long,
    onSelect: (String) -> Unit,
    onNew: () -> Unit,
    onSettings: () -> Unit,
) {
    val c = Hearth.colors
    Column(
        Modifier
            .width(260.dp)
            .fillMaxSize()
            .background(c.surface)
            .padding(HearthSpaceS4),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Hearth Lite", style = Hearth.type.title, color = c.text, modifier = Modifier.weight(1f))
            Button(
                onClick = onNew,
                colors = ButtonDefaults.buttonColors(containerColor = c.accent, contentColor = c.onAccent),
            ) {
                Text("New")
            }
        }
        Spacer(Modifier.height(HearthSpaceS4))
        Column(Modifier.weight(1f)) {
            if (groups.isEmpty()) {
                Text("No sessions yet.", style = Hearth.type.caption, color = c.textMuted)
            }
            groups.forEach { group ->
                Text(
                    group.folder,
                    style = Hearth.type.settingsLabel,
                    color = c.textMuted,
                    modifier = Modifier.padding(top = HearthSpaceS3, bottom = HearthSpaceS1),
                )
                group.sessions.forEach { session ->
                    SessionRow(session, selected = session.id == selectedId, nowMs = nowMs, onSelect = onSelect)
                }
            }
        }
        Text(
            "Settings",
            style = Hearth.type.label,
            color = c.textSecondary,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onSettings() }
                .padding(HearthSpaceS2),
        )
    }
}

private val HearthSpaceS1 = androidx.compose.ui.unit.Dp(4.dp)
private val HearthSpaceS2 = androidx.compose.ui.unit.Dp(8.dp)
private val HearthSpaceS3 = androidx.compose.ui.unit.Dp(12.dp)
private val HearthSpaceS4 = androidx.compose.ui.unit.Dp(16.dp)

@Composable
private fun SessionRow(session: Session, selected: Boolean, nowMs: Long, onSelect: (String) -> Unit) {
    val c = Hearth.colors
    Column(
        Modifier
            .fillMaxWidth()
            .background(if (selected) c.raised else c.surface)
            .clickable { onSelect(session.id) }
            .padding(vertical = HearthSpaceS2, horizontal = HearthSpaceS2),
    ) {
        Text(session.title, style = Hearth.type.rowTitle, color = c.text, maxLines = 1)
        Text(
            SessionsLogic.relativeWhen(session.updatedAtMs, nowMs),
            style = Hearth.type.caption,
            color = c.textMuted,
        )
    }
}

@Composable
private fun EmptyState() {
    val c = Hearth.colors
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Pick a session, or start a new one.", style = Hearth.type.body, color = c.textMuted)
    }
}