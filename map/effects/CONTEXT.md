# effects

Change-impact catalog: if you are changing something in a domain below, open those cards first. Each card links onward to exact source lines, and process cards describe movement rather than duplicating steps. If an index and a card disagree, trust the cited source and fix the card.

## app startup, theme, and preferences

Open [Transistor application](../objects/core/transistor-app.md), [PreferencesHelper](../objects/helpers/preferences-helper.md), [AppThemeHelper](../objects/helpers/app-theme-helper.md), [PlayerState](../objects/player/player-state.md), [SettingsFragment](../objects/collection-ui/settings-screen.md), and [Resources and locales](../objects/ops/resources-locales.md). Use [switch-theme](../processes/switch-theme.md).

## station model, collection, storage, and playlists

Open [Station](../objects/core/station.md), [Collection](../objects/core/collection.md), [CollectionHelper](../objects/core/collection-helper.md), [Collection storage](../objects/core/collection-storage.md), [Backup archive](../objects/core/backup-archive.md), [M3U and PLS playlist formats](../objects/core/m3u-playlist-format.md), [ImportHelper](../objects/core/import-helper.md), and [Keys](../objects/core/keys.md). Use [add-station-from-url](../processes/add-station-from-url.md) and [backup-and-restore-collection](../processes/backup-and-restore-collection.md).

## playback, notification, sheet, and audio

Open [PlayerService and BasePlayerService](../objects/player/player-service.md), [Playback notification](../objects/player/playback-notification.md), [Playback errors and buffering](../objects/player/playback-errors.md), [Player sheet](../objects/player/player-sheet.md), [Sleep timer](../objects/player/sleep-timer.md), [Listening statistics](../objects/player/listening-stats.md), [AudioHelper](../objects/player/audio-helper.md), [MediaControllerExt](../objects/player/media-controller-ext.md), [EqualizerManager](../objects/player/equalizer-manager.md), and [PlayerState](../objects/player/player-state.md). Use [play-and-stop-station](../processes/play-and-stop-station.md) and [show-player-sheet](../processes/show-player-sheet.md).

## main screen, lists, tabs, and settings UI

Open [MainActivity and BaseMainActivity](../objects/collection-ui/main-activity.md), [MainFragment](../objects/collection-ui/main-fragment.md), [CollectionAdapter](../objects/collection-ui/collection-adapter.md), [CollectionViewModel](../objects/collection-ui/collection-viewmodel.md), [Station pages and tabs](../objects/collection-ui/station-pages.md), [MainFragmentLayoutHolder](../objects/collection-ui/main-fragment-layout-holder.md), [MainActivityLayoutHolder](../objects/collection-ui/main-activity-layout-holder.md), [PlayerSheetGestureFrameLayout](../objects/collection-ui/player-sheet-gesture-frame-layout.md), [Station swipe gestures](../objects/collection-ui/swipe-gestures.md), and [SettingsFragment](../objects/collection-ui/settings-screen.md). Use [swipe-between-tabs](../processes/swipe-between-tabs.md), [show-player-sheet](../processes/show-player-sheet.md), and [play-and-stop-station](../processes/play-and-stop-station.md).

## discover, search, and stream import

Open [RadioBrowserSearch](../objects/discover-search/radio-browser-search.md), [RadioBrowserResult](../objects/discover-search/radio-browser-result.md), [DiscoverAdapter](../objects/discover-search/discover-adapter.md), [FindStationDialog](../objects/discover-search/find-station-dialog.md), [DirectInputCheck](../objects/discover-search/direct-input-check.md), [SearchResultAdapter](../objects/discover-search/search-result-adapter.md), [AddStationDialog](../objects/discover-search/add-station-dialog.md), and [Stream URL and intent import](../objects/discover-search/stream-url-import.md). Use [search-radio-browser](../processes/search-radio-browser.md), [browse-discover](../processes/browse-discover.md), and [add-station-from-url](../processes/add-station-from-url.md).

## downloads and shared helpers

