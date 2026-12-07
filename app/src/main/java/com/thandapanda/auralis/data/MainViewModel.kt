package com.thandapanda.auralis.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = MusicRepository(application)
    private val historyEventIdsByMediaId = mutableMapOf<Long, Long>()

    private val _tracks = MutableStateFlow<List<TrackEntity>>(emptyList())
    val tracks: StateFlow<List<TrackEntity>> = _tracks.asStateFlow()

    private val _liked = MutableStateFlow<List<TrackEntity>>(emptyList())
    val liked: StateFlow<List<TrackEntity>> = _liked.asStateFlow()

    private val _playlists = MutableStateFlow<List<PlaylistEntity>>(emptyList())
    private val _history = MutableStateFlow<List<ListenHistoryEntity>>(emptyList())
    val history: StateFlow<List<ListenHistoryEntity>> = _history.asStateFlow()
    private val _playCount = MutableStateFlow(0)
    val playCount: StateFlow<Int> = _playCount.asStateFlow()
    val playlists: StateFlow<List<PlaylistEntity>> = _playlists.asStateFlow()

    private val _scanMessage = MutableStateFlow<String?>(null)
    val scanMessage: StateFlow<String?> = _scanMessage.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    init {
        viewModelScope.launch { repository.observeTracks().collect { _tracks.value = it } }
        viewModelScope.launch { repository.observeLiked().collect { _liked.value = it } }
        viewModelScope.launch { repository.observePlaylists().collect { _playlists.value = it } }
        viewModelScope.launch { repository.observeHistory().collect { _history.value = it } }
        viewModelScope.launch { repository.observePlayCount().collect { _playCount.value = it } }
    }

    fun scanLocalMusic() {
        if (_isScanning.value) return
        viewModelScope.launch {
            _isScanning.value = true
            _scanMessage.value = null
            try {
                val count = repository.scanLocalAudio()
                _scanMessage.value = if (count == 0) {
                    "No local audio found. Add music to your device and scan again."
                } else {
                    "Library refreshed · $count audio tracks found"
                }
            } catch (error: SecurityException) {
                _scanMessage.value = "Audio permission was not granted. You can allow it in app settings."
            } catch (error: Exception) {
                _scanMessage.value = "Could not scan music: ${error.localizedMessage ?: "unknown error"}"
            } finally {
                _isScanning.value = false
            }
        }
    }

    fun toggleLike(track: TrackEntity) = viewModelScope.launch { repository.toggleLike(track) }

    fun createPlaylist(name: String) = viewModelScope.launch {
        if (name.isNotBlank()) repository.createPlaylist(name)
    }

    fun createPlaylistWithTracks(name: String, tracks: List<TrackEntity>) = viewModelScope.launch {
        if (name.isNotBlank()) repository.createPlaylistWithTracks(name, tracks)
    }

    fun deletePlaylist(id: Long) = viewModelScope.launch { repository.deletePlaylist(id) }

    fun renamePlaylist(id: Long, name: String) = viewModelScope.launch { repository.renamePlaylist(id, name) }

    fun removeFromPlaylist(playlistId: Long, trackId: Long) = viewModelScope.launch { repository.removeFromPlaylist(playlistId, trackId) }

    fun movePlaylistTrack(playlistId: Long, trackId: Long, direction: Int) = viewModelScope.launch {
        repository.movePlaylistTrack(playlistId, trackId, direction)
    }

    fun recordPlayed(mediaId: Long) = viewModelScope.launch {
        repository.recordPlayed(mediaId)?.let { eventId -> historyEventIdsByMediaId[mediaId] = eventId }
    }

    fun addListenedTime(mediaId: Long, deltaMs: Long) = viewModelScope.launch {
        historyEventIdsByMediaId[mediaId]?.let { eventId -> repository.addListenedTime(eventId, deltaMs) }
    }

    fun clearHistory() = viewModelScope.launch { repository.clearHistory() }

    fun addToPlaylist(playlistId: Long, track: TrackEntity) = viewModelScope.launch {
        repository.addToPlaylist(playlistId, track)
    }

    fun playlistTracks(id: Long) = repository.observePlaylistTracks(id)

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
                return MainViewModel(application) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
