# Stadius

Android app (`se.stadius.app`) originally built 2021-2022 against a custom backend
("Skyloft") that went offline in 2026 when the company hosting it shut down. It's
being revived by replacing that backend with `YouTubeStadiusService`, which pulls
content straight from the YouTube Data API v3:

| Stadius concept | YouTube concept |
|---|---|
| Show    | Channel |
| Season  | Playlist |
| Episode | Video |

Playback reuses the app's existing YouTube player, so no player changes were needed.
See `app/src/main/java/se/stadius/app/service/YouTubeStadiusService.kt` for the
mapping and for which features (favorites, follows, editable playlists, releases,
tracks, books, recordings, spiritual sessions...) are stubbed out because they have
no equivalent on a read-only third-party video API.

Other video providers (Vimeo, Dailymotion, ...) could be added the same way by
implementing another `SuspendStadiusService` and swapping `createStadiusService()`
in `MainActivity.kt`.

## Local setup

Add to `local.properties` (not committed):

```properties
sdk.dir=/path/to/Android/sdk
youtube.api_key=YOUR_YOUTUBE_DATA_API_V3_KEY
# optional: comma-separated channel IDs to feature on the home screen
youtube.channel_ids=UCxxxxxxxxxxxxxxxxxxxxxx,UCyyyyyyyyyyyyyyyyyyyyyy
```

Get a key from the [Google Cloud Console](https://console.cloud.google.com/apis/credentials)
with the YouTube Data API v3 enabled. The free tier is 10,000 quota units/day, which
comfortably covers browsing and search for a personal app. Without a key the app
still builds and runs; it just can't load any content.

## CI/CD

- **`.github/workflows/android-ci.yml`** - unit tests, lint, and an unsigned debug
  build. Manual only (Actions tab -> Android CI -> Run workflow); it does not run
  automatically on push or PR. No secrets required.
- **`.github/workflows/android-release.yml`** - builds a signed release App Bundle
  and publishes it to Google Play, defaulting to the **Internal testing** track.
  Triggered by pushing a tag like `v2.1.0`, or manually via workflow_dispatch to
  pick a different track/release status.

Required repository secrets for the release workflow:

| Secret | Purpose |
|---|---|
| `ANDROID_KEYSTORE_PASSWORD` | Password for the keystore checked in at the repo root (`keystore`) |
| `ANDROID_KEY_ALIAS` | Alias of the signing key inside that keystore |
| `ANDROID_KEY_PASSWORD` | Password for that key |
| `PLAY_SERVICE_ACCOUNT_JSON` | JSON key of a Google Play Console service account with release access to this app |
| `YOUTUBE_API_KEY` | (optional) so the published build can load real content |

`versionCode` doesn't need to be bumped by hand: the release workflow computes one
from the date (plus the run number, to stay unique within a day) and passes it to
Gradle via `ANDROID_VERSION_CODE`, so Play never sees a repeat. Local/debug builds
keep using the `versionCode` hardcoded in `app/build.gradle`.
