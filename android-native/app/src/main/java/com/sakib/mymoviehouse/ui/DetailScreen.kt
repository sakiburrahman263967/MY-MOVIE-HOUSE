package com.sakib.mymoviehouse.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.sakib.mymoviehouse.data.local.WatchlistStore
import com.sakib.mymoviehouse.ui.theme.GlassCard
import com.sakib.mymoviehouse.ui.theme.GlassColors
import com.sakib.mymoviehouse.ui.theme.GlassPillButton
import com.sakib.mymoviehouse.viewmodel.DetailUiState
import com.sakib.mymoviehouse.viewmodel.DetailViewModel

/** Phase 1: Detail loads meta + streams directly from Stremio addons (no backend). */
@Composable
fun DetailScreen(
    type: String,
    id: String,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = viewModel(),
    onPlay: (String) -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val watchlist = remember { WatchlistStore(context) }
    var isSaved by remember { mutableStateOf(watchlist.has(id)) }

    LaunchedEffect(type, id) { viewModel.load(type, id); isSaved = watchlist.has(id) }

    Box(modifier = modifier.fillMaxSize().padding(16.dp)) {
        when (val s = state) {
            is DetailUiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center), color = GlassColors.Accent)
            is DetailUiState.Error -> GlassCard { Text(s.message, color = Color.White) }
            is DetailUiState.Success -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(width = 96.dp, height = 144.dp).clip(RoundedCornerShape(14.dp))) {
                                    s.meta?.poster?.let {
                                        AsyncImage(model = it, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                    }
                                }
                                Column(Modifier.padding(start = 14.dp).weight(1f)) {
                                    Text(s.meta?.displayTitle ?: "Untitled", color = Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp)
                                    Text(s.meta?.year ?: s.meta?.releaseInfo ?: "", color = GlassColors.TextTertiary)
                                    Text(s.meta?.description ?: "", color = GlassColors.TextSecondary, fontSize = 12.sp)
                                }
                            }
                            // Watchlist toggle (local)
                            s.meta?.let { meta ->
                                GlassPillButton(onClick = { watchlist.toggle(meta); isSaved = watchlist.has(meta.id) }) {
                                    Box(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) { Text(if (isSaved) "In Watchlist" else "+ Watchlist", color = Color.White) }
                                }
                            }
                        }
                    }
                    // Series episodes (native Kotlin; no backend). Click episode -> streams for that episode.
                    if (type == "series" || s.meta?.type == "series") {
                        val vids = s.meta?.videos ?: emptyList()
                        if (vids.isNotEmpty()) {
                            item { Text("Episodes", color = Color.White, fontWeight = FontWeight.Bold) }
                            items(vids) { v ->
                                val epId = v.id ?: (id + ":" + (v.season ?: 1) + ":" + (v.episode ?: v.number ?: 1))
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    androidx.compose.material3.Button(onClick = {
                                        // load streams for this episode via DetailViewModel
                                        viewModel.load(type, epId)
                                    }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                                        Text("S" + (v.season ?: 1) + "E" + (v.episode ?: v.number ?: 1) + " " + (v.title ?: v.name ?: ""), color = Color.White, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }

                    item { Text("Streams (" + s.streams.size + ")", color = Color.White, fontWeight = FontWeight.Bold) }
                    items(s.streams) { stream ->
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            val playUrl = stream.url ?: stream.externalUrl
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(stream.name ?: stream.title ?: "Stream", color = Color.White, maxLines = 1)
                                    Text(stream.addonName ?: "", color = GlassColors.TextTertiary, fontSize = 11.sp, maxLines = 1)
                                }
                                if (!playUrl.isNullOrBlank()) {
                                    androidx.compose.material3.Button(onClick = { onPlay(playUrl) }, shape = RoundedCornerShape(50)) {
                                        Text("Play")
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}
