package com.sakib.mymoviehouse.data.repository

import com.sakib.mymoviehouse.data.local.AddonStore
import com.sakib.mymoviehouse.data.model.Meta
import com.sakib.mymoviehouse.data.model.Stream
import com.sakib.mymoviehouse.data.remote.CustomFtpManager
import com.sakib.mymoviehouse.data.remote.StremioAddonManager

/**
 * No backend. Manual sources only (app starts empty):
 *  - Stremio addon manifest URLs (SharedPreferences)
 *  - Custom FTP / file server base URLs (SharedPreferences)
 */
class HomeRepository(
    private val addonStore: AddonStore,
    private val manager: StremioAddonManager = StremioAddonManager(),
    private val customFtpManager: CustomFtpManager = CustomFtpManager(),
) {
    val addons get() = addonStore.getStremioAddons()
    val ftpServers get() = addonStore.getFtpServers()

    init { refreshAddonsFromStore() }

    fun refreshAddonsFromStore() {
        manager.addons.clear()
        manager.addons.addAll(addonStore.getStremioAddons())
    }

    suspend fun fetchMovies(): List<Meta> {
        refreshAddonsFromStore()
        val out = mutableListOf<Meta>()
        for (manifestUrl in manager.addons) {
            val manifest = manager.fetchManifest(manifestUrl) ?: continue
            for (catalog in manifest.catalogs) {
                if (catalog.extraRequired.any { it == "search" }) continue
                out.addAll(manager.getCatalog(manifestUrl, catalog.type, catalog.id))
            }
        }
        return out
    }

    suspend fun getMeta(type: String, id: String): Meta? {
        refreshAddonsFromStore()
        return manager.addons.firstNotNullOfOrNull { manager.getMeta(it, type, id) }
    }

    suspend fun getStreams(type: String, id: String): List<Stream> {
        refreshAddonsFromStore()
        val stremio = manager.getStreamsFromAll(type, id)
        val ftp = customFtpManager.fetchAll(addonStore.getFtpServers())
        return stremio + ftp
    }
}
