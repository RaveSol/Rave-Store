# Rave Store

Rave Store is an Android app store for apps that are published on
GitHub. Plenty of good Android apps only release APKs on GitHub, and
keeping them up to date by hand gets old fast. Rave Store keeps a
catalog of such apps in one place: you can browse them, install them,
and see when a new version comes out.

It is still early (v0.8), so expect rough edges.

## What it does

- A built-in catalog of 86 GitHub apps with icons, categories and
  short descriptions. The catalog ships with the app, so browsing
  and searching work offline.
- App pages with the latest version, APK size, release date and the
  release notes, fetched from the GitHub API, plus every screenshot
  from the repo (tap one for a full-screen swipeable gallery) and
  repo facts (stars, forks, license) when the repo provides them.
- A version picker on every app page: install an older release or a
  pre-release instead of only the latest. Versions without an APK
  are shown as unavailable.
- One-tap install. Downloads run in the background with a progress
  notification, so you can leave the page while an APK downloads. When
  it finishes, a popup offers to install it. Android still asks you to
  confirm every install.
- Update checks for the catalog apps you have installed, with an
  "update all" button that queues the downloads. How often checks run
  (every startup, once a day, or manual only) is up to you.
- Favorites get their own page (heart shortcut on Discover), plus
  curated collections and a downloads screen with the live queue and
  your download history.
- Search sits at the top of Discover and covers the catalog and
  GitHub itself: type a name and matching Android repositories from
  the GitHub search API appear under the catalog matches, with their
  star counts. Any of them can be opened, installed, favorited and
  tracked like a catalog app. Category filters, sorting, and
  installed/updates-only filters apply to the catalog results.
- AMOLED pure-black dark theme with a slow drifting-dot background,
  and soft UI sounds for taps, tab switches, scrolling, favorites
  and finished downloads. Both can be turned off in Settings.
- Export and import your added repos and favorites as JSON, so moving
  to a new phone does not mean starting over.
- GitHub answers are cached on the phone (with ETags), so reopening
  app pages and repeating update checks usually costs no requests at
  all, and when GitHub's limit is used up the saved data is shown
  instead of an error. If you add your own GitHub token in
  Settings > GitHub, the limit rises from 60 to 5000 requests/hour;
  the token stays on your device and is never included in exports.
- Add any GitHub repo by link if it publishes an APK in its releases
  and it is not in the catalog yet.
- First-run setup for language, theme (dark/light), accent color and
  the categories you are interested in.
- Available in English, Turkish, Spanish, German, French, Portuguese,
  Russian, Arabic, Hindi and Indonesian.

## Installing

There are no store releases yet. For now, grab the APK from CI. The
artifact is named `rave-store-debug` for historical reasons, but it is
an optimized (minified, non-debuggable) build signed with the debug
key, so it runs at release speed and installs over previous builds:

1. Open the [Actions tab](https://github.com/RaveLauncher/Rave-Store/actions)
   and pick the latest successful run.
2. Download the `rave-store-debug` artifact and unzip it.
3. Install the APK. Android will ask you to allow installs from your
   browser or file manager, and Rave Store itself needs the same
   permission to install apps for you.

Requires Android 8.0 (API 26) or newer.

## Building from source

You need JDK 17 and Gradle 8.9 (AGP 8.7.3, Kotlin 2.0.21). The repo
does not contain `gradle-wrapper.jar` yet, so either generate it once
with `gradle wrapper --gradle-version 8.9` or just run:

```sh
gradle :app:assembleDebug
```

CI builds the APK on every push to `main` and uploads it as the
`rave-store-debug` artifact. The debug build type is configured as an
optimized build (R8 minify and resource shrinking, not debuggable)
because a debuggable Compose build is noticeably slower; it keeps the
debug signing key so updates install over older builds.

## How it works

The app is written in Kotlin with Jetpack Compose. There is no server
and no account; everything happens on the phone.

- The catalog is a JSON file bundled with the app
  (`app/src/main/assets/catalog.json`). Each entry has the repo, a
  category, a description and the app's package name, which is how
  Rave Store knows whether an app is installed and which version you
  have.
- App pages and update checks call the GitHub REST API for the latest
  release and pick the most suitable APK (arm64-v8a first, then
  universal; debug builds are skipped). Unauthenticated API calls are
  limited to 60 per hour per IP, which is why the catalog is bundled
  instead of fetched. To live inside that budget, API responses are
  kept in a persistent on-device cache with their ETags: fresh
  entries are used without any request, revalidation sends
  If-None-Match (a 304 answer does not count against the limit), and
  when the limit is exhausted the saved copy is shown with a note
  saying when it resets. Update checks only cover apps you have
  installed, never the whole catalog. GitHub search has its own
  limit of 10 searches per minute; results are cached briefly and
  the app says when the limit resets.
- Optionally, you can paste your own GitHub token in
  Settings > GitHub. Create one at github.com/settings/tokens;
  read-only access to public repositories is enough (classic token:
  only `public_repo`; fine-grained: public repositories, read-only).
  With a token the limit is 5000 requests/hour. The token is stored
  only on your device, is sent only to api.github.com, and is never
  included in the export JSON. The same settings page shows how many
  requests are left and when the budget resets.
- Downloads go to the app cache and are handed to the system installer.
  Nothing is installed silently.

## Permissions

- `INTERNET` — GitHub API calls and APK downloads.
- `REQUEST_INSTALL_PACKAGES` — open the system install screen for a
  downloaded APK.
- `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_DATA_SYNC` — keep a
  download running, with a progress notification, when you leave the
  app.
- `POST_NOTIFICATIONS` — download progress and completion
  notifications. Optional; without it, progress is shown in the app.
- `QUERY_ALL_PACKAGES` — since Android 11, apps cannot see which other
  apps are installed without this. Rave Store needs it to show
  installed versions and update badges for catalog apps. Your app list
  never leaves the phone.

## Known limitations

- Update detection compares the release tag (for example `v1.2.3`) with
  the installed version name. If a project tags releases differently
  from its version name, you may see a false "update available".
- Update checks compare against the latest stable release; older
  versions and pre-releases can be installed from the version
  picker on the app page.
- Search results from GitHub have no known package name, so the app
  cannot tell whether they are already installed or have updates
  until they are added to the catalog.
- Split APKs and app bundles are not supported yet.
- App icons are loaded from each repo. If an icon cannot be loaded,
  the repo owner's avatar is shown, and failing that a colored letter.
- Catalog descriptions are written in English and Turkish; other
  languages show the English text.

## Contributing

Bug reports and ideas are welcome as issues. If an app you like
publishes APKs on GitHub and is missing from the catalog, open an issue
with the repo link, or add it to `catalog.json` and send a pull
request.

Translations live in the usual Android place:
`app/src/main/res/values-<lang>/strings.xml`, with English in
`values/strings.xml` as the reference. To fix a translation or add a
language, copy the English file, translate the values, and open a pull
request. Catalog descriptions have an English and a Turkish field in
`catalog.json`.
