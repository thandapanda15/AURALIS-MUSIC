package com.thandapanda.auralis.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [TrackEntity::class, PlaylistEntity::class, PlaylistTrackCrossRef::class, ListenHistoryEntity::class],
    version = 3,
    exportSchema = true
)
abstract class AuralisDatabase : RoomDatabase() {
    abstract fun trackDao(): TrackDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun historyDao(): ListenHistoryDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS listen_history (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, mediaId INTEGER NOT NULL, title TEXT NOT NULL, artist TEXT NOT NULL, album TEXT NOT NULL, durationMs INTEGER NOT NULL, playedAt INTEGER NOT NULL)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_listen_history_playedAt ON listen_history(playedAt)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_listen_history_mediaId ON listen_history(mediaId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_playlists_createdAt ON playlists(createdAt)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_playlist_tracks_playlistId_position ON playlist_tracks(playlistId, position)")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE listen_history ADD COLUMN listenedMs INTEGER NOT NULL DEFAULT 0")
            }
        }

        @Volatile private var instance: AuralisDatabase? = null

        fun get(context: Context): AuralisDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                AuralisDatabase::class.java,
                "auralis.db"
            ).addMigrations(MIGRATION_1_2, MIGRATION_2_3).build().also { instance = it }
        }
    }
}
