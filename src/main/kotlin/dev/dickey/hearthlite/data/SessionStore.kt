package dev.dickey.hearthlite.data

import dev.dickey.hearthlite.model.Session
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardOpenOption
import kotlinx.serialization.json.Json

/** One JSON file per session under a folder. A broken file is skipped, never fatal. Newest first. */
class SessionStore(private val dir: Path) {

    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true; encodeDefaults = true }

    fun list(): List<Session> {
        if (!Files.isDirectory(dir)) return emptyList()
        val files = dir.toFile().listFiles { file -> file.name.endsWith(".json") } ?: return emptyList()
        return files
            .mapNotNull { file -> runCatching { json.decodeFromString<Session>(Files.readString(file.toPath())) }.getOrNull() }
            .sortedByDescending { it.updatedAtMs }
    }

    fun load(id: String): Session? =
        runCatching { json.decodeFromString<Session>(Files.readString(dir.resolve("$id.json"))) }.getOrNull()

    fun save(session: Session) {
        Files.createDirectories(dir)
        Files.writeString(
            dir.resolve("${session.id}.json"),
            json.encodeToString(Session.serializer(), session),
            StandardOpenOption.CREATE,
            StandardOpenOption.TRUNCATE_EXISTING,
        )
    }

    fun delete(id: String) {
        Files.deleteIfExists(dir.resolve("$id.json"))
    }
}