package com.sakib.mymoviehouse.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sakib.mymoviehouse.data.local.AddonStore
import com.sakib.mymoviehouse.data.local.ContinueWatchingStore
import com.sakib.mymoviehouse.data.local.WatchlistStore
import com.sakib.mymoviehouse.ui.theme.GlassCard
import com.sakib.mymoviehouse.ui.theme.GlassColors
import com.sakib.mymoviehouse.ui.theme.GlassPillButton

/** Settings: clear cache, manage data, app info; shows Watchlist + Continue Watching counts. */
@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val addonStore = remember { AddonStore(context) }
    val watchlist = remember { WatchlistStore(context) }
    val continueStore = remember { ContinueWatchingStore(context) }
    var refresh by remember { mutableStateOf(0) }

    Column(modifier = modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Settings", color = Color.White, fontWeight = FontWeight.Black, fontSize = 22.sp)

        GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("App info", color = Color.White, fontWeight = FontWeight.Bold)
                Text("My Movie House (native Kotlin)", color = GlassColors.TextSecondary, fontSize = 12.sp)
                Text("Package: com.sakib.mymoviehouse", color = GlassColors.TextTertiary, fontSize = 11.sp)
                Text("No backend. Manual addons + custom FTP.", color = GlassColors.TextTertiary, fontSize = 11.sp)
            }
        }

        GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Managing data", color = Color.White, fontWeight = FontWeight.Bold)
                Text("Watchlist: ${watchlist.list().size}", color = GlassColors.TextSecondary, fontSize = 12.sp)
                Text("Continue Watching: ${continueStore.list().size}", color = GlassColors.TextSecondary, fontSize = 12.sp)
                Text("Addons: ${addonStore.getStremioAddons().size} Stremio, ${addonStore.getFtpServers().size} FTP", color = GlassColors.TextSecondary, fontSize = 12.sp)
                GlassPillButton(onClick = { watchlist.clear(); continueStore.clear(); refresh++ }) { Box(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) { Text("Clear Watchlist + Continue Watching", color = Color.White) } }
                GlassPillButton(onClick = { addonStore.clearAll(); refresh++ }) { Box(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) { Text("Remove all addons", color = Color.White) } }
            }
        }

        GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Clear cache", color = Color.White, fontWeight = FontWeight.Bold)
                GlassPillButton(onClick = {
                    addonStore.clearAll(); watchlist.clear(); continueStore.clear(); refresh++
                    // clear any app-private cache dir
                    runCatching { context.cacheDir.deleteRecursively() }
                }) { Box(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) { Text("Clear cache + local data", color = Color.White) } }
            }
        }
    }
}
