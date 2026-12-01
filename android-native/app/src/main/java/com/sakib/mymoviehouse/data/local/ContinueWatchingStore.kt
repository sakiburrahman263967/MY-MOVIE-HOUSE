package com.sakib.mymoviehouse.data.local

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

data class WatchProgress(
    val id: String,
    val type: String = "movie",
    val title: String = "",
    val poster: String? = null,
    val streamUrl: String? = null,
    val positionMs: Long = 0,
    val durationMs: Long = 0,
    val updatedAt: Long = 0,
)

/** Continue Watching + resume progress persisted locally. */
class ContinueWatchingStore(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    companion object { private const val PREFS = "mmh_continue_watching"; private const val KEY = "items" }

    fun save(p: WatchProgress) {
        val list = list().filter { it.id != p.id }.toMutableList()
        list.add(0, p.copy(updatedAt = System.currentTimeMillis()))
        prefs.edit().putString(KEY, JSONArray(list.map { toJson(it) }).toString()).apply()
    }

    fun get(id: String): WatchProgress? = list().firstOrNull { it.id == id }
    fun list(): List<WatchProgress> = read()
    fun remove(id: String) { prefs.edit().putString(KEY, JSONArray(list().filter { it.id != id }.map { toJson(it) }).toString()).apply() }
    fun clear() { prefs.edit().clear().apply() }

    private fun read(): List<WatchProgress> = runCatching {
        val arr = JSONArray(prefs.getString(KEY, "[]") ?: "[]")
        (0 until arr.length()).map { fromJson(arr.optJSONObject(it)) }
    }.getOrElse { emptyList() }

    private fun toJson(p: WatchProgress) = JSONObject().apply {
        put("id", p.id); put("type", p.type); put("title", p.title); put("poster", p.poster); put("streamUrl", p.streamUrl)
        put("positionMs", p.positionMs); put("durationMs", p.durationMs); put("updatedAt", p.updatedAt)
    }
    private fun fromJson(o: JSONObject?) = WatchProgress(
        id = o?.optString("id") ?: "",
        type = o?.optString("type", "movie") ?: "movie",
        title = o?.optString("title") ?: "",
        poster = o?.optString("poster").orEmpty().ifBlank { null },
        streamUrl = o?.optString("streamUrl").orEmpty().ifBlank { null },
        positionMs = o?.optLong("positionMs") ?: 0,
        durationMs = o?.optLong("durationMs") ?: 0,
        updatedAt = o?.optLong("updatedAt") ?: 0,
    )
}
