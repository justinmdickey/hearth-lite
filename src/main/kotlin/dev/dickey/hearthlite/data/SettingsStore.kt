package dev.dickey.hearthlite.data

import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardOpenOption
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class Settings(
    val agentPath: String = "claude",
    val apiKey: String? = null,
    val model: String = "",
    val theme: String = "dark",
    val accent: String = "gold",
)

/** Settings live in one file. Missing or broken means defaults, never a crash. */
class SettingsStore(private val file: Path) {

    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true; encodeDefaults = true }

    fun load(): Settings =
        if (Files.isRegularFile(file)) {
            runCatching { json.decodeFromString<Settings>(Files.readString(file)) }.getOrNull() ?: Settings()
        } else {
            Settings()
        }

    fun save(settings: Settings) {
        Files.createDirectories(file.parent)
        Files.writeString(
            file,
            json.encodeToString(Settings.serializer(), settings),
            StandardOpenOption.CREATE,
            StandardOpenOption.TRUNCATE_EXISTING,
        )
    }
}