package dev.dickey.hearthlite

import dev.dickey.hearthlite.feature.session.TranscriptLogic
import dev.dickey.hearthlite.model.ChatMessage
import dev.dickey.hearthlite.runner.AgentEvent
import org.junit.Assert.assertEquals
import org.junit.Test

class TranscriptLogicTest {

    private fun msg(role: String, text: String, atMs: Long = 0) = ChatMessage(role, text, atMs)

    @Test
    fun `sending adds the user line and an empty assistant line`() {
        val out = TranscriptLogic.appendUser(emptyList(), "hi", 5)
        assertEquals(listOf(msg("user", "hi", 5), msg("assistant", "", 5)), out)
    }

    @Test
    fun `deltas stream into the assistant message`() {
        var messages = TranscriptLogic.appendUser(emptyList(), "hi", 1)
        messages = TranscriptLogic.applyEvent(messages, AgentEvent.Delta("Hel"), 2)
        messages = TranscriptLogic.applyEvent(messages, AgentEvent.Delta("lo"), 3)
        assertEquals(listOf(msg("user", "hi", 1), msg("assistant", "Hello", 1)), messages)
    }

    @Test
    fun `tool events become one quiet line each`() {
        var messages = TranscriptLogic.appendUser(emptyList(), "hi", 1)
        messages = TranscriptLogic.applyEvent(messages, AgentEvent.Tool("Bash", "ls"), 2)
        assertEquals("event", messages.last().role)
        assertEquals("Used Bash: ls", messages.last().text)
    }

    @Test
    fun `a failed run leaves the note and a good run is silent`() {
        var messages = TranscriptLogic.appendUser(emptyList(), "hi", 1)
        messages = TranscriptLogic.applyEvent(messages, AgentEvent.Delta("work"), 2)
        val failed = TranscriptLogic.applyEvent(messages, AgentEvent.Done(ok = false, note = "Exited with 1"), 3)
        assertEquals("Exited with 1", failed.last().text)
        val ok = TranscriptLogic.applyEvent(messages, AgentEvent.Done(ok = true, note = ""), 3)
        assertEquals(messages, ok)
    }

    @Test
    fun `events without an assistant line are dropped, not crashed on`() {
        assertEquals(emptyList<ChatMessage>(), TranscriptLogic.applyEvent(emptyList(), AgentEvent.Delta("x"), 1))
    }
}