package com.sakib.mymoviehouse.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.net.Uri
import android.view.SurfaceHolder
import android.view.SurfaceView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.sakib.mymoviehouse.data.local.ContinueWatchingStore
import com.sakib.mymoviehouse.data.local.WatchProgress
import com.sakib.mymoviehouse.ui.theme.GlassCard
import com.sakib.mymoviehouse.ui.theme.GlassColors
import com.sakib.mymoviehouse.ui.theme.GlassPillButton
import com.sakib.mymoviehouse.ui.theme.PillShape
import kotlinx.coroutines.delay
import org.videolan.libvlc.LibVLC
import org.videolan.libvlc.Media
import org.videolan.libvlc.MediaPlayer

const val DUMMY_VIDEO_URL = "https://storage.googleapis.com/exoplayer-test-media-0/play.mp3"

private fun Context.findActivity(): Activity? {
    var ctx: Context? = this
    while (ctx is ContextWrapper) { if (ctx is Activity) return ctx; ctx = ctx.baseContext }
    return null
}
private fun fmt(ms: Long): String {
    val s = (ms / 1000).coerceAtLeast(0); val h = s / 3600; val m = (s % 3600) / 60; val sec = s % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, sec) else "%02d:%02d".format(m, sec)
}

data class TrackOpt(val id: Int, val name: String)

/**
 * Ultimate native video player (LibVLC, NO backend / NO server transcode).
 * AC3/DTS + HEVC/MKV + FTP + direct MP4 + HLS; custom Liquid Glass controls.
 * Play/Pause, 10s skip, Seek, Volume, Mute, Speed, Audio tracks, Subtitles, Fullscreen; progress saved locally.
 */
