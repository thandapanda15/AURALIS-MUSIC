# Implementation status — 0.5.0

| Area from product brief | Status | Current implementation / limitation |
|---|---|---|
| Original identity and visual language | Partial | Original Auralis branding, vector icon, dark graphite, gradient/glass-inspired Compose surfaces, dynamic artwork tint and five accent colours. True backdrop blur and a full font/artwork system are not finished. |
| Navigation | Implemented in source | Home, Explore, Search, Library, Profile; mini-player and player sheets. |
| Onboarding | Partial | Three-step welcome, local display name, accent preference and permission rationales. No image/profile import or multi-profile management. |
| Home | Partial | Local collection hero, recently added tracks, scan states and quick actions. No fabricated recommendations or streaming charts. |
| Explore | Partial | Mood/genre discovery shell and local search entry. No online trend catalogue or genre provider data. |
| Search | Partial | Local songs, artist groups and album groups. Recent searches are locally persisted, individually removable and clearable. No online providers, debounced provider search or paginated remote results. |
| Playback engine | Implemented in source | Media3/ExoPlayer, MediaSessionService, audio focus and noisy-output handling. Needs Android device/OEM testing. |
| Full player / mini-player | Partial | Artwork-tinted surfaces, transport, seek, volume, repeat, shuffle and current-track like action. No device route picker or technical stream-format panel. |
| Queue | Partial | View, seek to item, move up/down, remove, clear, save queue as playlist and service snapshot restore. No full previous-history queue or cross-device sync. |
| Local music scan | Partial | MediaStore indexed-audio scan, metadata and album-art URI. Does not crawl arbitrary folder trees or edit source-file tags. |
| Library | Partial | Songs, artists, albums, liked and playlists; smart Recently added / Recently played / Most played collections; song list/grid toggle and sort modes. No complete genre metadata or batch selection UI. |
| Playlists | Partial | Create, rename, delete, add/remove, reorder, JSON export/import and queue save. Export transfers metadata, not audio. |
| Lyrics | Partial | LRCLIB timed/plain lookup, line highlighting, auto-scroll and temporary manual offset. No translation, multiple provider selection or persistent offsets. |
| Downloads/offline | Partial | Device-local tracks are available offline. No provider stream caching or DRM-managed download support. |
| Audio Lab | Partial | Android Equalizer, BassBoost and Virtualizer effects where available, with persisted controls and Flat/Bass/Vocal/Acoustic/Treble EQ presets. No custom DSP chain, reverb, crossfade or spectrum analyser. |
| Statistics/recap | Partial | Actual play events (recorded on playback start), accumulated listening time, top local tracks/artists and recent activity. No story-style recap/export cards yet. |
| Integrations | Architecture only | Provider contracts, registry, OAuth PKCE primitives, Keystore token vault and disconnected status UI. Spotify/Apple/YouTube Music/Last.fm/Libre.fm/Discord are not connected. |
| Cloud backup | Not implemented | Dropbox/OneDrive/WebDAV authorization, scheduler and restore remain future work. |
| Device connectivity | Not implemented | Bluetooth/USB output discovery, Chromecast and DLNA not implemented. |
| Android Auto / TV | Not implemented | Needs dedicated MediaLibraryService/car and TV UI work plus device testing. |
| Customisation | Partial | Accent palette with live preview/reset, glass intensity, border visibility and reduced-motion preferences. No full player-layout editor, custom fonts or gesture editor. |
| Modules/extensions | Architecture only | Typed provider interfaces and registry. No signed package browser, installer, permission model or untrusted code execution. |
| Settings | Partial | Searchable playback settings, speed, shuffle, repeat and sleep timer; Audio Lab/appearance/privacy are separate pages. Many settings categories are future work. |
| Update system | Not implemented | GitHub Actions debug artifact workflow exists; no in-app update client or signature verification flow. |
| Privacy/security | Partial | Local-first playback, permission rationales, HTTPS lyrics lookup, PKCE helper and Keystore token vault. Full security review and provider OAuth flows pending. |
| Performance/accessibility | Partial | Sampled album-art decoding with an in-memory LRU cache, reduced-motion toggle and Compose lazy lists/grid. No full memory/profile/accessibility audit. |
| Testing/build | Not verified | Wrapper distribution cannot be fetched from this environment and Android SDK is absent. No APK build or physical-device QA completed here. |

## Verification attempted

`./gradlew --no-daemon :app:assembleDebug --offline` was attempted. The wrapper tried to fetch Gradle 8.9 from `services.gradle.org` and failed with `UnknownHostException`. No Android SDK is installed in the workspace. A full Android compile, Room KSP validation, emulator test and physical-device test remain mandatory.

## Release gate

Do not label this archive production-ready until the Android build succeeds, Room schema/migrations validate, background playback and media controls are tested on target devices, permissions are checked across supported Android versions, and integration-specific legal/credential flows are independently reviewed.
