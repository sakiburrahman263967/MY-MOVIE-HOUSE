package com.sakib.mymoviehouse.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sakib.mymoviehouse.data.local.AddonStore
import com.sakib.mymoviehouse.data.model.Meta
import com.sakib.mymoviehouse.ui.theme.GlassCard
import com.sakib.mymoviehouse.viewmodel.SearchViewModel

@Composable
fun SearchScreen(modifier: Modifier = Modifier, onMovieClick: (Meta) -> Unit = {}) {
    val context = LocalContext.current
    val vm = remember { SearchViewModel(AddonStore(context)) }
    val results by vm.results.collectAsStateWithLifecycle()
    val loading by vm.loading.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }

    Column(modifier = modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = query, onValueChange = { query = it; vm.search(it) }, modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search...") }, leadingIcon = { Icon(Icons.Filled.Search, null) }, singleLine = true,
        )
        if (loading) CircularProgressIndicator(color = Color.White)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(results) { m -> GlassCard(modifier = Modifier.fillMaxWidth()) { Button(onClick = { onMovieClick(m) }, modifier = Modifier.fillMaxWidth()) { Text(m.displayTitle, color = Color.White) } } }
        }
    }
}
