package dev.dickey.hearthlite

import dev.dickey.hearthlite.data.Settings
import dev.dickey.hearthlite.data.SettingsStore
import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SettingsStoreTest {

    @get:Rule
    val tmp = TemporaryFolder()

    @Test
    fun `no file means defaults`() {
        val store = SettingsStore(tmp.root.toPath().resolve("settings.json"))
        assertEquals(Settings(), store.load())
        assertEquals("claude", store.load().agentPath)
        assertNull(store.load().apiKey)
    }

    @Test
    fun `round trips`() {
        val store = SettingsStore(tmp.root.toPath().resolve("settings.json"))
        val settings = Settings(agentPath = "pi", apiKey = "sk-test", theme = "light", accent = "teal")
        store.save(settings)
        assertEquals(settings, store.load())
    }

    @Test
    fun `a broken file falls back to defaults`() {
        val file = tmp.root.toPath().resolve("settings.json")
        Files.writeString(file, "{oops")
        assertEquals(Settings(), SettingsStore(file).load())
    }

    @Test
    fun `unknown fields do not break an older file`() {
        val file = tmp.root.toPath().resolve("settings.json")
        Files.writeString(file, """{"agentPath":"pi","fromTheFuture":true}""")
        assertEquals("pi", SettingsStore(file).load().agentPath)
    }
}