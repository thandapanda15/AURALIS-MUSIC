package com.thandapanda.auralis.providers

import com.thandapanda.auralis.lyrics.LyricsResult

/** Pluggable lyrics source contract. The first-party LRCLIB adapter remains independent. */
interface LyricsProvider {
    val providerId: String
    val displayName: String
    suspend fun find(title: String, artist: String, album: String? = null, durationMs: Long? = null): LyricsResult?
}
