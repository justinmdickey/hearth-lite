package dev.dickey.hearthlite

import dev.dickey.hearthlite.data.SessionStore
import dev.dickey.hearthlite.model.Session
import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SessionStoreTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private fun session(id: String, updatedMs: Long) = Session(
        id = id, title = id, folder = "/code", agent = "claude",
        createdAtMs = 0, updatedAtMs = updatedMs,
    )

    @Test
    fun `saves and loads`() {
        val store = SessionStore(tmp.root.toPath())
        store.save(session("a", 100))
        assertEquals(session("a", 100), store.load("a"))
    }

    @Test
    fun `lists newest first`() {
        val store = SessionStore(tmp.root.toPath())
        store.save(session("old", 100))
        store.save(session("new", 200))
        assertEquals(listOf("new", "old"), store.list().map { it.id })
    }

    @Test
    fun `a broken file is skipped, not fatal`() {
        val store = SessionStore(tmp.root.toPath())
        store.save(session("a", 100))
        Files.writeString(tmp.root.toPath().resolve("broken.json"), "{oops")
        assertEquals(listOf("a"), store.list().map { it.id })
    }

    @Test
    fun `missing folder means empty and delete removes`() {
        val store = SessionStore(tmp.root.toPath().resolve("nope"))
        assertEquals(emptyList<Session>(), store.list())
        assertNull(store.load("ghost"))
        val real = SessionStore(tmp.root.toPath())
        real.save(session("a", 1))
        real.delete("a")
        assertNull(real.load("a"))
        real.delete("gone") // deleting twice is fine
    }
}