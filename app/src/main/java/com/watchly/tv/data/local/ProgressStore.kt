package com.watchly.tv.data.local

import android.content.Context
import com.watchly.tv.data.model.Progress

/** Saves one resume position per title in SharedPreferences. */
class ProgressStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("watchly_progress", Context.MODE_PRIVATE)

    fun put(id: Int, episode: String, positionMs: Long, durationMs: Long) {
        prefs.edit().putString("p_$id", "$episode|$positionMs|$durationMs").apply()
    }

    fun clear(id: Int) { prefs.edit().remove("p_$id").apply() }

    /** Saved position in ms for this exact episode, or 0. */
    fun position(id: Int, episode: String): Long {
        val parts = prefs.getString("p_$id", null)?.split("|") ?: return 0L
        return if (parts.size == 3 && parts[0] == episode) parts[1].toLongOrNull() ?: 0L else 0L
    }

    fun all(): Map<Int, Progress> = prefs.all.mapNotNull { (key, value) ->
        val id = key.removePrefix("p_").toIntOrNull() ?: return@mapNotNull null
        val parts = (value as? String)?.split("|") ?: return@mapNotNull null
        val position = parts.getOrNull(1)?.toLongOrNull() ?: return@mapNotNull null
        val duration = parts.getOrNull(2)?.toLongOrNull()?.takeIf { it > 0 } ?: return@mapNotNull null
        id to Progress((position.toFloat() / duration).coerceIn(0f, 1f), parts[0])
    }.toMap()
}

