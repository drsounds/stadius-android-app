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
| `LibraryStadiusService` | The user's library and saved state: favorites, follows, watch history | `LocalLibraryStadiusService` (Room) |
| `PlaylistStadiusService`| Named playlists: the user's own, creating/deleting them, adding nodes | `LocalLibraryStadiusService` (stubbed) |
| `MusicStadiusService`   | Releases, tracks, streams (for future music services) | - |
| `SocialStadiusService`  | People and sharing (for future social media integrations) | - |

A single backend can implement several types. For example, `YouTubeStadiusService` is
both a show service and a browse service. Services are resolved by id through
`StadiusServices`, e.g. `StadiusServices.show(context, "youtube")` or
`StadiusServices.library(context)`. Services are registered by plugins (see
[Plugins](#plugins)), and lookups fall back to the defaults (YouTube for content, the
local library for user data). Deep links name a service by the same id
(`/service/<id>/...`).

Every registered service is listed in **Settings** (the cog above the Search and
Library tabs). There the user can enable or disable each service and sign in to each
one separately. A service declares how users sign in with `authMethod`: `NONE`,
`PASSWORD` (through `login()`), or `EXTERNAL`, meaning an activity such as Google
Sign-In that it starts from `signInIntent()` and finishes in `completeSignIn()`. A
disabled service is skipped when looking services up. Lookups fall back to another
enabled service of the same type, or to `NoStadiusService` (which loads nothing) if
there is none.

Optional functions have default implementations that return nothing, so a service
only implements what it supports, and screens that depend on the rest degrade
gracefully.

## Plugins

Services are contributed by **plugins** ("apps"), following the architecture of
[Bungalow](https://drsounds.github.io/bungalow/). A plugin is the unit of
distribution. When it's enabled, the `PluginManager` activates it with a recording
`PluginContext`. Everything the plugin registers through that context - services,
deep link providers, and the coarser-grained `Concept`s and `Feature`s below - is
remembered, and deactivating the plugin removes all of it again. Everything lives
in `app/src/main/java/se/stadius/app/plugin/`.

Plugins come from two places:

- **Built in:** listed in `BuiltinPlugins`. These are YouTube (`YouTubePlugin`) and
  the local library (`LocalLibraryPlugin`). They're enabled by default and can be
  disabled in Settings.
- **Installed apps:** any installed Android package with an exported service
  declaring the `se.stadius.plugin.action.PLUGIN` intent action. These run
  third-party code, so they stay disabled until the user enables them in
  Settings → Plugins.

An installed plugin runs in **its own process**. Stadius binds to its service and
calls it over Binder with JSON payloads (`IStadiusPlugin`). Each service the plugin
declares is registered as a `RemoteStadiusService` with the capabilities it
declared (shows and/or browse). The plugin's content is linked with
`spacify:service:<service id>:...` deep links, so opening an item loads it from
that plugin again. Search queries every enabled browse service, plugins included,
and merges the results. If a plugin's process dies, its services disappear until
Android reconnects it, and a failing plugin call returns nothing instead of
crashing the app.

### Concepts & Features

Two coarser-grained, optional contributions sit above raw services, mirroring
Bungalow's:

- **`Concept`** - a feature domain a plugin activates (Bungalow's example is a
  `LibraryConcept`; Stadius' own `LocalLibraryPlugin` registers one the same way).
  It gets the same `PluginContext` a plugin does, so it can register services,
  deep link providers, `Feature`s, even further Concepts - and undoing its own
  registration calls its `onDeactivate()` and removes everything it contributed,
  in reverse. Use one when a domain needs its own activation/teardown logic, or
  when a plugin has more than one feature domain to keep separate.
- **`Feature`** - a simpler bundle: just a list of `NavEntry` links (a label and a
  `spacify:`/deep link URI). `PluginContext.registerFeature` adds them to
  `NavRegistry`, and Settings' **Quick Links** section lists every registered
  entry, tappable straight to what it names. Use a Feature when a domain has
  nothing to activate or tear down beyond its entries.

```kotlin
class MyPlugin : Plugin {
    override fun onActivate(context: PluginContext) {
        context.registerConcept(MyConcept())      // a feature domain...
        context.registerFeature(MyQuickLinks())    // ...or just some quick links
    }
}

class MyConcept : Concept {
    override val id = "mydomain"
    override val name = "My domain"
    override fun onActivate(context: PluginContext) {
        context.registerService(MyLibraryService())
    }
}

class MyQuickLinks : Feature {
    override val id = "my-links"
    override val name = "My plugin"
    override val navEntries = listOf(NavEntry("Open my show", "spacify:service:myplugin:show:my-show"))
}
```

Installed plugins reach the same two contributions over the wire: `plugin-sdk`'s
`StadiusPluginContext.registerFeature(PluginFeature)` describes its nav entries in
JSON (`PluginFeatureDescriptor`/`PluginNavEntry`), and the host wraps them as a
`Feature` the same way it wraps a described service. `sample-plugin` registers one
("Open Sample Radio"), so enabling it adds a Quick Links entry. Installed plugins
have no host-side equivalent of `Concept` - there's no Kotlin object to hand back
over Binder - so a remote plugin only reaches Stadius through services and
features; Concepts are for composing a plugin's own Kotlin code (built-ins today).

### Writing a plugin

Build against the `plugin-sdk` module. `sample-plugin` is a complete example:

```kotlin
class MyPluginService : StadiusPluginService() {
    override fun createPlugin(): StadiusPlugin = MyPlugin()
}

class MyPlugin : StadiusPlugin() {
    override val id = "myplugin"
    override val name = "My plugin"

    override fun onActivate(context: StadiusPluginContext) {
        context.registerService(MyShowService()) // a PluginShowService and/or PluginBrowseService
    }
}
```

```xml
<service android:name=".MyPluginService" android:exported="true">
    <intent-filter>
        <action android:name="se.stadius.plugin.action.PLUGIN" />
    </intent-filter>
</service>
```

Service ids must be unique across Stadius; one that clashes with an existing
service (e.g. `youtube`) is skipped. By default `StadiusPluginService` only answers
calls from the Stadius app, including its debug builds (`isAllowedCaller`).

To try the sample, install both APKs (`./gradlew :app:installDebug
:sample-plugin:installDebug`). Then enable *Sample plugin* in Stadius' Settings →
Plugins and search for "sample". Its "Sample Radio" service also demonstrates
password sign-in (any username, password `stadius`), and its "Open Sample Radio"
quick link shows up in Settings once enabled.

Current limits of the plugin API (`StadiusPluginContract.API_VERSION` 1):

- Plugins can provide shows and browse/search, not library, music or social services.
- Sign-in is password-only.
- Plugins can't add screens of their own - only `NavEntry` links into existing
  ones (Settings' Quick Links, deep links to their own content).
- Plugin video plays only through the default service's player, so plugin media
  should be audio for now.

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

## Space Play (the `spaceplay` flavor)

The app is built as three products (product flavors in `app/build.gradle`):

| Flavor | App | applicationId | Content | Sign-in |
| --- | --- | --- | --- | --- |
| `stadius` | Stadius (Play Store) | `se.stadius.app` | YouTube | Google Sign-In; playlists and hubs in Firebase |
| `spaceplay` | Space Play | `se.spacify.spaceplay` | Spacify's CMS at db.spacify.se, played from Mux (HLS) | Optional, through Spacify's OAuth (app.spacify.se); no Firebase |
| `venflow` | Venflow | `se.venflow.app` | Public concerts from Spacify's venflow app (db.spacify.se) | None; no Firebase |

Build them with `./gradlew assembleStadiusDebug` / `assembleSpaceplayDebug` / `assembleVenflowDebug` (`assembleDebug` builds all three).

Space Play's content comes from `SpacifyStadiusService`: Spacify shows, seasons and episodes, plus
standalone videos as the episodes of a virtual "Videos" show. Signed out it browses, searches and
plays every public program with the database's publishable key (`public_entity_search()` and
`public_program()`, from drsounds/spacify). Signing in (Settings › Services › Spacify) goes through
the app API's OAuth with PKCE and adds the user's own shows and videos (`/entities`). Episodes play
in `VideoPlayerActivity`'s ExoPlayer from `https://stream.mux.com/<playback id>.m3u8`. Library and
playlists are kept on the device; Space Play never touches Firebase, so the google-services plugin
is skipped for its variants.

Add to `local.properties` (or set `SPACIFY_PUBLISHABLE_KEY` / `SPACIFY_OAUTH_CLIENT_ID` in the
environment, as CI does from repository variables or secrets):

```properties
# db.spacify.se's publishable (anon) key, for public programs. Optional: the build defaults
# to db.spacify.se's own (it's public, served to every visitor of app.spacify.se).
spacify.publishable_key=sb_publishable_...
# an OAuth credential created at app.spacify.se/oauth with the redirect URI
# spaceplay://oauth/callback and the scopes profile and entities:read
spacify.oauth_client_id=...
```

Without a key Space Play still builds and runs but shows no public programs; without a client id
it hides sign-in.

Space Play's **Channels** tab lists Spacify's public virtual live channels as blocks, like a
broadcaster's channel guide: the channel's name with "Show full schedule", the programme on now as a
16:9 picture with how far in it is, and the schedule from there (`public_play_channels()`; the
schedule is worked out on the device by `VirtualSchedule`, a port of spacify's `channelTimeline()`).
"Show full schedule" lists everything until the end of tomorrow. Tapping a channel opens
`VirtualLiveActivity`: the channel's web player, `https://app.spacify.se/play-channel/<key>/embed?controls=0`,
in a WebView with the YouTube player's overlay on top, minus the jump buttons, progress bar and
times, and with stop in place of pause. A channel shows up once its owner makes it public in Play.

## Venflow (the `venflow` flavor)

Venflow is for virtual performances. It opens on the concerts that are on now or coming up, with
their performers, start and duration (`features/concerts`), read from `public_concerts()` and
`public_concert()` with the database's publishable key. Concerts are made in Spacify's Venflow app
(`/concerts` on app.spacify.se) and show up once their owner makes them public. There is no tab bar
and no sign-in. Broadcasting a performance as MIDI notes isn't built yet.

`android-release.yml` doesn't publish Venflow: create the app (`se.venflow.app`) in Google Play
Console first.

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
The `Android CI` workflow keeps that ID only when run on `main`; on any other
branch it builds `se.stadius.app.debug.<branch>` (labelled "Skyloft
(<branch>)") so builds of several branches can be installed side by side.
Google Sign-In doesn't work in those branch builds, since no OAuth client is
registered for their package name - use a `main` build to test sign-in.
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

- **`.github/workflows/android-ci.yml`** - an unsigned debug build of all three apps.
  Manual only (Actions tab -> Android CI -> Run workflow); it does not run
  automatically on push or PR. No secrets required.
- **`.github/workflows/android-release-on-merge.yml`** - on every merge to
  `main` (except docs-only changes), builds, signs and publishes **both** apps
  (Stadius and Space Play) to Google Play's **Internal testing** track by calling
  the Android Release workflow once per app.
- **`.github/workflows/android-release.yml`** - builds a signed release App Bundle
  of one app and publishes it to Google Play, defaulting to the **Internal
  testing** track. Called by the workflow above, or run manually via
  workflow_dispatch to pick the app, track, release status or release notes.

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
- When run by hand, the **Bump versionCode** workflow
  (`.github/workflows/version-bump.yml`) sets it to
  `max(VERSION_CODE, highest versionCode on Google Play + 1)` and commits that
  back to `main`.
- The **Android Release** workflow resolves the same value against Google Play
  again right before building (`.github/scripts/play_version_code.py`) and
  builds with it, so a release can never reuse a versionCode Play has already
  seen, even if the committed value is stale. Only one release of each app runs
  at a time.
