# Auralis for Android

Auralis is an original, local-first Android music player with a cinematic graphite interface, artwork-aware colour accents and a modular provider architecture. It is an independent implementation inspired by the *feature categories* of the supplied Mochy Music reference archive. It does not reuse Mochy's name, logo, proprietary artwork or source implementation.

## Project version

**0.5.0 · Development build · APK not verified in this workspace**

## Product direction

Auralis is designed to combine a premium local music player, personal music library and extensible audio workspace. It does not pretend to be a licensed all-catalogue streaming service. A provider is considered available only after its own authorised implementation, credentials and user consent are in place.

## Included in this source release

### App experience and visual system

- Original Auralis wordmark/vector launcher artwork and dark-first graphite palette.
- Compose screens for Home, Explore, Search, Library and Profile.
- Translucent gradient surfaces, rounded layered panels, artwork-tinted player surfaces and a floating mini-player.
- Five accent palettes, live customisation preview, glass-intensity and border-visibility preferences, reduced-motion preference and reset-to-defaults action.
- Refined display typography, layered ambient backgrounds, artwork-aware colours and animated mini-player entry/exit.
- Three-step first-run setup with optional local display name and accent selection.
- Permission explanations before notification and local-audio permission requests.
- Local profile editing; no account is required for local playback.

### Local music and collection management

- MediaStore-based scan of Android's indexed audio collection.
- Metadata fields for title, artist, album, duration, date added, media URI and album-art URI.
- Room persistence for tracks, liked state, playlists, playlist membership and listen history.
- Local search for tracks, artists and albums, with a persistent recent-search list and clear-history action.
- Smart library collections for recently added, recently played and most played tracks, computed from the local index and real listening events.
- Library groupings for songs, artists, albums, liked tracks and playlists.
- Song library list/grid modes and sorting by name, date added, artist and album.
- Playlist creation, rename, delete, add/remove tracks and ordered track movement.
- Playlist JSON export/import. Import matches exported entries to tracks already scanned on the device; it does not transfer the audio files.
- Queue-to-playlist saving for local tracks.

### Playback and lyrics

- Media3 / ExoPlayer with a `MediaSessionService` for background playback and OS media controls.
- Play, pause, previous, next, seek, shuffle, repeat off/all/one, playback speed and volume controls.
- Current-track favourite action from the full player.
- Queue inspection, reorder, remove and clear actions.
- Queue/current-item/position/repeat/shuffle snapshot persisted locally and restored paused when the service is recreated.
- Audio focus handling and pause-on-noisy-output handling for headphone removal.
- LRCLIB synced/plain lyrics lookup, line highlighting/auto-scroll and manual timing offset.

### Audio and insights

- Android audio-session attachment for system Equalizer, BassBoost and Virtualizer effects when the device exposes them.
- Five-band EQ controls, Flat/Bass/Vocal/Acoustic/Treble presets and saved effect settings.
- Actual play-event history and accumulated listening time, recorded only when a track begins playing; no sample statistics are inserted.
- Listening insights for most played local tracks/artists and recent activity.
- Sleep timer with 15/30/45/60 minute presets and a separate cancel action.

### Extension and security foundation

- Music-provider and lyrics-provider interfaces plus an explicit provider registry.
- OAuth PKCE state/verifier/challenge generator.
- Android Keystore-backed AES-GCM token vault for future authorised OAuth connections.
- Integration directory with disconnected/not-configured states rather than pretend-connected services.

## Not included / still requires implementation

This is a substantial development build, not a finished production streaming ecosystem. The following need more code, provider approval/credentials, device-specific work or external services:

- Actual Spotify, Apple Music, YouTube Music or other catalogue/playback integrations.
- Complete OAuth authorization/redirect handlers, provider account management and playlist synchronisation.
- Last.fm / Libre.fm scrobbling and Discord Rich Presence bridge.
- Dropbox, OneDrive and WebDAV backup/restore/scheduling.
- Remote downloads, provider cache and DRM-managed offline playback.
- Lyrics translation, multiple live lyrics providers and persistent per-track sync offsets.
- True crossfade/beat matching, custom DSP chains, reverb, stereo widening and spectrum analysis.
- Audio codec/bitrate/sample-rate display and reliable Bluetooth codec discovery.
- Chromecast, DLNA, Android Auto and Android TV interfaces.
- Signed extension distribution/installation, in-app update delivery and release signing.
- Full accessibility audit, automated UI/instrumentation suite and real-device QA.

See [`docs/IMPLEMENTATION_STATUS.md`](docs/IMPLEMENTATION_STATUS.md) for the per-area status and [`docs/PROVIDER_REQUIREMENTS.md`](docs/PROVIDER_REQUIREMENTS.md) for the exact setup and security boundaries of external integrations.

## Build requirements

- Android Studio with Android SDK Platform 35 and Build Tools 35.0.0.
- JDK 17.
- Gradle wrapper: Gradle 8.9.
- Internet access for the first Gradle sync to obtain Gradle and Maven dependencies.

Open the `auralis` folder in Android Studio and sync Gradle. To build a debug APK:

```bash
./gradlew --no-daemon :app:assembleDebug
```

Expected APK path:

```text
app/build/outputs/apk/debug/app-debug.apk
```

A GitHub Actions workflow is included at `.github/workflows/android.yml`; pushing the project to GitHub and running the workflow builds and uploads the debug APK artifact.

## First run

1. Complete the welcome, optional local profile and accent steps.
2. Open **Home** or **Library** and choose **Scan my music** / **Rescan**.
3. Read the permission explanation and grant audio access if you want to index music.
4. Select a track to begin playback. The mini-player opens the full player; the queue and lyrics are available from the player.
5. Open **Profile** for Audio Lab, playback settings, listening insights, integrations, offline/storage, customisation and privacy information.

Auralis indexes audio exposed by Android MediaStore; it does not crawl arbitrary folders or upload local audio. A scanned track is a reference to an existing file, not a downloaded copy.

## Privacy and network use

- Local playback does not require registration.
- Audio permission is used to read the device's indexed audio catalogue.
- Opening Lyrics sends the current title and artist to LRCLIB over HTTPS.
- OAuth token storage is implemented as a Keystore-backed component but no third-party account is connected by default.
- No third-party passwords or private API keys are embedded.
- Automatic Android application backup is disabled in this development build; future user-controlled cloud backup should use an explicit encrypted export/restore flow.

## Important verification note

The container used to prepare this source archive has no installed Android SDK and cannot resolve `services.gradle.org`. The Gradle wrapper therefore could not download Gradle 8.9 and an APK compilation could not be completed here. The code and workflow are packaged, but a successful Android build and physical-device playback test are still required before release.
