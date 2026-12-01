package com.sakib.mymoviehouse.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sakib.mymoviehouse.ui.theme.GlassCard

@Composable
fun LiveTvScreen(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("Live TV", color = Color.White, fontSize = 18.sp)
            Text("Add a Stremio live addon manifest in Addons to watch live streams.", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
        }
    }
}
