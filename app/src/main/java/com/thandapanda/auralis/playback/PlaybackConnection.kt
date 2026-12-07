package com.thandapanda.auralis.playback

import android.content.ComponentName
import android.content.Context
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.thandapanda.auralis.data.TrackEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import android.net.Uri

@OptIn(UnstableApi::class)
class PlaybackConnection(context: Context) {
    private val appContext = context.applicationContext
    private val _player = MutableStateFlow<Player?>(null)
    val player: StateFlow<Player?> = _player.asStateFlow()
    private var controllerFuture: ListenableFuture<MediaController>? = null

    init {
        val token = SessionToken(appContext, ComponentName(appContext, PlaybackService::class.java))
        val future = MediaController.Builder(appContext, token).buildAsync()
        controllerFuture = future
        future.addListener({
            _player.value = runCatching { future.get() }.getOrNull()
        }, ContextCompat.getMainExecutor(appContext))
    }

    fun playTracks(tracks: List<TrackEntity>, startIndex: Int) {
        val controller = _player.value ?: return
        if (tracks.isEmpty()) return
        controller.setMediaItems(tracks.map(::toMediaItem), startIndex.coerceIn(tracks.indices), 0L)
        controller.prepare()
        controller.play()
    }

    fun addToQueue(track: TrackEntity, playNext: Boolean = false) {
        val controller = _player.value ?: return
        val item = toMediaItem(track)
        if (playNext && controller.currentMediaItemIndex >= 0) {
            controller.addMediaItem(controller.currentMediaItemIndex + 1, item)
        } else {
            controller.addMediaItem(item)
        }
    }

    fun release() {
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        _player.value = null
    }

    private fun toMediaItem(track: TrackEntity): MediaItem {
        val metadata = MediaMetadata.Builder()
            .setTitle(track.title)
            .setArtist(track.artist)
            .setAlbumTitle(track.album)
            .apply { track.artworkUri?.let { setArtworkUri(Uri.parse(it)) } }
            .build()
        return MediaItem.Builder()
            .setMediaId(track.mediaId.toString())
            .setUri(Uri.parse(track.uri))
            .setMediaMetadata(metadata)
            .build()
    }
}
