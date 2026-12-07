package com.thandapanda.auralis.data

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import androidx.room.withTransaction

class MusicRepository(context: Context) {
    private val appContext = context.applicationContext
    private val db = AuralisDatabase.get(appContext)
    private val tracksDao = db.trackDao()
    private val playlistsDao = db.playlistDao()
    private val historyDao = db.historyDao()

    fun observeTracks(): Flow<List<TrackEntity>> = tracksDao.observeAll()
    fun observeLiked(): Flow<List<TrackEntity>> = tracksDao.observeLiked()
    fun observePlaylists(): Flow<List<PlaylistEntity>> = playlistsDao.observeAll()
    fun observeHistory(): Flow<List<ListenHistoryEntity>> = historyDao.observeAll()
    fun observePlayCount(): Flow<Int> = historyDao.observePlayCount()
    fun observePlaylistTracks(id: Long): Flow<List<TrackEntity>> = playlistsDao.observeTracks(id)

    suspend fun toggleLike(track: TrackEntity) = tracksDao.setLiked(track.mediaId, !track.isLiked)

    suspend fun createPlaylist(name: String): Long = playlistsDao.create(PlaylistEntity(name = name.trim()))

    suspend fun createPlaylistWithTracks(name: String, tracks: List<TrackEntity>): Long {
        val playlistId = playlistsDao.create(PlaylistEntity(name = name.trim()))
        if (tracks.isNotEmpty()) {
            playlistsDao.addTracks(tracks.distinctBy { it.mediaId }.mapIndexed { index, track ->
                PlaylistTrackCrossRef(playlistId, track.mediaId, index)
            })
        }
        return playlistId
    }

    suspend fun renamePlaylist(id: Long, name: String) { if (name.isNotBlank()) playlistsDao.rename(id, name.trim()) }

    suspend fun removeFromPlaylist(playlistId: Long, trackId: Long) = playlistsDao.removeTrack(playlistId, trackId)

    suspend fun movePlaylistTrack(playlistId: Long, trackId: Long, direction: Int) = db.withTransaction {
        val ordered = playlistsDao.getMembership(playlistId)
        val currentIndex = ordered.indexOfFirst { it.trackId == trackId }
        val targetIndex = currentIndex + direction.coerceIn(-1, 1)
        if (currentIndex < 0 || targetIndex !in ordered.indices) return@withTransaction
        val current = ordered[currentIndex]
        val target = ordered[targetIndex]
        playlistsDao.setPosition(playlistId, current.trackId, target.position)
        playlistsDao.setPosition(playlistId, target.trackId, current.position)
    }

    suspend fun recordPlayed(mediaId: Long): Long? {
        val track = tracksDao.getById(mediaId) ?: return null
        return historyDao.insert(ListenHistoryEntity(mediaId = track.mediaId, title = track.title, artist = track.artist, album = track.album, durationMs = track.durationMs))
    }

    suspend fun addListenedTime(eventId: Long, deltaMs: Long) {
        if (deltaMs > 0L) historyDao.addListenedTime(eventId, deltaMs.coerceAtMost(20_000L))
    }

    suspend fun clearHistory() = historyDao.clear()

    suspend fun deletePlaylist(id: Long) {
        playlistsDao.clearMembership(id)
        playlistsDao.delete(id)
    }

    suspend fun addToPlaylist(playlistId: Long, track: TrackEntity) {
        val nextPosition = playlistsDao.nextPosition(playlistId)
        playlistsDao.addTracks(listOf(PlaylistTrackCrossRef(playlistId, track.mediaId, nextPosition)))
    }

    suspend fun scanLocalAudio(): Int = withContext(Dispatchers.IO) {
        val resolver = appContext.contentResolver
        val collection = if (android.os.Build.VERSION.SDK_INT >= 29) {
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        }
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DATE_ADDED,
            MediaStore.Audio.Media.IS_MUSIC
        )
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        val selectionArgs: Array<String>? = null
        val sortOrder = "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"
        val discovered = mutableListOf<TrackEntity>()

        resolver.query(collection, projection, selection, selectionArgs, sortOrder)?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val albumIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val dateAddedCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val albumId = cursor.getLong(albumIdCol)
                val audioUri = ContentUris.withAppendedId(collection, id)
                val artUri = ContentUris.withAppendedId(
                    android.net.Uri.parse("content://media/external/audio/albumart"), albumId
                )
                discovered += TrackEntity(
                    mediaId = id,
                    title = cursor.getString(titleCol)?.takeIf { it.isNotBlank() } ?: "Unknown title",
                    artist = cursor.getString(artistCol)?.takeIf { it.isNotBlank() } ?: "Unknown artist",
                    album = cursor.getString(albumCol)?.takeIf { it.isNotBlank() } ?: "Unknown album",
                    durationMs = cursor.getLong(durationCol),
                    uri = audioUri.toString(),
                    artworkUri = artUri.toString(),
                    dateAdded = cursor.getLong(dateAddedCol)
                )
            }
        }
        if (discovered.isNotEmpty()) {
            val previousLikes = tracksDao.getAllOnce().associate { it.mediaId to it.isLiked }
            tracksDao.upsertAll(discovered.map { it.copy(isLiked = previousLikes[it.mediaId] ?: false) })
        }
        discovered.size
    }

    suspend fun trackCount(): Int = tracksDao.count()
    suspend fun likedCount(): Int = tracksDao.likedCount()
}
