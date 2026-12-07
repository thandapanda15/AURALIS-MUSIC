package com.thandapanda.auralis.playback

import android.content.Context
import android.media.AudioManager
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.Virtualizer
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import org.json.JSONArray
import org.json.JSONObject

/** Owns the playback engine, OS media session, audio effects and a recoverable queue snapshot. */
@OptIn(UnstableApi::class)
class PlaybackService : MediaSessionService() {
    private var mediaSession: MediaSession? = null
    private lateinit var player: ExoPlayer
    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var virtualizer: Virtualizer? = null
    private val audioPrefs by lazy { getSharedPreferences(AUDIO_PREFS, Context.MODE_PRIVATE) }
    private val queuePrefs by lazy { getSharedPreferences(QUEUE_PREFS, Context.MODE_PRIVATE) }
    private val audioPrefsListener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> applyAudioEffects() }
    private val handler = Handler(Looper.getMainLooper())
    private val queueSnapshotTask = object : Runnable {
        override fun run() {
            if (::player.isInitialized && player.mediaItemCount > 0) saveQueueState()
            handler.postDelayed(this, QUEUE_SAVE_INTERVAL_MS)
        }
    }
    private val playerListener = object : Player.Listener {
        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) = saveQueueState()
        override fun onTimelineChanged(timeline: androidx.media3.common.Timeline, reason: Int) = saveQueueState()
        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) = saveQueueState()
        override fun onRepeatModeChanged(repeatMode: Int) = saveQueueState()
        override fun onPlaybackStateChanged(playbackState: Int) = saveQueueState()
    }

    override fun onCreate() {
        super.onCreate()
        player = ExoPlayer.Builder(this)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                true
            )
            .setHandleAudioBecomingNoisy(true)
            .build()

        // Give the audio effects a stable session ID, then attach only the effects Android exposes.
        val generatedSession = (getSystemService(Context.AUDIO_SERVICE) as AudioManager).generateAudioSessionId()
        if (generatedSession > 0) {
            player.setAudioSessionId(generatedSession)
            attachAudioEffects(generatedSession)
        }
        player.addListener(playerListener)
        audioPrefs.registerOnSharedPreferenceChangeListener(audioPrefsListener)
        applyAudioEffects()
        val playbackPrefs = getSharedPreferences("auralis_player_settings", Context.MODE_PRIVATE)
        player.playbackParameters = PlaybackParameters(playbackPrefs.getFloat("speed", 1f).coerceIn(.5f, 2f), 1f)
        player.volume = playbackPrefs.getFloat("volume", 1f).coerceIn(0f, 1f)
        restoreQueueState()
        mediaSession = MediaSession.Builder(this, player).build()
        handler.postDelayed(queueSnapshotTask, QUEUE_SAVE_INTERVAL_MS)
    }

    private fun attachAudioEffects(sessionId: Int) {
        runCatching { equalizer = Equalizer(0, sessionId) }
        runCatching { bassBoost = BassBoost(0, sessionId) }
        runCatching { virtualizer = Virtualizer(0, sessionId) }
    }

    private fun applyAudioEffects() {
        val prefs = audioPrefs
        runCatching {
            equalizer?.let { eq ->
                val range = eq.bandLevelRange
                val maxBands = minOf(eq.numberOfBands.toInt(), 5)
                for (index in 0 until maxBands) {
                    val db = prefs.getInt("eq_band_$index", 0).coerceIn(-12, 12)
                    val millibels = (db * 100).coerceIn(range[0].toInt(), range[1].toInt())
                    eq.setBandLevel(index.toShort(), millibels.toShort())
                }
                eq.enabled = prefs.getBoolean("eq_enabled", false)
            }
        }
        runCatching {
            bassBoost?.let { effect ->
                effect.setStrength(prefs.getInt("bass_strength", 0).coerceIn(0, 1000).toShort())
                effect.enabled = prefs.getBoolean("bass_enabled", false)
            }
        }
        runCatching {
            virtualizer?.let { effect ->
                effect.setStrength(prefs.getInt("spatial_strength", 0).coerceIn(0, 1000).toShort())
                effect.enabled = prefs.getBoolean("spatial_enabled", false)
            }
        }
    }

    private fun restoreQueueState() {
        val raw = queuePrefs.getString(KEY_QUEUE_JSON, null) ?: return
        runCatching {
            val stored = JSONArray(raw)
            val items = ArrayList<MediaItem>(stored.length().coerceAtMost(MAX_RESTORED_QUEUE))
            for (index in 0 until stored.length().coerceAtMost(MAX_RESTORED_QUEUE)) {
                val entry = stored.getJSONObject(index)
                val uri = entry.optString("uri")
                if (uri.isBlank()) continue
                val metadata = MediaMetadata.Builder()
                    .setTitle(entry.optString("title", "Unknown title"))
                    .setArtist(entry.optString("artist", "Unknown artist"))
                    .setAlbumTitle(entry.optString("album", "Unknown album"))
                    .apply { entry.optString("artworkUri").takeIf { it.isNotBlank() }?.let { setArtworkUri(Uri.parse(it)) } }
                    .build()
                items += MediaItem.Builder()
                    .setMediaId(entry.optString("mediaId", "restored-$index"))
                    .setUri(Uri.parse(uri))
                    .setMediaMetadata(metadata)
                    .build()
            }
            if (items.isNotEmpty()) {
                val startIndex = queuePrefs.getInt(KEY_CURRENT_INDEX, 0).coerceIn(0, items.lastIndex)
                val startPosition = queuePrefs.getLong(KEY_POSITION, 0L).coerceAtLeast(0L)
                player.shuffleModeEnabled = queuePrefs.getBoolean(KEY_SHUFFLE, false)
                player.repeatMode = queuePrefs.getInt(KEY_REPEAT, Player.REPEAT_MODE_OFF).coerceIn(Player.REPEAT_MODE_OFF, Player.REPEAT_MODE_ALL)
                player.setMediaItems(items, startIndex, startPosition)
                player.prepare()
                // Restore the paused queue; user intent should resume playback explicitly.
            }
        }
    }

    private fun saveQueueState() {
        if (!::player.isInitialized) return
        runCatching {
            val items = JSONArray()
            val count = player.mediaItemCount.coerceAtMost(MAX_RESTORED_QUEUE)
            for (index in 0 until count) {
                val item = player.getMediaItemAt(index)
                val metadata = item.mediaMetadata
                items.put(JSONObject().apply {
                    put("mediaId", item.mediaId)
                    put("uri", item.localConfiguration?.uri?.toString().orEmpty())
                    put("title", metadata.title?.toString().orEmpty())
                    put("artist", metadata.artist?.toString().orEmpty())
                    put("album", metadata.albumTitle?.toString().orEmpty())
                    put("artworkUri", metadata.artworkUri?.toString().orEmpty())
                })
            }
            queuePrefs.edit()
                .putString(KEY_QUEUE_JSON, items.toString())
                .putInt(KEY_CURRENT_INDEX, player.currentMediaItemIndex.coerceAtLeast(0))
                .putLong(KEY_POSITION, player.currentPosition.coerceAtLeast(0L))
                .putBoolean(KEY_SHUFFLE, player.shuffleModeEnabled)
                .putInt(KEY_REPEAT, player.repeatMode)
                .apply()
        }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onTaskRemoved(rootIntent: android.content.Intent?) {
        // Keep playback service semantics under Media3, but persist the state before the task goes away.
        saveQueueState()
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        handler.removeCallbacks(queueSnapshotTask)
        saveQueueState()
        player.removeListener(playerListener)
        audioPrefs.unregisterOnSharedPreferenceChangeListener(audioPrefsListener)
        runCatching { equalizer?.release() }
        runCatching { bassBoost?.release() }
        runCatching { virtualizer?.release() }
        mediaSession?.release()
        player.release()
        mediaSession = null
        super.onDestroy()
    }

    companion object {
        const val AUDIO_PREFS = "auralis_audio_effects"
        private const val QUEUE_PREFS = "auralis_playback_state"
        private const val KEY_QUEUE_JSON = "queue_json"
        private const val KEY_CURRENT_INDEX = "current_index"
        private const val KEY_POSITION = "position_ms"
        private const val KEY_SHUFFLE = "shuffle"
        private const val KEY_REPEAT = "repeat"
        private const val MAX_RESTORED_QUEUE = 500
        private const val QUEUE_SAVE_INTERVAL_MS = 5_000L
    }
}
