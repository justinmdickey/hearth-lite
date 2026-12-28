package dev.dickey.hearthlite.runner

/** What an agent says while it works. The transcript draws these; tests assert on them. */
sealed interface AgentEvent {
    data class Delta(val text: String) : AgentEvent
    data class Tool(val name: String, val detail: String) : AgentEvent
    data class Done(val ok: Boolean, val note: String) : AgentEvent
}