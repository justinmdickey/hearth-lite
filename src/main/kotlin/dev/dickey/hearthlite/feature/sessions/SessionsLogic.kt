package dev.dickey.hearthlite.feature.sessions

import dev.dickey.hearthlite.model.Session

data class FolderGroup(val folder: String, val sessions: List<Session>)

/** Pure decisions for the sessions list. The screen only draws what this says. */
object SessionsLogic {

    /** Group by working folder; newest session first inside each group, groups by their newest session. */
    fun group(sessions: List<Session>): List<FolderGroup> =
        sessions.sortedByDescending { it.updatedAtMs }
            .groupBy { it.folder }
            .map { FolderGroup(folder = it.key, sessions = it.value) }

    fun canRun(session: Session, runningIds: Set<String>): Boolean = !runningIds.contains(session.id)

    /** Short, human, monotone: just now, 5 min ago, 3 h ago, 2 d ago, then a date. */
    fun relativeWhen(atMs: Long, nowMs: Long): String {
        val diff = nowMs - atMs
        return when {
            diff < 0 -> "just now"
            diff < 60_000 -> "just now"
            diff < 3_600_000 -> "${diff / 60_000} min ago"
            diff < 86_400_000 -> "${diff / 3_600_000} h ago"
            diff < 604_800_000 -> "${diff / 86_400_000} d ago"
            else -> dateText(atMs)
        }
    }

    private fun dateText(atMs: Long): String =
        java.time.Instant.ofEpochMilli(atMs).atZone(java.time.ZoneId.systemDefault())
            .toLocalDate()
            .format(java.time.format.DateTimeFormatter.ofPattern("MMM d"))

    /** A new session starts named after its folder; the owner can rename later. */
    fun defaultTitle(folder: String): String {
        val trimmed = folder.trim().trimEnd('/', '\\')
        val name = trimmed.substringAfterLast('/').substringAfterLast('\\')
        return name.ifBlank { trimmed }.ifBlank { "Session" }
    }
}