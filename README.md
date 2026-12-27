# Rave Store

An F-Droid-like Android app store for apps published on GitHub: discover,
download, install and update GitHub release APKs from one place, with a
Turkish UI.

Repository: https://github.com/RaveLauncher/Rave-Store

Package: `app.ravestore` · Min Android: 8.0 (API 26) · Kotlin + Jetpack Compose

## Status: v0.1 prototype

Working in this prototype:

- Bundled catalog (`app/src/main/assets/catalog.json`) of real, popular
  GitHub Android apps with Turkish descriptions. The same JSON format is
  meant to be fetched remotely later, so the catalog can grow without an
  app update.
- Store screen with search and category chips.
- App detail screen that fetches the latest GitHub release (version tag,
  date, APK name/size, release notes) via the GitHub REST API.
- One-tap download (with progress) and install through the system installer,
  including the "install unknown apps" permission flow.
- Installed tab: detects which catalog apps are installed, shows their
  versions, and checks GitHub for newer releases ("update available" badge).
- Add any repo by pasting `owner/repo` or a GitHub URL; added repos are
  stored on-device.

Not yet: automatic background updates/notifications, collections, safety
card (signature pinning, permissions, repo age), app icons/screenshots,
remote catalog. Those are the roadmap.

## Honest comparison

This idea is not new, and pretending otherwise would be silly:

- **Obtainium** installs/updates apps from GitHub and other sources, but it
  is a link-pasting updater, not a store: no discovery or catalog.
- **RepoStore** already turns GitHub releases into a Play Store-style
  catalog with install/track/update.
- **GitHub Store** does discovery and install, but hands updates off to
  Obtainium.

Rave Store's planned differences: built-in automatic updates (no second
app), a Turkish UI with Turkish descriptions and collections, and a safety
card for every app (signing certificate, requested permissions, repo age
and stars, last release date).

## Permissions, explained

- `INTERNET` — GitHub API and APK downloads.
- `REQUEST_INSTALL_PACKAGES` — open the system install screen for a
  downloaded APK. Android still asks you to confirm every install.
- `QUERY_ALL_PACKAGES` — since Android 11, apps cannot see which other
  apps are installed without this. Rave Store needs it to show installed
  versions and update badges for catalog apps. It is not used to collect
  or send your app list anywhere; there is no server and no analytics.

## Known limitations

- Update detection compares the release tag (e.g. `v1.2.3`) with the
  installed `versionName`. Projects whose tag format differs from their
  version name can show a false "update available" badge.
- Unauthenticated GitHub API calls are limited to 60/hour per IP. The
  catalog is bundled to avoid burning that budget; only detail views and
  update checks call the API.
- When a release has several APKs, Rave Store prefers `arm64-v8a`, then
  `universal`, and skips debug builds. Split APKs / app bundles are not
  supported yet.
- Only the latest release is considered; pre-releases are ignored.

## Building

Requires JDK 17 and Gradle 8.9 (AGP 8.7.3, Kotlin 2.0.21). The repo does
not contain `gradle-wrapper.jar` yet; generate it once with
`gradle wrapper --gradle-version 8.9`, or just run:

```sh
gradle :app:assembleDebug
```

CI (`.github/workflows/android.yml`) builds a debug APK on every push to
`main` and uploads it as the `rave-store-debug` artifact.
