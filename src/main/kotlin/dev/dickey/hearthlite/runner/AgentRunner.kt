package dev.dickey.hearthlite.runner

import java.nio.file.Files
import java.nio.file.Path

/** Starts an agent on a working folder and reports what it says until it finishes. */
interface AgentRunner {
    fun start(prompt: String, folder: Path, onEvent: (AgentEvent) -> Unit): Handle
}

interface Handle {
    fun stop()
}

/** Runs the agent CLI (claude code by default) as a child process, parsing its JSON stream. */
class CliAgentRunner(private val agentPath: String) : AgentRunner {

    override fun start(prompt: String, folder: Path, onEvent: (AgentEvent) -> Unit): Handle {
        if (!Files.isDirectory(folder)) {
            onEvent(AgentEvent.Done(ok = false, note = "Folder not found: $folder"))
            return object : Handle { override fun stop() {} }
        }
        val process = ProcessBuilder(agentPath, "-p", prompt, "--output-format", "stream-json", "--verbose")
            .directory(folder.toFile())
            .redirectErrorStream(false)
            .start()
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