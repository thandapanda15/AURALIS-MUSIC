package com.thandapanda.auralis.providers

/**
 * Explicit registry for provider adapters. No adapter is registered as connected by default.
 * A later OAuth implementation should persist tokens in Android Keystore-backed storage.
 */
class ProviderRegistry {
    private val musicProviders = linkedMapOf<String, MusicProvider>()
    private val lyricsProviders = linkedMapOf<String, LyricsProvider>()

    fun register(provider: MusicProvider) { musicProviders[provider.providerId] = provider }
    fun register(provider: LyricsProvider) { lyricsProviders[provider.providerId] = provider }
    fun musicProvider(id: String): MusicProvider? = musicProviders[id]
    fun lyricsProvider(id: String): LyricsProvider? = lyricsProviders[id]
    fun availableMusicProviders(): List<MusicProvider> = musicProviders.values.toList()
    fun availableLyricsProviders(): List<LyricsProvider> = lyricsProviders.values.toList()
}
