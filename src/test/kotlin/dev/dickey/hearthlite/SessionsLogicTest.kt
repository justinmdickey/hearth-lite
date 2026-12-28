package dev.dickey.hearthlite

import dev.dickey.hearthlite.feature.sessions.SessionsLogic
import dev.dickey.hearthlite.model.Session
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionsLogicTest {

    private fun session(id: String, folder: String, updatedMs: Long) = Session(
        id = id, title = id, folder = folder, agent = "claude",
        createdAtMs = 0, updatedAtMs = updatedMs,
    )

    @Test
    fun `groups by folder, newest session first, groups by their newest`() {
        val groups = SessionsLogic.group(
            listOf(
                session("a", "/code/blog", 300),
                session("b", "/code/hearth", 100),
                session("c", "/code/blog", 200),
            )
        )
        assertEquals(listOf("/code/blog", "/code/hearth"), groups.map { it.folder })
        assertEquals(listOf("a", "c"), groups[0].sessions.map { it.id })
    }

    @Test
    fun `empty list groups to empty`() {
        assertEquals(emptyList<Any>(), SessionsLogic.group(emptyList()))
    }

    @Test
    fun `canRun is false only while running`() {
        val s = session("a", "/code", 0)
        assertTrue(SessionsLogic.canRun(s, emptySet()))
        assertFalse(SessionsLogic.canRun(s, setOf("a")))
    }

    @Test
    fun `relativeWhen reads like a person`() {
        val now = 1_000_000_000L
        assertEquals("just now", SessionsLogic.relativeWhen(now - 5_000, now))
        assertEquals("5 min ago", SessionsLogic.relativeWhen(now - 5 * 60_000, now))
        assertEquals("3 h ago", SessionsLogic.relativeWhen(now - 3 * 3_600_000, now))
        assertEquals("2 d ago", SessionsLogic.relativeWhen(now - 2 * 86_400_000, now))
        // A week old becomes a date, never "12 w ago"
        val old = SessionsLogic.relativeWhen(now - 30 * 86_400_000, now)
        assertTrue(old.isNotEmpty() && !old.endsWith("ago"))
    }

    @Test
    fun `default title comes from the folder name`() {
        assertEquals("hearth", SessionsLogic.defaultTitle("/code/hearth"))
        assertEquals("hearth", SessionsLogic.defaultTitle("/code/hearth/"))
        assertEquals("hearth", SessionsLogic.defaultTitle("C:\\code\\hearth\\"))
        assertEquals("Session", SessionsLogic.defaultTitle("  "))
    }
}