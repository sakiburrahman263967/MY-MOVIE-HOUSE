package com.sakib.mymoviehouse.data.local

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray

/** Local persistence for MANUALLY added sources. App starts completely empty; nothing hardcoded. */
class AddonStore(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS = "mmh_addons"
        private const val KEY_STREMIO = "stremio_manifest_urls"
        private const val KEY_FTP = "custom_ftp_urls"
    }

    // ---- Stremio addon manifest URLs ----
    fun getStremioAddons(): MutableList<String> = readList(KEY_STREMIO)
    fun addStremioAddon(url: String) { if (url.isNotBlank()) mutate(KEY_STREMIO) { it.add(url.trim()) } }
    fun removeStremioAddon(url: String) { mutate(KEY_STREMIO) { it.remove(url) } }

    // ---- Custom FTP / file server base URLs ----
    fun getFtpServers(): MutableList<String> = readList(KEY_FTP)
    fun addFtpServer(url: String) { if (url.isNotBlank()) mutate(KEY_FTP) { it.add(url.trim()) } }
    fun removeFtpServer(url: String) { mutate(KEY_FTP) { it.remove(url) } }

    fun clearAll() { prefs.edit().clear().apply() }

    // ---- helpers ----
    private fun readList(key: String): MutableList<String> = runCatching {
        val arr = JSONArray(prefs.getString(key, "[]") ?: "[]")
        MutableList(arr.length()) { arr.optString(it) }
    }.getOrElse { mutableListOf() }

    private fun mutate(key: String, block: (MutableList<String>) -> Unit) {
        val list = readList(key)
        block(list)
        prefs.edit().putString(key, JSONArray(list).toString()).apply()
    }
}
