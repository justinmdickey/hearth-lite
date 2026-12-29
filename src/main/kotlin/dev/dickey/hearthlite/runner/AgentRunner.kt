package dev.dickey.hearthlite.runner

import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths

/** Starts an agent on a working folder and reports what it says until it finishes. */
interface AgentRunner {
    fun start(prompt: String, folder: Path, onEvent: (AgentEvent) -> Unit): Handle
}

interface Handle {
    fun stop()
}

/** Finds an executable by name. A GUI launch often has a thin PATH, so look in the usual places too. */
fun resolveExecutable(command: String, searchDirs: List<Path>): Path? {
    if (command.contains('/') || command.contains('\\')) {
        val direct = Paths.get(command)
        return direct.takeIf { Files.isExecutable(it) }
    }
    return searchDirs.firstNotNullOfOrNull { dir ->
        dir.resolve(command).takeIf { Files.isExecutable(it) }
    }
}

private fun defaultSearchDirs(): List<Path> {
    val fromPath = System.getenv("PATH")?.split(":")?.filter { it.isNotBlank() }?.map { Paths.get(it) } ?: emptyList()
    val home = Paths.get(System.getProperty("user.home", ""))
    val usual = listOf(home.resolve(".local/bin"), Paths.get("/usr/local/bin"), Paths.get("/opt/homebrew/bin"))
    return (fromPath + usual).distinct()
}

/** Runs the agent CLI (claude code by default) as a child process, parsing its JSON stream. */
class CliAgentRunner(private val agentPath: String) : AgentRunner {

    override fun start(prompt: String, folder: Path, onEvent: (AgentEvent) -> Unit): Handle {
        if (!Files.isDirectory(folder)) {
            onEvent(AgentEvent.Done(ok = false, note = "Folder not found: $folder"))
            return object : Handle { override fun stop() {} }
        }
        val executable = resolveExecutable(agentPath, defaultSearchDirs())
        if (executable == null) {
            onEvent(
                AgentEvent.Done(
                    ok = false,
                    note = "Agent not found: $agentPath — install it, or set its full path in Settings.",
                )
            )
            return object : Handle { override fun stop() {} }
        }
        val process = try {
            ProcessBuilder(executable.toString(), "-p", prompt, "--output-format", "stream-json", "--verbose")
                .directory(folder.toFile())
                .redirectErrorStream(false)
                .start()
        } catch (e: IOException) {
            onEvent(AgentEvent.Done(ok = false, note = "Could not start $agentPath: ${e.message}"))
            return object : Handle { override fun stop() {} }
        }
        val thread = Thread {
            runCatching {
                process.inputStream.bufferedReader().forEachLine { line ->
                    StreamParser.parse(line).forEach(onEvent)
                }
            }
            val code = runCatching { process.waitFor() }.getOrDefault(0)
            onEvent(AgentEvent.Done(code == 0, if (code == 0) "" else "Exited with $code"))
        }
        thread.isDaemon = true
        thread.start()
        return object : Handle {
            override fun stop() {
                process.destroy()
            }
        }
    }
}