# Auralis architecture

## Module map

```text
:app
 ├── ui/
 │    ├── AuralisApp.kt       Compose navigation, onboarding, smart library, player, queue, lyrics
 │    ├── FeatureScreens.kt   Settings, Audio Lab, stats, customisation, integration states
 │    └── Theme.kt            Dynamic accent, glass intensity, typography and reduced-motion preferences
 ├── data/
 │    ├── Entities.kt         Tracks, playlists, playlist membership, listening events
 │    ├── Daos.kt             Room queries and mutations
 │    ├── AuralisDatabase.kt  Versioned schema and migrations
 │    ├── MusicRepository.kt  MediaStore scan and local persistence operations
 │    └── MainViewModel.kt    UI state and app actions
 ├── playback/
 │    ├── PlaybackService.kt  ExoPlayer, MediaSession, audio effects, queue snapshot
 │    └── PlaybackConnection.kt
 ├── lyrics/
 │    └── LyricsRepository.kt LRCLIB HTTPS client and LRC parser
 ├── providers/
 │    ├── MusicProvider.kt   Provider-neutral catalogue models and interface
 │    ├── LyricsProvider.kt  Provider-neutral lyrics contract
 │    ├── ProviderRegistry.kt Explicit adapter registration
 │    └── OAuthPkce.kt       OAuth 2.0 PKCE primitives
 └── security/
      └── TokenVault.kt      Android Keystore-backed token encryption
```

## UI and artwork performance

Album artwork is decoded at bounded sample sizes on IO dispatchers and retained in a size-limited in-memory LRU cache, using separate small and large decode keys so the tint sampler does not reduce full player artwork resolution. Recent searches are stored locally as a small bounded preference list.

## Data flow

```text
Compose UI
  └── MainViewModel
       └── MusicRepository
            ├── Android MediaStore (indexed local audio)
            └── Room
                ├── tracks
                ├── playlists
                ├── playlist_tracks
                └── listen_history

Player UI ── PlaybackConnection ── MediaController
                                      │
                                      ▼
                               PlaybackService
                                      ├── ExoPlayer
                                      ├── MediaSession
                                      ├── Android audio session effects
                                      └── SharedPreferences queue snapshot

Lyrics UI ── LyricsRepository ── LRCLIB HTTPS

Future catalogue adapters ── MusicProvider / ProviderRegistry
Future credentials ── OAuthPkce ── TokenVault
```

## Persistence model

- `TrackEntity`: MediaStore ID, title, artist, album, duration, content URI, album-art URI, date added and liked state. Smart collections are derived from the persisted track index and listen-history events rather than storing duplicate playlist rows.
- `PlaylistEntity`: local playlist name and creation timestamp.
- `PlaylistTrackCrossRef`: playlist membership and a persistent ordering position.
- `ListenHistoryEntity`: one play event per activated queue item, plus accumulated listening milliseconds.

Playlist movement is performed in a Room transaction by swapping the two position values. A playlist export contains metadata and local media IDs; import matches by media ID first and by title/artist/album signature second. Audio bytes are not copied or exported.

## Playback model

`PlaybackService` owns the ExoPlayer instance and MediaSession. `PlaybackConnection` binds a MediaController for UI control. The service saves a bounded queue snapshot, selected index, playback position, shuffle state and repeat state every five seconds and on relevant player events. When restored after service recreation, the queue is prepared in a paused state so it does not unexpectedly start audio by itself.

Audio focus is handled through Media3 audio attributes. `setHandleAudioBecomingNoisy(true)` pauses when the audio route becomes noisy. Android Equalizer, BassBoost and Virtualizer effects are attached to a generated audio-session ID; the device may not expose all effects, and the UI explicitly treats this as device-dependent.

## Provider/security boundaries

A `MusicProvider` adapter represents authorised search/catalogue operations; it does not imply permission to stream, cache or download any item. Those capabilities must be declared per provider and follow its terms. `OAuthPkce` generates PKCE state/verifier/challenge values. `TokenVault` encrypts token strings using AES-GCM with a key held by Android Keystore. Provider-specific authorization pages, redirect handlers, token refresh and scope consent remain future work.

Lyrics currently use a public LRCLIB lookup. The title and artist are sent over HTTPS when the user opens the lyrics view.