@Composable
fun VideoPlayerScreen(
    modifier: Modifier = Modifier,
    streamUrl: String = DUMMY_VIDEO_URL,
    title: String = "Test stream",
    id: String = streamUrl,
    poster: String? = null,
    type: String = "movie",
    onClose: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }

    // LibVLC + MediaPlayer
    val libvlc = remember(context) { LibVLC(context, arrayListOf("--no-stats", "--audio-time-stretch")) }
    val mediaPlayer = remember { MediaPlayer(libvlc) }
    val vlcOut = mediaPlayer.vlcVout

    // state
    var isPlaying by remember { mutableStateOf(false) }
    var currentTime by remember { mutableStateOf(0L) }
    var duration by remember { mutableStateOf(0L) }
    var volume by remember { mutableStateOf(1f) }        // 0..1
    var isMuted by remember { mutableStateOf(false) }
    var speed by remember { mutableStateOf(1f) }
    var isFullscreen by remember { mutableStateOf(false) }
    var controlsVisible by remember { mutableStateOf(true) }
    var audioTracks by remember { mutableStateOf<List<TrackOpt>>(emptyList()) }
    var subtitleTracks by remember { mutableStateOf<List<TrackOpt>>(listOf(TrackOpt(-1, "Off"))) }
    var showAudioMenu by remember { mutableStateOf(false) }
    var showSubtitleMenu by remember { mutableStateOf(false) }
    var showSpeedMenu by remember { mutableStateOf(false) }

    val continueStore = remember { ContinueWatchingStore(context) }
    var restored by remember { mutableStateOf(false) }

    // build media
    DisposableEffect(streamUrl) {
        val media = Media(libvlc, Uri.parse(streamUrl)).apply { setHWDecoderEnabled(true, false) }
        mediaPlayer.media = media
        media.release()
        mediaPlayer.play()
        // restore progress
        val saved = continueStore.get(id)
        if (saved != null && saved.positionMs > 0) mediaPlayer.setTime(saved.positionMs)
        restored = true
        onDispose { /* handled below */ }
    }

    // event listener
    DisposableEffect(streamUrl) {
        val listener = MediaPlayer.EventListener { event ->
            when (event.type) {
                MediaPlayer.Event.Playing -> isPlaying = true
                MediaPlayer.Event.Paused, MediaPlayer.Event.Stopped -> isPlaying = false
                MediaPlayer.Event.LengthChanged -> duration = mediaPlayer.length
                MediaPlayer.Event.TimeChanged -> currentTime = mediaPlayer.time
                MediaPlayer.Event.Vout -> refreshTracks(mediaPlayer) { a, s -> audioTracks = a; subtitleTracks = s }
            }
        }
        mediaPlayer.setEventListener(listener)
        onDispose { mediaPlayer.setEventListener(null) }
    }

    // periodic time refresh + tracks
    LaunchedEffect(streamUrl) {
        while (true) {
            currentTime = mediaPlayer.time
            duration = mediaPlayer.length
            isPlaying = mediaPlayer.isPlaying
            delay(250)
        }
    }

    // apply volume/mute
    LaunchedEffect(volume, isMuted) { mediaPlayer.setVolume(if (isMuted) 0 else (volume * 100).toInt()) }
    // apply speed
    LaunchedEffect(speed) { mediaPlayer.setRate(speed) }

    // save progress + release
    DisposableEffect(streamUrl) {
        onDispose {
            val pos = mediaPlayer.time
            val dur = mediaPlayer.length
            if (dur > 0) continueStore.save(WatchProgress(id = id, type = type, title = title, poster = poster, streamUrl = streamUrl, positionMs = pos, durationMs = dur))
            mediaPlayer.stop()
            vlcOut.detachViews()
            mediaPlayer.release()
            libvlc.release()
        }
    }

    Box(modifier = modifier.fillMaxSize().background(Color.Black)) {
        // Surface
        AndroidView(
            factory = { ctx ->
                SurfaceView(ctx).apply {
                    holder.addCallback(object : SurfaceHolder.Callback {
                        override fun surfaceCreated(holder: SurfaceHolder) { vlcOut.setVideoSurface(holder.surface, holder); vlcOut.attachViews() }
                        override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) { vlcOut.setWindowSize(width, height) }
                        override fun surfaceDestroyed(holder: SurfaceHolder) { vlcOut.detachViews() }
                    })
                }
            },
            modifier = Modifier.fillMaxSize(),
        )

        if (controlsVisible) {
            // ---------- Top bar (Liquid Glass) ----------
            GlassCard(
                modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth().padding(12.dp),
                shape = RoundedCornerShape(20.dp),
                contentPadding = 8.dp,
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onClose?.invoke() }) { Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White) }
                    Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, modifier = Modifier.weight(1f))
                    IconButton(onClick = { toggleFullscreen(activity, isFullscreen) { isFullscreen = it } }) {
                        Icon(if (isFullscreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen, contentDescription = "Fullscreen", tint = Color.White)
                    }
                }
            }

            // ---------- Center play ----------
            Box(modifier = Modifier.align(Alignment.Center)) {
                GlassPillButton(onClick = { if (mediaPlayer.isPlaying) mediaPlayer.pause() else mediaPlayer.play() }) {
                    Box(Modifier.padding(16.dp)) { Icon(if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow, null, tint = Color.White, modifier = Modifier.size(36.dp)) }
                }
            }

            // ---------- Bottom controls (Liquid Glass) ----------
            GlassCard(
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(12.dp),
                shape = RoundedCornerShape(24.dp),
                contentPadding = 12.dp,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Seek bar
                    Slider(
                        value = if (duration > 0) currentTime.toFloat() / duration.toFloat() else 0f,
                        onValueChange = { frac -> val target = (frac * duration).toLong(); mediaPlayer.setTime(target); currentTime = target },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(fmt(currentTime), color = GlassColors.TextSecondary, fontSize = 11.sp)
                        Spacer(Modifier.weight(1f))
                        Text(fmt(duration), color = GlassColors.TextSecondary, fontSize = 11.sp)
                    }
                    // Buttons
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { mediaPlayer.setTime((mediaPlayer.time - 10000).coerceAtLeast(0)) }) { Icon(Icons.Filled.Replay10, null, tint = Color.White) }
                        IconButton(onClick = { if (mediaPlayer.isPlaying) mediaPlayer.pause() else mediaPlayer.play() }) { Icon(if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow, null, tint = Color.White) }
                        IconButton(onClick = { val d = if (duration > 0) duration else Long.MAX_VALUE; mediaPlayer.setTime((mediaPlayer.time + 10000).coerceAtMost(d)) }) { Icon(Icons.Filled.Forward10, null, tint = Color.White) }

                        // Speed
                        Box {
                            GlassPillButton(onClick = { showSpeedMenu = true }) { Box(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) { Text(("%.2fx").format(speed), color = Color.White, fontSize = 12.sp) } }
                            DropdownMenu(expanded = showSpeedMenu, onDismissRequest = { showSpeedMenu = false }) {
                                listOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f).forEach { sp ->
                                    DropdownMenuItem(text = { Text(("%.2fx").format(sp)) }, onClick = { speed = sp; showSpeedMenu = false })
                                }
                            }
                        }
                        // Audio tracks
                        Box {
                            IconButton(onClick = { refreshTracks(mediaPlayer) { a, s -> audioTracks = a; subtitleTracks = s }; showAudioMenu = true }) { Icon(Icons.Filled.Audiotrack, null, tint = Color.White) }
                            DropdownMenu(expanded = showAudioMenu, onDismissRequest = { showAudioMenu = false }) {
                                if (audioTracks.isEmpty()) DropdownMenuItem(text = { Text("Default audio") }, onClick = { showAudioMenu = false })
                                audioTracks.forEach { t -> DropdownMenuItem(text = { Text(t.name) }, onClick = { mediaPlayer.setAudioTrack(t.id); showAudioMenu = false }) }
                            }
                        }
                        // Subtitles
                        Box {
                            IconButton(onClick = { refreshTracks(mediaPlayer) { a, s -> audioTracks = a; subtitleTracks = s }; showSubtitleMenu = true }) { Icon(Icons.Filled.Subtitles, null, tint = Color.White) }
                            DropdownMenu(expanded = showSubtitleMenu, onDismissRequest = { showSubtitleMenu = false }) {
                                subtitleTracks.forEach { t -> DropdownMenuItem(text = { Text(t.name) }, onClick = { mediaPlayer.setSpuTrack(t.id); showSubtitleMenu = false }) }
                            }
                        }
                        // Volume + mute
                        IconButton(onClick = { isMuted = !isMuted }) { Icon(if (isMuted || volume == 0f) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp, null, tint = Color.White) }
                        Slider(value = if (isMuted) 0f else volume, onValueChange = { volume = it; isMuted = false }, modifier = Modifier.width(90.dp))
                    }
                }
            }
        }
    }
}

private fun refreshTracks(mp: MediaPlayer, set: (List<TrackOpt>, List<TrackOpt>) -> Unit) {
    val audio = runCatching { mp.audioTracks?.map { TrackOpt(it.id, it.name) } ?: emptyList() }.getOrElse { emptyList() }
    val subs = runCatching {
        listOf(TrackOpt(-1, "Off")) + (mp.spuTracks?.map { TrackOpt(it.id, it.name) } ?: emptyList())
    }.getOrElse { listOf(TrackOpt(-1, "Off")) }
    set(audio, subs)
}

private fun toggleFullscreen(activity: Activity?, current: Boolean, set: (Boolean) -> Unit) {
    val a = activity ?: return
    val next = !current
    a.requestedOrientation = if (next) ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE else ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
    set(next)
}
