# Rave Store

An F-Droid-like Android app store for apps published on GitHub: discover,
download, install and update GitHub release APKs from one place, with a
Turkish UI.

Repository: https://github.com/RaveLauncher/Rave-Store

Package: `app.ravestore` · Min Android: 8.0 (API 26) · Kotlin + Jetpack Compose

## Status: v0.3 — own identity, background downloads, first-run setup

v0.2 worked but looked too much like Orion Store, downloads stopped when
leaving the detail screen, and transitions were abrupt. v0.3 addresses
the feedback from testing it on a real phone:

- **Own identity**: black background + selectable accent color (default
  light blue, from the Rave Launcher theme) instead of the purplish
  Orion-style theme. Compact header, smaller featured cards with an
  accent edge, a numbered "En Popüler" ranking list, and compact
  category chips. F-Droid's section logic (Discover/Search/My Apps,
  updates list) remains, reimplemented in Compose; no code or assets
  were copied from F-Droid or Orion Store.
- **Background downloads**: downloads run in an app-wide queue
  (foreground service + progress notification), independent of the
  detail screen — going back or switching tabs no longer stops them.
  A mini progress bar sits above the bottom navigation, and when a
  download finishes a popup slides up with a **Kur** (Install) button;
  failures offer retry. "Tümünü güncelle" queues every update.
  Android still asks you to confirm every install.
- **First-run setup**: welcome, theme (dark/light) and accent color
  choice with live preview, interest categories (they get their own
  "İlgi Alanlarına Göre" section on Discover), and update-check /
  notification preferences. Choices are stored on-device and can be
  changed later in Settings (gear icon). Upgrading users see the setup
  once too.
- **Animations**: tab transitions slide in the direction of travel,
  detail/settings screens slide up, list items animate in, cards scale
  slightly when pressed, progress bars and the download popup animate.
- Bundled catalog (`app/src/main/assets/catalog.json`) of 38 real GitHub
  Android apps with Turkish descriptions, categories, package names,
  and app icons (loaded via Coil, colored letter avatar fallback).
- **Ara (Search)**: search field, category chips, icon list rows, and an
  "add GitHub repo link" card. Added repos are stored on-device.
- App detail screen with a big icon, install/update button, version/size/
  date/category/repo info rows, and cleaned-up release notes (raw
  markdown markers stripped), fetched from the GitHub REST API.

Not yet: automatic background update checks/notifications, collections,
safety card (signature pinning, permissions, repo age), screenshots,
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
- `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_DATA_SYNC` — keep APK
  downloads running (with a progress notification) when you leave the
  detail screen or the app.
- `POST_NOTIFICATIONS` — download progress/completion notifications.
  Optional: without it, downloads still run and progress/completion is
  shown inside the app.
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
  update checks call the API. An update check runs once at startup for
  installed catalog apps (for the badge), so having very many catalog apps
  installed can eat into that budget. The startup check can be turned
  off in Settings / first-run setup.
- App icons come from each repo's fastlane metadata
  (`fastlane/metadata/android/en-US/images/icon.png`). Repos without that
  file show a colored letter avatar instead; no icon is bundled locally.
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
