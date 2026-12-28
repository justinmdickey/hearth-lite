package dev.dickey.hearthlite.model

import kotlinx.serialization.Serializable

/** One line of a transcript. `event` lines are quiet grey rows (tool use), not chat. */
@Serializable
data class ChatMessage(val role: String, val text: String, val atMs: Long)

/** A session lives on a working folder: the agent runs there, history is kept beside it. */
@Serializable
data class Session(
    val id: String,
    val title: String,
    val folder: String,
    val agent: String,
    val createdAtMs: Long,
    val updatedAtMs: Long,
    val messages: List<ChatMessage> = emptyList(),
)