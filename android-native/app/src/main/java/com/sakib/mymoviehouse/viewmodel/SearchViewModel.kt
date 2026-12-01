package com.sakib.mymoviehouse.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sakib.mymoviehouse.data.local.AddonStore
import com.sakib.mymoviehouse.data.model.Meta
import com.sakib.mymoviehouse.data.remote.StremioAddonManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SearchViewModel(private val addonStore: AddonStore) : ViewModel() {
    private val manager = StremioAddonManager()
    private val _results = MutableStateFlow<List<Meta>>(emptyList())
    val results: StateFlow<List<Meta>> = _results.asStateFlow()
    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    fun search(query: String) {
        viewModelScope.launch {
            if (query.isBlank()) { _results.value = emptyList(); return@launch }
            _loading.value = true
            manager.addons.clear(); manager.addons.addAll(addonStore.getStremioAddons())
            val out = mutableListOf<Meta>()
            for (manifestUrl in manager.addons) {
                val manifest = manager.fetchManifest(manifestUrl) ?: continue
                for (catalog in manifest.catalogs) {
                    if (catalog.extraRequired.any { it == "search" }.not() && query.isNotBlank()) {
                        // still try search extra
                    }
                    out.addAll(manager.getCatalog(manifestUrl, catalog.type, catalog.id, mapOf("search" to query)))
                }
            }
            _results.value = out
            _loading.value = false
        }
    }
}
