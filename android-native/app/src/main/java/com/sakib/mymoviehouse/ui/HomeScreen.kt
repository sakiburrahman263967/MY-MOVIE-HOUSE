package com.sakib.mymoviehouse.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.sakib.mymoviehouse.data.model.Meta
import com.sakib.mymoviehouse.data.local.ContinueWatchingStore
import com.sakib.mymoviehouse.data.local.WatchlistStore
import androidx.compose.ui.platform.LocalContext
import com.sakib.mymoviehouse.ui.theme.GlassCard
import com.sakib.mymoviehouse.ui.theme.GlassColors
import com.sakib.mymoviehouse.ui.theme.GlassPillButton
import com.sakib.mymoviehouse.ui.theme.PillShape
import com.sakib.mymoviehouse.viewmodel.HomeUiState
import com.sakib.mymoviehouse.viewmodel.HomeViewModel

/** Task 3C wiring: HomeViewModel (StateFlow) + GlassCard + Coil + click -> player. */
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(),
    onMovieClick: (Meta) -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }

    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("My Movie House", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Black)
        Text("Apple Vision Pro • Liquid Glass", style = MaterialTheme.typography.labelSmall, color = GlassColors.TextTertiary)

        // Search bar (glass pill)
        GlassCard(modifier = Modifier.fillMaxWidth(), shape = PillShape, contentPadding = 4.dp) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search movies & shows...", color = GlassColors.TextTertiary) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = GlassColors.TextSecondary) },
                singleLine = true,
                shape = PillShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedBorderColor = GlassColors.Accent,
                    unfocusedBorderColor = Color.Transparent,
                    cursorColor = GlassColors.Accent,
                ),
            )
        }

        // ---- Continue Watching (local progress; resume) ----
        run {
            val context = LocalContext.current
            val continueStore = remember(context) { ContinueWatchingStore(context) }
            val items = continueStore.list()
            if (items.isNotEmpty()) {
                Text("Continue Watching", color = Color.White, fontWeight = FontWeight.Bold)
                androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(items) { wp ->
                        GlassCard(modifier = Modifier.size(width = 120.dp, height = 72.dp)) {
                            androidx.compose.material3.Button(
                                onClick = {
                                    val m = Meta(id = wp.id, type = wp.type, name = wp.title, title = wp.title, poster = wp.poster)
                                    onMovieClick(m)
                                },
                                modifier = Modifier.fillMaxSize(),
                                shape = RoundedCornerShape(16.dp),
                            ) { Text(wp.title.ifBlank { "Resume" }, maxLines = 1, color = Color.White, fontSize = 11.sp) }
                        }
                    }
                }
            }
        }

        when (val s = state) {
            is HomeUiState.Loading -> {
                Box(modifier = Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = GlassColors.Accent)
                }
            }
            is HomeUiState.Error -> {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Failed to load", color = Color.White, fontWeight = FontWeight.Bold)
                        Text(s.message, color = GlassColors.TextSecondary, fontSize = 12.sp)
                        GlassPillButton(onClick = { viewModel.load() }) {
                            Box(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) { Text("Retry", color = Color.White) }
                        }
                    }
                }
            }
            is HomeUiState.Success -> {
                val movies = s.movies
                val filtered = if (query.isBlank()) movies else movies.filter { (it.displayTitle).contains(query, ignoreCase = true) }
                if (filtered.isEmpty()) {
                    GlassCard(modifier = Modifier.fillMaxWidth()) { Text("No movies found", color = GlassColors.TextSecondary) }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                        items(filtered, key = { it.id.ifEmpty { it.displayTitle } }) { movie ->
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    // poster (Coil) 2:3
                                    Box(modifier = Modifier.size(width = 56.dp, height = 84.dp).clip(RoundedCornerShape(14.dp))) {
                                        if (!movie.poster.isNullOrBlank()) {
                                            AsyncImage(
                                                model = movie.poster,
                                                contentDescription = movie.displayTitle,
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop,
                                            )
                                        } else {
                                            GlassCard(modifier = Modifier.fillMaxSize(), shape = RoundedCornerShape(14.dp), contentPadding = 0.dp) {}
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f).padding(start = 14.dp)) {
                                        Text(movie.displayTitle, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1)
                                        Text(movie.year ?: movie.releaseInfo ?: "", color = GlassColors.TextTertiary, fontSize = 11.sp)
                                        Text(movie.description ?: movie.type, color = GlassColors.TextSecondary, fontSize = 12.sp, maxLines = 1)
                                    }
                                    GlassPillButton(onClick = { onMovieClick(movie) }) {
                                        Box(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                            Icon(Icons.Filled.PlayArrow, contentDescription = "Play", tint = Color.White)
                                        }
                                    }
                                }
                            }
                        }
                        item { Spacer(Modifier.height(8.dp)) }
                    }
                }
            }
        }
    }
}
