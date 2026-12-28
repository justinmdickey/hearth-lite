package dev.dickey.hearthlite.runner

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Turns one line of `claude -p --output-format stream-json` into events.
 * Lenient by rule: a blank, broken or unknown line yields nothing, never a crash.
 */
object StreamParser {

    private val json = Json { ignoreUnknownKeys = true }

    fun parse(line: String): List<AgentEvent> {
        val trimmed = line.trim()
        if (trimmed.isEmpty()) return emptyList()
        val obj = runCatching { json.parseToJsonElement(trimmed).jsonObject }.getOrNull() ?: return emptyList()
        return when (obj.string("type")) {
            "assistant" -> assistantEvents(obj)
            "result" -> listOf(AgentEvent.Done(ok = obj.bool("is_error") != true, note = obj.string("result").orEmpty()))
            else -> emptyList()
        }
    }

    private fun assistantEvents(obj: JsonObject): List<AgentEvent> {
        val message = obj["message"]?.jsonObject ?: return emptyList()
        val content = message["content"]?.jsonArray ?: return emptyList()
        return content.mapNotNull { item ->
            val part = item.jsonObject
            when (part.string("type")) {
                "text" -> part.string("text")?.takeIf { it.isNotEmpty() }?.let { AgentEvent.Delta(it) }
                "tool_use" -> AgentEvent.Tool(name = part.string("name").orEmpty(), detail = toolDetail(part))
                else -> null
            }
        }
    }

    /** The command a tool runs, when the agent says so; otherwise the first short value it offers. */
    private fun toolDetail(part: JsonObject): String {
        val input = part["input"]?.jsonObject ?: return ""
        input["command"]?.jsonPrimitive?.contentOrNull?.let { return it }
        input["description"]?.jsonPrimitive?.contentOrNull?.let { return it }
        input["file_path"]?.jsonPrimitive?.contentOrNull?.let { return it }
        return input.values.firstOrNull { it is JsonPrimitive && it.isString }?.jsonPrimitive?.contentOrNull.orEmpty()
    }

    private fun JsonObject.string(key: String): String? =
        (this[key] as? JsonPrimitive)?.takeIf { it.isString }?.contentOrNull

    private fun JsonObject.bool(key: String): Boolean? =
        (this[key] as? JsonPrimitive)?.let { runCatching { it.content.toBooleanStrict() }.getOrNull() }
}