package dev.dickey.hearthlite.feature.session

import dev.dickey.hearthlite.data.SessionStore
import dev.dickey.hearthlite.model.ChatMessage
import dev.dickey.hearthlite.model.Session
import dev.dickey.hearthlite.runner.AgentEvent
import dev.dickey.hearthlite.runner.AgentRunner
import java.nio.file.Path
import java.nio.file.Paths
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** One open session: the transcript, sending, the running agent, saving to disk. */
class SessionController(
    session: Session,
    private val store: SessionStore,
    private val runner: AgentRunner,
    private val scope: CoroutineScope,
) {

    private var current: Session = session
    private var handle: dev.dickey.hearthlite.runner.Handle? = null

    private val _state = MutableStateFlow(State(messages = session.messages, running = false))
    val state: StateFlow<State> = _state.asStateFlow()

    data class State(val messages: List<ChatMessage>, val running: Boolean)

    fun send(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty() || _state.value.running) return
        val now = System.currentTimeMillis()
        current = current.copy(updatedAtMs = now)
        _state.update { it.copy(messages = TranscriptLogic.appendUser(it.messages, trimmed, now), running = true) }
        store.save(current)
        handle = runner.start(trimmed, Paths.get(current.folder)) { event ->
            scope.launch { onEvent(event) }
        }
    }

    private suspend fun onEvent(event: AgentEvent) {
        val now = System.currentTimeMillis()
        _state.update { it.copy(messages = TranscriptLogic.applyEvent(it.messages, event, now)) }
        if (event is AgentEvent.Done) {
            _state.update { it.copy(running = false) }
            handle = null
            current = current.copy(updatedAtMs = System.currentTimeMillis(), messages = _state.value.messages)
            store.save(current)
        }
    }

    fun stop() {
        handle?.stop()
    }

    companion object {
        fun newSession(folder: String, agent: String, title: String? = null): Session {
            val now = System.currentTimeMillis()
            return Session(
                id = UUID.randomUUID().toString(),
                title = title?.takeIf { it.isNotBlank() } ?: dev.dickey.hearthlite.feature.sessions.SessionsLogic.defaultTitle(folder),
                folder = folder.trim(),
                agent = agent,
                createdAtMs = now,
                updatedAtMs = now,
            )
        }
    }
}