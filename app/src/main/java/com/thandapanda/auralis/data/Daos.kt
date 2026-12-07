package com.thandapanda.auralis.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackDao {
    @Query("SELECT * FROM tracks ORDER BY title COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<TrackEntity>>

    @Query("SELECT * FROM tracks WHERE isLiked = 1 ORDER BY title COLLATE NOCASE ASC")
    fun observeLiked(): Flow<List<TrackEntity>>

    @Query("SELECT * FROM tracks")
    suspend fun getAllOnce(): List<TrackEntity>

    @Query("SELECT * FROM tracks WHERE mediaId = :id LIMIT 1")
    suspend fun getById(id: Long): TrackEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(tracks: List<TrackEntity>)

    @Query("UPDATE tracks SET isLiked = :liked WHERE mediaId = :trackId")
    suspend fun setLiked(trackId: Long, liked: Boolean)

    @Query("SELECT COUNT(*) FROM tracks")
    suspend fun count(): Int

    @Query("SELECT COUNT(*) FROM tracks WHERE isLiked = 1")
    suspend fun likedCount(): Int
}

@Dao
interface PlaylistDao {
    @Query("SELECT * FROM playlists ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<PlaylistEntity>>

    @Insert
    suspend fun create(playlist: PlaylistEntity): Long

    @Query("UPDATE playlists SET name = :name WHERE id = :playlistId")
    suspend fun rename(playlistId: Long, name: String)

    @Query("DELETE FROM playlist_tracks WHERE playlistId = :playlistId")
    suspend fun clearMembership(playlistId: Long)

    @Query("DELETE FROM playlist_tracks WHERE playlistId = :playlistId AND trackId = :trackId")
    suspend fun removeTrack(playlistId: Long, trackId: Long)

    @Query("SELECT * FROM playlist_tracks WHERE playlistId = :playlistId ORDER BY position ASC")
    suspend fun getMembership(playlistId: Long): List<PlaylistTrackCrossRef>

    @Query("UPDATE playlist_tracks SET position = :position WHERE playlistId = :playlistId AND trackId = :trackId")
    suspend fun setPosition(playlistId: Long, trackId: Long, position: Int)

    @Query("DELETE FROM playlists WHERE id = :playlistId")
    suspend fun delete(playlistId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addTracks(items: List<PlaylistTrackCrossRef>)

    @Query("SELECT tracks.* FROM tracks INNER JOIN playlist_tracks ON tracks.mediaId = playlist_tracks.trackId WHERE playlist_tracks.playlistId = :playlistId ORDER BY playlist_tracks.position ASC")
    fun observeTracks(playlistId: Long): Flow<List<TrackEntity>>

    @Query("SELECT COALESCE(MAX(position), -1) + 1 FROM playlist_tracks WHERE playlistId = :playlistId")
    suspend fun nextPosition(playlistId: Long): Int
}

@Dao
interface ListenHistoryDao {
    @Insert
    suspend fun insert(event: ListenHistoryEntity): Long

    @Query("UPDATE listen_history SET listenedMs = listenedMs + :deltaMs WHERE id = :eventId")
    suspend fun addListenedTime(eventId: Long, deltaMs: Long)

    @Query("SELECT * FROM listen_history ORDER BY playedAt DESC")
    fun observeAll(): Flow<List<ListenHistoryEntity>>

    @Query("SELECT COUNT(*) FROM listen_history")
    fun observePlayCount(): Flow<Int>

    @Query("SELECT * FROM listen_history ORDER BY playedAt DESC")
    suspend fun getAllOnce(): List<ListenHistoryEntity>

    @Query("DELETE FROM listen_history")
    suspend fun clear()
}
