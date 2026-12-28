package dev.dickey.hearthlite

import dev.dickey.hearthlite.runner.AgentEvent
import dev.dickey.hearthlite.runner.StreamParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StreamParserTest {

    @Test
    fun `assistant text becomes a delta`() {
        val line = """{"type":"assistant","message":{"content":[{"type":"text","text":"hello"}]}}"""
        assertEquals(listOf(AgentEvent.Delta("hello")), StreamParser.parse(line))
    }

    @Test
    fun `one line can hold text and a tool call`() {
        val line = """{"type":"assistant","message":{"content":[
            {"type":"text","text":"working"},
            {"type":"tool_use","name":"Bash","input":{"command":"ls","description":"list"}}]}}"""
        assertEquals(
            listOf(AgentEvent.Delta("working"), AgentEvent.Tool("Bash", "ls")),
            StreamParser.parse(line),
        )
    }

    @Test
    fun `tool detail falls back to description then file path`() {
        val line = """{"type":"assistant","message":{"content":[
            {"type":"tool_use","name":"Read","input":{"file_path":"README.md"}}]}}"""
        assertEquals(listOf(AgentEvent.Tool("Read", "README.md")), StreamParser.parse(line))
    }

    @Test
    fun `result line ends the run`() {
        assertEquals(
            listOf(AgentEvent.Done(ok = true, note = "all good")),
            StreamParser.parse("""{"type":"result","subtype":"success","is_error":false,"result":"all good"}"""),
        )
        val failed = StreamParser.parse("""{"type":"result","is_error":true,"result":"broke"}""")
        assertEquals(listOf(AgentEvent.Done(ok = false, note = "broke")), failed)
    }

    @Test
    fun `junk and unknown lines yield nothing`() {
        assertTrue(StreamParser.parse("").isEmpty())
        assertTrue(StreamParser.parse("   ").isEmpty())
        assertTrue(StreamParser.parse("not json").isEmpty())
        assertTrue(StreamParser.parse("""{"type":"system","subtype":"init","session_id":"x"}""").isEmpty())
    }
}