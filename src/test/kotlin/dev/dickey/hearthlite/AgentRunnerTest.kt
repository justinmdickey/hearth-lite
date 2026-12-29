package dev.dickey.hearthlite

import dev.dickey.hearthlite.runner.CliAgentRunner
import dev.dickey.hearthlite.runner.AgentEvent
import dev.dickey.hearthlite.runner.Handle
import dev.dickey.hearthlite.runner.resolveExecutable
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.nio.file.attribute.PosixFilePermissions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class AgentRunnerTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private fun executable(path: Path) {
        Files.createDirectories(path.parent)
        Files.writeString(path, "#!/bin/sh\n")
        Files.setPosixFilePermissions(path, PosixFilePermissions.fromString("rwxr-xr-x"))
    }

    @Test
    fun `finds an agent by name on the search path`() {
        val bin = tmp.root.toPath().resolve("bin")
        executable(bin.resolve("pi"))
        assertEquals(bin.resolve("pi"), resolveExecutable("pi", listOf(bin)))
    }

    @Test
    fun `a missing agent resolves to nothing`() {
        assertNull(resolveExecutable("pi", listOf(tmp.root.toPath())))
    }

    @Test
    fun `a full path is used as-is when executable`() {
        val direct = tmp.root.toPath().resolve("my-pi")
        executable(direct)
        assertEquals(direct, resolveExecutable(direct.toString(), emptyList()))
        assertNull(resolveExecutable(Paths.get("/no/such/pi").toString(), emptyList()))
    }

    @Test
    fun `a missing agent reports in the transcript, not a crash`() {
        val folder = tmp.root.toPath()
        val events = mutableListOf<AgentEvent>()
        val handle = CliAgentRunner("definitely-not-an-agent-xyz").start("hi", folder) { events += it }
        assertEquals(1, events.size)
        val done = events.single() as AgentEvent.Done
        assertEquals(false, done.ok)
        assertEquals(true, done.note.contains("Agent not found: definitely-not-an-agent-xyz"))
        handle.stop() // stopping a run that never started is fine
    }
}