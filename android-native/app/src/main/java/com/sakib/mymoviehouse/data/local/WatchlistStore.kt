package com.sakib.mymoviehouse.data.local

import android.content.Context
import android.content.SharedPreferences
import com.sakib.mymoviehouse.data.model.Meta
import org.json.JSONArray
import org.json.JSONObject

/** Watchlist persisted locally. */
class WatchlistStore(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    companion object { private const val PREFS = "mmh_watchlist"; private const val KEY = "items" }

    fun has(id: String): Boolean = list().any { it.id == id }

    fun toggle(meta: Meta) { if (has(meta.id)) remove(meta.id) else add(meta) }

    fun add(meta: Meta) {
        val list = list().filter { it.id != meta.id }.toMutableList()
        list.add(0, meta)
        save(list)
    }

    fun remove(id: String) { save(list().filter { it.id != id }) }
    fun list(): List<Meta> = read()
    fun clear() { prefs.edit().clear().apply() }

    private fun read(): List<Meta> = runCatching {
        val arr = JSONArray(prefs.getString(KEY, "[]") ?: "[]")
        (0 until arr.length()).mapNotNull { fromJson(arr.optJSONObject(it)) }
    }.getOrElse { emptyList() }

    private fun save(list: List<Meta>) { prefs.edit().putString(KEY, JSONArray(list.map { toJson(it) }).toString()).apply() }

    private fun toJson(m: Meta) = JSONObject().apply {
        put("id", m.id); put("type", m.type); put("name", m.name ?: m.title); put("poster", m.poster)
        put("background", m.background); put("year", m.year); put("releaseInfo", m.releaseInfo); put("description", m.description)
    }
    private fun fromJson(o: JSONObject?): Meta? = o?.let {
        Meta(
            id = it.optString("id"),
            type = it.optString("type", "movie"),
            name = it.optString("name").ifBlank { null },
            title = it.optString("name").ifBlank { null },
            poster = it.optString("poster").ifBlank { null },
            background = it.optString("background").ifBlank { null },
            year = it.optString("year").ifBlank { null },
            releaseInfo = it.optString("releaseInfo").ifBlank { null },
            description = it.optString("description").ifBlank { null },
        )
    }
}
