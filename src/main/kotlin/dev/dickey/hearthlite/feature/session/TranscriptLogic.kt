package dev.dickey.hearthlite.feature.session

import dev.dickey.hearthlite.model.ChatMessage
import dev.dickey.hearthlite.runner.AgentEvent

/** Building the transcript from events. Pure: same input, same list out. */
object TranscriptLogic {

    /** The user's line, plus an empty assistant message the stream fills in. */
    fun appendUser(messages: List<ChatMessage>, text: String, atMs: Long): List<ChatMessage> =
        messages + ChatMessage("user", text, atMs) + ChatMessage("assistant", "", atMs)

    fun applyEvent(messages: List<ChatMessage>, event: AgentEvent, atMs: Long): List<ChatMessage> = when (event) {
        is AgentEvent.Delta -> fillAssistant(messages, event.text)
        is AgentEvent.Tool -> messages + ChatMessage("event", "Used ${event.name}: ${event.detail}", atMs)
        is AgentEvent.Done ->
            if (event.ok) messages
            else trimTrailingEmpty(messages) + ChatMessage("event", event.note.ifEmpty { "Stopped" }, atMs)
    }

    /** Appends to the last assistant message; a gap only appears once real text is there. */
    private fun fillAssistant(messages: List<ChatMessage>, text: String): List<ChatMessage> {
        val index = messages.indexOfLast { it.role == "assistant" }
        if (index < 0) return messages
        val current = messages[index]
        val next = if (current.text.isEmpty()) text else current.text + text
        return messages.toMutableList().also { it[index] = current.copy(text = next) }
    }

    private fun trimTrailingEmpty(messages: List<ChatMessage>): List<ChatMessage> {
        var end = messages.size
        while (end > 0 && messages[end - 1].role == "assistant" && messages[end - 1].text.isEmpty()) end--
        return messages.subList(0, end)
    }
}