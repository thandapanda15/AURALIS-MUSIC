# Provider and platform integration requirements

This document separates the integration architecture already present in Auralis from services that still need registration, implementation and device testing. A provider must remain visibly disconnected until its authorised connection flow completes.

## Music catalogues

| Integration | Required project setup | Important boundary |
|---|---|---|
| Spotify | Registered developer application, client ID, OAuth redirect URI, requested scopes, PKCE callback/token exchange and provider-specific API adapter | Playlist/library access and playback are different capabilities. Do not promise arbitrary Spotify stream extraction, caching or downloads. |
| Apple Music | MusicKit configuration, developer token signing, user authorisation and MusicKit adapter | Catalog access does not grant unrestricted audio-file access or export. |
| YouTube Music | A supported, authorised API/product integration and OAuth configuration where offered | Do not implement unofficial scraping or represent web video playback as a licensed music-streaming API. |
| Local files | Android MediaStore audio permission and device-indexed audio records | Current implementation scans indexed audio; it does not crawl arbitrary file trees. |

## Scrobbling and social presence

| Integration | Required project setup | Important boundary |
|---|---|---|
| Last.fm | API key, shared secret, registered callback/auth flow and authenticated session token | Scrobble only after the user enables it and playback meets the provider's rules. |
| Libre.fm | Supported endpoint configuration and user-authorised account session | Validate server compatibility and error handling before enabling. |
| Discord Rich Presence | A supported Discord-presence SDK/bridge, app configuration and user consent | A normal Android process cannot assume it can connect to a desktop local RPC socket. Show unavailable state unless a supported bridge is installed and paired. |

## Lyrics and metadata

- LRCLIB lookup is the current first-party lyrics adapter and uses HTTPS. It sends the selected track's title and artist only when lyrics are opened.
- More lyrics providers require adapter implementations, source attribution, rate limiting, error handling and provider-specific terms review.
- Metadata/artwork enrichment requires a provider adapter and cache policy. Do not overwrite local tags without an explicit user action.

## Cloud backup

| Provider | Required project setup |
|---|---|
| Dropbox | Registered OAuth application, redirect flow, scopes, refresh-token storage and upload/download adapter |
| OneDrive | Microsoft identity app registration, OAuth scopes and Graph API adapter |
| WebDAV | User-supplied server URL and account credentials; store secrets only in encrypted storage, support certificate validation and test server compatibility |

Backups should be explicit, versioned and encrypted. A restore must preview what it will replace. Do not upload the user's audio files by default; start with app metadata and playlists unless the user explicitly chooses otherwise and the provider permits it.

## Device and vehicle integrations

- **Bluetooth/USB:** use Android audio routing APIs and query actual device/effect capabilities. Do not display codec/sample-rate claims that the active route does not report.
- **Chromecast:** register a Cast application and use the official Cast SDK; receiving devices must be discoverable and compatible.
- **DLNA:** implement discovery, renderer selection and transport control with local-network permission/error states.
- **Android Auto:** implement a `MediaLibraryService`/supported car media browsing flow with driver-safe actions and test on the Android Auto host.
- **Android TV:** add a remote-focus navigation layout, large focus targets and real TV/emulator testing.

## Extension and update security

An extension browser needs a package manifest, app/SDK compatibility declaration, explicit capability permissions, publisher identity, package signature verification, update verification and safe uninstall/rollback. Do not load arbitrary scripts or native libraries from untrusted sources.

An in-app updater needs a trusted release endpoint, signed artifact verification and clear installation consent. The current GitHub Actions workflow only builds a debug artifact; it is not an in-app updater or a signed production release.

## Credentials and secrets

- Never commit API secrets, private signing keys or user tokens into source control.
- Provider-specific OAuth code must validate the `state` value and use PKCE where supported.
- Access/refresh tokens must be encrypted at rest; `TokenVault` provides an Android Keystore AES-GCM storage primitive, but provider-specific token lifecycle/refresh logic is not yet connected.
- Store non-secret public client identifiers in build configuration only when the provider's platform model permits it; keep private secrets on a trusted backend when required.
