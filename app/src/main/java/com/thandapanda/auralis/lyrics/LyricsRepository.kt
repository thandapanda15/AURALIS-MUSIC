package com.thandapanda.auralis.lyrics

import com.thandapanda.auralis.providers.LyricsProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class LyricLine(val timeMs: Long, val text: String)
data class LyricsResult(val synced: List<LyricLine>, val plain: String?)

class LyricsRepository : LyricsProvider {
    override val providerId: String = "lrclib"
    override val displayName: String = "LRCLIB"

    override suspend fun find(title: String, artist: String, album: String?, durationMs: Long?): LyricsResult? =
        findLyrics(title, artist)

    suspend fun findLyrics(title: String, artist: String): LyricsResult? = withContext(Dispatchers.IO) {
        val encodedTitle = URLEncoder.encode(title, Charsets.UTF_8.name())
        val encodedArtist = URLEncoder.encode(artist, Charsets.UTF_8.name())
        val endpoint = "https://lrclib.net/api/get?track_name=$encodedTitle&artist_name=$encodedArtist"
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 7000
            readTimeout = 7000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "AuralisAndroid/0.1")
        }
        try {
            if (connection.responseCode !in 200..299) return@withContext null
            val payload = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(payload)
            val syncedText = json.optString("syncedLyrics").takeIf { it.isNotBlank() && it != "null" }
            val plainText = json.optString("plainLyrics").takeIf { it.isNotBlank() && it != "null" }
            val lines = syncedText?.let(::parseLrc).orEmpty()
            if (lines.isEmpty() && plainText == null) null else LyricsResult(lines, plainText)
        } finally {
            connection.disconnect()
        }
    }

    private fun parseLrc(source: String): List<LyricLine> {
        val timestamp = Regex("\\[(\\d{1,2}):(\\d{2})(?:[.:](\\d{2,3}))?\\]")
        return source.lineSequence().flatMap { line ->
            val matches = timestamp.findAll(line).toList()
            val text = timestamp.replace(line, "").trim()
            matches.map { match ->
                val minutes = match.groupValues[1].toLongOrNull() ?: 0L
                val seconds = match.groupValues[2].toLongOrNull() ?: 0L
                val fractionRaw = match.groupValues[3]
                val fraction = when (fractionRaw.length) {
                    2 -> (fractionRaw.toLongOrNull() ?: 0L) * 10L
                    3 -> fractionRaw.toLongOrNull() ?: 0L
                    else -> 0L
                }
                LyricLine((minutes * 60_000L) + (seconds * 1_000L) + fraction, text)
            }
        }.sortedBy { it.timeMs }.toList()
    }
}
