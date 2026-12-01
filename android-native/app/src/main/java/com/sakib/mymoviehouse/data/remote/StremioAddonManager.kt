package com.sakib.mymoviehouse.data.remote

import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonParser
import com.google.gson.annotations.SerializedName
import com.sakib.mymoviehouse.data.model.Meta
import com.sakib.mymoviehouse.data.model.Stream
import com.sakib.mymoviehouse.data.model.StreamsResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

/** Stremio manifest. */
data class StremioManifest(
    val id: String? = null,
    val name: String? = null,
    val version: String? = null,
    val description: String? = null,
    val resources: List<JsonElement> = emptyList(),
    val types: List<String> = emptyList(),
    val idPrefixes: List<String> = emptyList(),
    val catalogs: List<StremioCatalog> = emptyList(),
    var baseUrl: String? = null,   // resolved locally; not part of remote manifest
)

data class StremioCatalog(
    val id: String = "",
    val type: String = "movie",
    val name: String = "",
    val extraRequired: List<String> = emptyList(),
)

data class CatalogResponse(val metas: List<Meta> = emptyList())
data class MetaResponse(val meta: Meta? = null)

/**
 * Native Kotlin Stremio Addon Manager (NO backend, NO Retrofit base URL).
 * Fetches manifest.json, /catalog/..., /stream/... directly from addon URLs over OkHttp
 * and parses raw JSON into Kotlin data classes locally.
 */
class StremioAddonManager(
    private val client: OkHttpClient = OkHttpClient(),
    private val gson: Gson = Gson(),
) {
    /** Addons = Stremio manifest URLs added MANUALLY (app starts completely empty; nothing hardcoded). */
    val addons: MutableList<String> = mutableListOf()

    companion object { /* nothing hardcoded */ }

    fun addAddon(manifestUrl: String) { if (manifestUrl.isNotBlank()) addons.add(manifestUrl.trim()) }
    fun removeAddon(manifestUrl: String) { addons.remove(manifestUrl) }

    // ---- manifest ----
    suspend fun fetchManifest(manifestUrl: String): StremioManifest? = withContext(Dispatchers.IO) {
        val raw = httpGet(manifestUrl) ?: return@withContext null
        runCatching {
            val obj = JsonParser.parseString(raw).asJsonObject
            val manifest = gson.fromJson(obj, StremioManifest::class.java)
            manifest.baseUrl = baseUrlOf(manifestUrl)
            manifest
        }.getOrNull()
    }

    // ---- catalog ----
    suspend fun getCatalog(manifestUrl: String, type: String, catalogId: String, extra: Map<String, String> = emptyMap()): List<Meta> =
        withContext(Dispatchers.IO) {
            val base = baseUrlOf(manifestUrl)
            val suffix = extra.entries
                .filter { it.value.isNotBlank() }
                .joinToString("/") { "${enc(it.key)}=${enc(it.value)}" }
                .let { if (it.isEmpty()) "" else "/$it" }
            val url = "$base/catalog/${enc(type)}/${enc(catalogId)}$suffix.json"
            val raw = httpGet(url) ?: return@withContext emptyList()
            runCatching { gson.fromJson(raw, CatalogResponse::class.java)?.metas ?: emptyList() }.getOrElse { emptyList() }
        }

    // ---- meta ----
    suspend fun getMeta(manifestUrl: String, type: String, id: String): Meta? = withContext(Dispatchers.IO) {
        val base = baseUrlOf(manifestUrl)
        val url = "$base/meta/${enc(type)}/${enc(id)}.json"
        val raw = httpGet(url) ?: return@withContext null
        runCatching { gson.fromJson(raw, MetaResponse::class.java)?.meta }.getOrNull()
    }

    // ---- streams ----
    suspend fun getStreams(manifestUrl: String, type: String, id: String): List<Stream> = withContext(Dispatchers.IO) {
        val base = baseUrlOf(manifestUrl)
        val url = "$base/stream/${enc(type)}/${enc(id)}.json"
        val raw = httpGet(url) ?: return@withContext emptyList()
        runCatching { gson.fromJson(raw, StreamsResponse::class.java)?.streams ?: emptyList() }.getOrElse { emptyList() }
    }

    /** Fetch streams from ALL enabled addons that support streams. */
    suspend fun getStreamsFromAll(type: String, id: String): List<Stream> = withContext(Dispatchers.IO) {
        addons.mapNotNull { manifestUrl ->
            runCatching {
                val manifest = fetchManifest(manifestUrl) ?: return@mapNotNull null
                if (!addonSupportsStream(manifest, type, id)) return@mapNotNull null
                getStreams(manifestUrl, type, id)
            }.getOrNull()
        }.flatten()
    }

    fun addonSupportsStream(manifest: StremioManifest, type: String, id: String): Boolean {
        val hasStream = manifest.resources.any { resourceName(it) == "stream" }
        if (!hasStream) return false
        if (manifest.types.isNotEmpty() && type !in manifest.types) return false
        if (manifest.idPrefixes.isNotEmpty() && manifest.idPrefixes.none { id.startsWith(it) }) return false
        return true
    }

    // ---- helpers ----
    private fun resourceName(res: JsonElement): String? =
        if (res.isJsonPrimitive) res.asString
        else res.asJsonObject?.get("name")?.takeIf { it.isJsonPrimitive }?.asString

    private fun baseUrlOf(manifestUrl: String): String {
        val trimmed = manifestUrl.trim().trimEnd('/')
        return if (trimmed.endsWith("manifest.json", ignoreCase = true)) trimmed.removeSuffix("manifest.json").trimEnd('/')
        else trimmed
    }

    private fun enc(s: String) = java.net.URLEncoder.encode(s, "UTF-8")

    private fun httpGet(url: String): String? = runCatching {
        val request = Request.Builder().url(url).header("Accept", "application/json").build()
        client.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) return@runCatching null
            resp.body?.string()
        }
    }.getOrNull()
}
