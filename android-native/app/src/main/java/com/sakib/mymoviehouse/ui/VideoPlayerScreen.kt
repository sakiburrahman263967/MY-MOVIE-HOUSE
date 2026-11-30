package com.sakib.mymoviehouse.ui

import android.view.ViewGroup
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.sakib.mymoviehouse.ui.theme.LiquidGlassBackground

/** Public test media for verifying ExoPlayer (no server transcode). */
const val DUMMY_VIDEO_URL = "https://storage.googleapis.com/exoplayer-test-media-0/play.mp3"

/**
 * AndroidX Media3 (ExoPlayer) embedded in Jetpack Compose.
 * - basic ExoPlayer instance
 * - AndroidView -> PlayerView
 * - release() in DisposableEffect to avoid leaks
 * - default Media3 controls (Liquid Glass styling applied elsewhere; can wrap later)
 */
@Composable
fun VideoPlayerScreen(
    modifier: Modifier = Modifier,
    streamUrl: String = DUMMY_VIDEO_URL,
    title: String = "Test stream",
) {
    val context = LocalContext.current

    val exoPlayer = remember(streamUrl) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(streamUrl))
            prepare()
            playWhenReady = true
            repeatMode = Player.REPEAT_MODE_OFF
        }
    }

    // Release player to prevent memory leaks
    DisposableEffect(streamUrl) {
        onDispose { exoPlayer.release() }
    }

    LiquidGlassBackground(modifier = modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize()) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        player = exoPlayer
                        setUseController(true)                 // default Media3 controls
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT,
                        )
                        // Liquid Glass: translucent controller styling can be applied via style; defaults used for now.
                    }
                },
                update = { view -> view.player = exoPlayer },
                modifier = Modifier.fillMaxSize(),
            )

            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.align(Alignment.TopStart).padding(16.dp),
            )
        }
    }
}
