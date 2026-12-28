<p align="center">
  <img src="assets/banner.svg" alt="Rave Store" width="100%">
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android 8.0+">
  <a href="https://github.com/RaveSol/Rave-Store/releases/latest"><img src="https://img.shields.io/github/v/release/RaveSol/Rave-Store?style=flat-square&color=white&label=version" alt="Latest release"></a>
  <img src="https://img.shields.io/badge/languages-10-blue?style=flat-square" alt="10 languages">
  <img src="https://img.shields.io/github/last-commit/RaveSol/Rave-Store?style=flat-square&color=8b5cf6" alt="Last commit">
  <a href="https://t.me/RaveStoreOfficial"><img src="https://img.shields.io/badge/Telegram-RaveStoreOfficial-26A5E4?style=flat-square&logo=telegram&logoColor=white" alt="Telegram"></a>
  <a href="https://www.instagram.com/getravestore/"><img src="https://img.shields.io/badge/Instagram-getravestore-E4405F?style=flat-square&logo=instagram&logoColor=white" alt="Instagram"></a>
</p>

A lot of good Android apps only release APKs on GitHub. Keeping them
updated by hand means checking repo after repo, downloading files,
installing them one by one. Rave Store does that in one place: browse
a catalog of GitHub apps, install them, and get told when a new
version is out.

Still early, so expect rough edges.

## Screenshots

<p align="center">
  <img src="assets/screenshots.svg" alt="Discover, Search and My Apps" width="100%">
</p>

## Features

- **Curated catalog** of popular apps with icons, categories and
  descriptions. It ships inside the app, so browsing works offline —
  and search reaches every app on GitHub, not just the catalog.
- **Real GitHub search** — anything with an APK in its releases can
  be opened, installed and tracked, catalog or not.
- **Version picker** on every app page, including older releases
  and pre-releases.
- **Background downloads** with progress notifications and a popup
  when an APK is ready to install.
- **Update checks** for your installed catalog apps, with
  "update all". Frequency is up to you.
- **Favorites, collections and download history**, each with their
  own page.
- **AMOLED black theme** with a drifting-dot background and soft UI
  sounds. Both can be turned off.
- **Cached GitHub data** — reopening pages usually costs zero API
  requests, and saved data is shown instead of an error when
  GitHub's rate limit runs out. Add your own token in
  Settings > GitHub to raise the limit from 60 to 5000/hour.
- **Export/import** your added repos and favorites as JSON.
- **10 languages**: English, Turkish, Spanish, German, French,
  Portuguese, Russian, Arabic, Hindi, Indonesian.

## Install

Download the APK from the
[latest release](https://github.com/RaveSol/Rave-Store/releases/latest)
and install it (Android 8.0+). You'll need to allow installs from
your browser/file manager, and Rave Store needs the same
permission to install apps for you. Rave Store checks for its own
updates on launch.

## Build from source

JDK 17 and Gradle 8.9 (AGP 8.7.3, Kotlin 2.0.21). There's no
`gradle-wrapper.jar` in the repo yet, so either generate it once
with `gradle wrapper --gradle-version 8.9` or run:

```sh
gradle :app:assembleDebug
```

## How it works

Kotlin + Jetpack Compose, no server, no account — everything happens
on the phone. The catalog is a JSON file in
`app/src/main/assets/catalog.json`; app pages and update checks call
the GitHub REST API and pick the most suitable APK (arm64-v8a first,
then universal, debug builds skipped). Responses are cached on the
device with ETags, so revalidation usually doesn't count against
GitHub's 60 requests/hour limit. Downloads land in the app cache and
are handed to the system installer — nothing installs silently.

## Permissions

| Permission | Why |
|---|---|
| `INTERNET` | GitHub API calls and APK downloads |
| `REQUEST_INSTALL_PACKAGES` | Open the system install screen |
| `FOREGROUND_SERVICE` | Keep downloads running in the background |
| `POST_NOTIFICATIONS` | Download progress (optional) |
| `QUERY_ALL_PACKAGES` | See which catalog apps are installed and their versions. Your app list never leaves the phone |

## Known limitations

- Update detection compares the release tag with the installed
  version name, so odd tagging can cause a false "update available".
- GitHub search results have no known package name, so installed /
  update state isn't shown for them until they're in the catalog.
- Split APKs and app bundles aren't supported yet.
- Catalog descriptions are in English and Turkish; other languages
  show the English text.

## Contributing

Issues and ideas are welcome. If an app you like publishes APKs on
GitHub and is missing from the catalog, open an issue with the repo
link, or add it to `catalog.json` and send a pull request.

Translations: `app/src/main/res/values-<lang>/strings.xml`, English
in `values/strings.xml` is the reference.
