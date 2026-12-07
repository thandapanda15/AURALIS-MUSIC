package com.thandapanda.auralis.providers

/**
 * Contract for an authorised music catalogue adapter. Provider implementations must respect
 * playback, caching, download and account restrictions defined by their respective services.
 */
interface MusicProvider {
    val providerId: String
    val displayName: String
    suspend fun search(query: String, page: Int = 0, pageSize: Int = 30): ProviderPage
    suspend fun getAlbum(providerAlbumId: String): ProviderAlbum?
    suspend fun getArtist(providerArtistId: String): ProviderArtist?
}

data class ProviderTrack(
    val providerId: String,
    val providerTrackId: String,
    val title: String,
    val artist: String,
    val album: String?,
    val artworkUrl: String?,
    val durationMs: Long?,
    val playable: Boolean
)

data class ProviderAlbum(
    val providerId: String,
    val providerAlbumId: String,
    val title: String,
    val artist: String,
    val artworkUrl: String?,
    val releaseDate: String?,
    val trackCount: Int?
)

data class ProviderArtist(
    val providerId: String,
    val providerArtistId: String,
    val name: String,
    val artworkUrl: String?,
    val description: String?
)

data class ProviderPage(
    val tracks: List<ProviderTrack>,
    val albums: List<ProviderAlbum> = emptyList(),
    val artists: List<ProviderArtist> = emptyList(),
    val nextPage: Int? = null
)

enum class ProviderConnectionState {
    NOT_CONFIGURED,
    DISCONNECTED,
    AUTHORIZING,
    CONNECTED,
    EXPIRED,
    ERROR
}

/** Optional features are advertised by capability instead of being assumed available. */
data class ProviderCapabilities(
    val streaming: Boolean = false,
    val playlistImport: Boolean = false,
    val playlistExport: Boolean = false,
    val offlinePlayback: Boolean = false,
    val downloads: Boolean = false,
    val lyrics: Boolean = false,
    val scrobbling: Boolean = false
)
