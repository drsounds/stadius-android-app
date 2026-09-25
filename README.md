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
mapping.

## Service architecture

Content and user data come from *Stadius services*. Each one implements one or
more capability interfaces, all derived from `StadiusService`, which holds what they
share: an `id`, a `name` and account functions (login, registration...). Every
capability interface is in `app/src/main/java/se/stadius/app/service/`:

| Service type | Handles | Implemented by |
|---|---|---|
| `ShowStadiusService`    | Shows, seasons, episodes, enclosures (plus optional segments, publishers, books) | `YouTubeStadiusService` |
| `BrowseStadiusService`  | Content curation: the home hub, categories, search | `YouTubeStadiusService` |
| `LibraryStadiusService` | The user's library and saved state: favorites, follows, playlists, watch history | `LocalLibraryStadiusService` (Room) |
| `MusicStadiusService`   | Releases, tracks, streams (for future music services) | - |
| `SocialStadiusService`  | People and sharing (for future social media integrations) | - |

A single backend can implement several types. For example, `YouTubeStadiusService` is
both a show service and a browse service. Services are resolved by id through
`StadiusServices`, e.g. `StadiusServices.show(context, "youtube")` or
`StadiusServices.library(context)`. It creates each service once and falls back to
the defaults (YouTube for content, the local library for user data). Deep links name
a service by the same id (`/service/<id>/...`).

Every registered service is listed in **Settings** (the cog above the Search and
Library tabs). There the user can enable or disable each service and sign in to each
one separately. A service declares how users sign in with `authMethod`: `NONE`,
`PASSWORD` (through `login()`), or `EXTERNAL`, meaning an activity such as Google
Sign-In that it starts from `signInIntent()` and finishes in `completeSignIn()`. A
disabled service is skipped when looking services up. Lookups fall back to another
enabled service of the same type, or to `NoStadiusService` (which loads nothing) if
there is none.

To add a provider (Vimeo, Dailymotion, a music service...), implement the service
types it supports and register it in `StadiusServices`. Also add a `ServiceProvider`
in `deeplink/ServiceProvider.kt` if its links should open in the app. Optional
functions have default implementations that return nothing, so a provider only
implements what it supports, and screens that depend on the rest degrade gracefully.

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

## Google Sign-In setup

Signing in to YouTube (Settings → Services, via Google Sign-In) needs an **Android**-type OAuth client
registered for `se.stadius.app` in [Google Cloud Console -> Credentials](https://console.cloud.google.com/apis/credentials)
for *each* signing certificate that produces a build people actually run -
Google matches sign-in requests by package name **and** SHA-1 fingerprint, so
a client registered for one certificate doesn't cover a build signed with a
different one:

| Build | Signed with | SHA-1 |
|---|---|---|
| Debug (local `./gradlew assembleDebug`, and CI's `Android CI` workflow artifact) | `debug.keystore` (committed to the repo root, so this fingerprint is fixed and won't change between machines or CI runs) | `F2:50:C9:F1:56:3B:C8:6F:4A:A3:71:2E:A8:31:78:D9:AC:39:FC:72` |
| Release (Play Store, via the `Android Release` workflow) | `keystore` (repo root) | Run `keytool -list -v -keystore keystore -alias stadius` (needs the keystore password) and use the printed `SHA1` value |

Debug builds use the application ID `se.stadius.app.debug` (and show up as
"Skyloft (Debug)") so they can be installed alongside the Play Store build.
They also use a separate Firebase project; the google-services plugin picks
the config for the build being assembled:

| Build | Config file | Firebase project | Package |
|---|---|---|---|
| Debug | `app/src/debug/google-services.json` | `tvplay-b1669` | `se.stadius.app.debug` |
| Release (Play Store) | `app/src/release/google-services.json` | `tvplay-b1669` | `se.stadius.app` |

Add each SHA-1 as a fingerprint on the matching app in Firebase Console
(Project settings -> General -> Your apps -> Add fingerprint) - the "Add app"
wizard marks SHA-1 as optional, so it's easy to skip. For the Play Store
build, also add the **App signing key** SHA-1 from Play Console (Test and
release -> App integrity): Play re-signs uploads with its own key, so that's
the certificate installed builds actually carry.

Then download each app's `google-services.json` again and replace the file
above. A config with a fingerprint registered contains an `oauth_client`
entry with `"client_type": 1`. Each file must contain a client for its
build's package name, or that build fails with "No matching client found for
package name". The plugin only looks in `app/src/<buildType>/` and then
`app/` - not `app/src/main/` or `app/<buildType>/`.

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

### versionCode

`versionCode` is fully automatic - never edit it by hand, and don't bump it in
feature branches:

- It lives in `version.properties` (`VERSION_CODE=...`) at the repo root, read
  by `app/build.gradle`.
- On every merge to `main`, the **Bump versionCode** workflow
  (`.github/workflows/version-bump.yml`) sets it to
  `max(VERSION_CODE, highest versionCode on Google Play + 1)` and commits that
  back to `main`.
- The **Android Release** workflow resolves the same value against Google Play
  again right before building (`.github/scripts/play_version_code.py`) and
  builds with it, so a release can never reuse a versionCode Play has already
  seen, even if the committed value is stale. Only one release runs at a time.
