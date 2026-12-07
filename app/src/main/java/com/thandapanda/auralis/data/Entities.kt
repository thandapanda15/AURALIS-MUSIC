package com.thandapanda.auralis.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "tracks", indices = [Index(value = ["mediaId"], unique = true)])
data class TrackEntity(
    @PrimaryKey val mediaId: Long,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val uri: String,
    val artworkUri: String?,
    val dateAdded: Long,
    val isLiked: Boolean = false
)

@Entity(tableName = "playlists", indices = [Index("createdAt")])
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "playlist_tracks",
    primaryKeys = ["playlistId", "trackId"],
    indices = [Index("trackId"), Index(value = ["playlistId", "position"])]
)
data class PlaylistTrackCrossRef(
    val playlistId: Long,
    val trackId: Long,
    val position: Int
)

/** One event is recorded when a track becomes the active item, not on every UI refresh. */
@Entity(tableName = "listen_history", indices = [Index("playedAt"), Index("mediaId")])
data class ListenHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mediaId: Long,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val playedAt: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "0") val listenedMs: Long = 0L
)
