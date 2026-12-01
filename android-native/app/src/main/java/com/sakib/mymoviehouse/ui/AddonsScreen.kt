package com.sakib.mymoviehouse.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sakib.mymoviehouse.data.local.AddonStore
import com.sakib.mymoviehouse.ui.theme.GlassCard
import com.sakib.mymoviehouse.ui.theme.GlassColors
import com.sakib.mymoviehouse.ui.theme.GlassPillButton
import com.sakib.mymoviehouse.ui.theme.PillShape

/** Nothing hardcoded. Manually add/remove Stremio manifest URLs + custom FTP server URLs. */
@Composable
fun AddonsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val store = remember { AddonStore(context) }
    var stremio by remember { mutableStateOf(store.getStremioAddons()) }
    var ftp by remember { mutableStateOf(store.getFtpServers()) }
    var stremioInput by remember { mutableStateOf("") }
    var ftpInput by remember { mutableStateOf("") }

    LazyColumn(modifier = modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Addons", color = Color.White, fontWeight = FontWeight.Black, fontSize = 22.sp) }
        item { Text("App starts empty. Add sources manually.", color = GlassColors.TextSecondary, fontSize = 12.sp) }

        // ---- Stremio addons ----
        item { Text("Stremio Addon Manifest URLs", color = Color.White, fontWeight = FontWeight.Bold) }
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = stremioInput, onValueChange = { stremioInput = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("https://.../manifest.json") }, singleLine = true)
                    GlassPillButton(onClick = { if (stremioInput.isNotBlank()) { store.addStremioAddon(stremioInput); stremio = store.getStremioAddons(); stremioInput = "" } }) {
                        Box(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) { Text("Add Stremio addon", color = Color.White) }
                    }
                }
            }
        }
        items(stremio) { url ->
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(url, color = Color.White, fontSize = 12.sp, modifier = Modifier.weight(1f))
                    TextButton(onClick = { store.removeStremioAddon(url); stremio = store.getStremioAddons() }) { Text("Remove", color = GlassColors.Accent) }
                }
            }
        }

        // ---- Custom FTP ----
        item { Text("Custom FTP / File Server URLs", color = Color.White, fontWeight = FontWeight.Bold) }
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = ftpInput, onValueChange = { ftpInput = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("http://192.168.0.100/  (directory listing)") }, singleLine = true)
                    GlassPillButton(onClick = { if (ftpInput.isNotBlank()) { store.addFtpServer(ftpInput); ftp = store.getFtpServers(); ftpInput = "" } }) {
                        Box(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) { Text("Add FTP server", color = Color.White) }
                    }
                }
            }
        }
        items(ftp) { url ->
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(url, color = Color.White, fontSize = 12.sp, modifier = Modifier.weight(1f))
                    TextButton(onClick = { store.removeFtpServer(url); ftp = store.getFtpServers() }) { Text("Remove", color = GlassColors.Accent) }
                }
            }
        }
    }
}