Open [DownloadHelper](../objects/helpers/download-helper.md), [DownloadFinishedReceiver](../objects/helpers/download-finished-receiver.md), [DownloadWorker and WorkerHelper](../objects/helpers/download-worker.md), [UpdateHelper](../objects/helpers/update-helper.md), [ShortcutHelper](../objects/helpers/shortcut-helper.md), [FileHelper](../objects/helpers/file-helper.md), [ImageHelper](../objects/helpers/image-helper.md), [NetworkHelper](../objects/helpers/network-helper.md), [DateTimeHelper](../objects/helpers/date-time-helper.md), and [UiHelper](../objects/helpers/ui-helper.md). Use [download-station](../processes/download-station.md).

## build, manifest, release, metadata, and workspace

Open [Build configuration](../objects/ops/build-config.md), [Version catalog](../objects/ops/version-catalog.md), [Gradle toolchain](../objects/ops/gradle-toolchain.md), [AndroidManifest](../objects/ops/android-manifest.md), [Release script](../objects/ops/release-script.md), [F-Droid metadata](../objects/ops/fdroid-metadata.md), [Task ledger and lessons](../objects/ops/tasks-ledger.md), [Resources and locales](../objects/ops/resources-locales.md), and [Fork lineage and workspace](../objects/ops/fork-lineage.md). Use [build-and-release-apk](../processes/build-and-release-apk.md).

## Outside consumers

Repo-external paths and services that point into this tree:

- GitHub fork remote `randomamuser911/transistor` tracks branch `master` as `github`, while Codeberg upstream `y20k/transistor` is `origin` (`AGENTS.md:36`, `README.md:7`; verified via git config).
- radio-browser.info API on `all.api.radio-browser.info` and `de1.api.radio-browser.info` serves station search, UUID refresh, and tag discover feed (`app/src/main/java/org/y20k/transistor/Keys.kt:220-222`, `app/src/main/java/org/y20k/transistor/search/RadioBrowserSearch.kt:78-85`).
- Android SDK and build toolchain are outside the repo: `local.properties` points `sdk.dir` at `/home/home/Android/Sdk`, Gradle wrapper pins 9.6.1, daemon pins JetBrains Runtime 21, and module requires SDK 37 and JVM 17 (`local.properties:1`, `gradle/wrapper/gradle-wrapper.properties:3`, `gradle/gradle-daemon-jvm.properties:12-13`, `app/build.gradle.kts:10-18`).
- Release signing uses `tools/release.sh` on macOS with Keychain service `y20k-android-keystore`, Android Studio bundled JDK, Android SDK build-tools, expected certificate SHA-256, and Codeberg release page upload naming; Gradle itself has no signing config (`tools/release.sh:6-7`, `tools/release.sh:17-37`, `tools/release.sh:57-71`, `tools/release.sh:107-126`, `tools/release.sh:160-190`).
- F-Droid store page consumes `metadata/` listings, screenshots, and changelogs, which still describe upstream 4.3.x while the module is 1.5.0 (`metadata/README.md:1-2`, `metadata/en-US/full_description.txt:1`, `metadata/en-US/changelogs/118.txt:1-7`, `app/build.gradle.kts:17-18`).
- Installed app package is `org.y20k.transistor`, with debug builds using `.debug` suffix; FileProvider authority and shortcut XML follow the package (`app/build.gradle.kts:14`, `app/build.gradle.kts:43-46`, `app/src/main/AndroidManifest.xml:249`, `app/src/debug/res/xml/shortcuts.xml:12`).
- Android notifications, MediaSessionService, media button receiver, audio focus and audio attributes, AudioFX equalizer session, and Android Auto consume service declarations, channel id, and session commands (`app/src/main/AndroidManifest.xml:28-33`, `app/src/main/AndroidManifest.xml:212-244`, `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:577-591`, `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:805-812`, `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:1018-1030`).
- Android Storage Access Framework and FileProvider interact with M3U export, backup, restore, and shared external app files (`app/src/main/java/org/y20k/transistor/SettingsFragment.kt:522-552`, `app/src/main/java/org/y20k/transistor/SettingsFragment.kt:604-618`, `app/src/main/AndroidManifest.xml:247-255`).
- Weblate manages translations at `hosted.weblate.org/projects/transistor/strings/`, and the local workspace holds gitignored `local.properties`, `tasks/`, and `CLAUDE.md` (`CONTRIBUTE.md:5`, `.gitignore:4`, `.gitignore:11-12`).
