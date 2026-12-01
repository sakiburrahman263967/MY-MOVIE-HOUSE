package com.sakib.mymoviehouse.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.sakib.mymoviehouse.data.local.WatchlistStore
import com.sakib.mymoviehouse.data.model.Meta
import com.sakib.mymoviehouse.ui.theme.GlassCard
import com.sakib.mymoviehouse.ui.theme.GlassColors

@Composable
fun WatchlistScreen(modifier: Modifier = Modifier, onMovieClick: (Meta) -> Unit = {}) {
    val context = LocalContext.current
    val store = remember { WatchlistStore(context) }
    var items by remember { mutableStateOf(store.list()) }
    LazyColumn(modifier = modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("Watchlist", color = Color.White, fontSize = 22.sp) }
        if (items.isEmpty()) item { Text("Empty. Add titles from Detail.", color = GlassColors.TextSecondary, fontSize = 12.sp) }
        items(items) { m ->
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Box(Modifier.size(48.dp, 72.dp).clip(RoundedCornerShape(10.dp))) {
                        m.poster?.let { androidx.compose.foundation.layout.Box { AsyncImage(model = it, contentDescription = null, modifier = Modifier.fillMaxSize()) } }
                    }
                    Column(Modifier.padding(start = 12.dp).weight(1f)) {
                        Text(m.displayTitle, color = Color.White)
                        Text(m.year ?: "", color = GlassColors.TextTertiary, fontSize = 11.sp)
                    }
                    TextButton(onClick = { store.remove(m.id); items = store.list() }) { Text("Remove", color = GlassColors.Accent) }
                    androidx.compose.material3.Button(onClick = { onMovieClick(m) }, shape = RoundedCornerShape(50)) { Text("Play") }
                }
            }
        }
    }
}
