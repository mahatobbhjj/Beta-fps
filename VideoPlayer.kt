package com.example.fpsremap.ui

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.example.fpsremap.data.TimeRemapper
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import kotlin.math.roundToLong
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun VideoPlayer(context: Context, videoUri: Uri, remapper: TimeRemapper, totalOutputDuration: Double, modifier: Modifier = Modifier) {
    val player = ExoPlayer.Builder(context).build().apply {
        setMediaItem(MediaItem.fromUri(videoUri))
        prepare()
    }
    AndroidView(factory = { ctx ->
        com.google.android.exoplayer2.ui.PlayerView(ctx).apply {
            player = this@VideoPlayer.player
            useController = true
        }
    }, modifier = modifier)

    // Simple proxy playback loop using seekTo per remapped time (suitable for proxy low-res)
    // For production use, replace with texture rendering and frame scheduling
    GlobalScope.launch {
        // Not ideal in Compose - demo purposes only
        var playing = false
        // This demo does not include play control; hooking to UI needed
    }
}
