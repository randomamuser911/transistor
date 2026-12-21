---
type: object
cluster: ops
universe: live
status: verified
title: AndroidManifest
description: Permissions, application components, intent filters, foreground media service, receivers, FileProvider, and Auto metadata.
entity: app/src/main/AndroidManifest.xml
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# AndroidManifest
`AndroidManifest.xml` declares Transistor's permissions, application class, exported activity and intent filters, media playback service, download and media button receivers, FileProvider, and Android Auto metadata.

## Why this shape

Many entry points are system or external intents: launcher, voice search, browser playlist links, shared text, local files, media session service, completion broadcasts, and media buttons. The manifest is therefore the boundary between the app and Android. Cleartext traffic is allowed because radio streams may use HTTP, with a network security config permitting system trust anchors. FileProvider exposes external app files through authority `${applicationId}.provider` for M3U sharing. Debug builds override label and provider authority through application id suffix `.debug`.

## Shape

- Permissions for foreground media playback, internet, wake lock, network state, local network, storage read, and vibrate at `app/src/main/AndroidManifest.xml:5-13`.
- Application class, backup rules, network security, cleartext, label placeholder, locale config, RTL, theme at `app/src/main/AndroidManifest.xml:16-26`.
- Android Auto meta-data at `app/src/main/AndroidManifest.xml:28-33`; shortcuts meta-data at `app/src/main/AndroidManifest.xml:205-207`.
- Exported `MainActivity` with launcher, voice search, HTTP VIEW filters, content VIEW filters, SEND text/plain, and start player service action at `app/src/main/AndroidManifest.xml:37-209`.
- Foreground media playback service with MediaSessionService, MediaBrowserService, and start player action filters at `app/src/main/AndroidManifest.xml:212-224`.
- Download complete receiver at `app/src/main/AndroidManifest.xml:227-234`; Media3 media button receiver at `app/src/main/AndroidManifest.xml:237-244`.
- FileProvider authority and paths at `app/src/main/AndroidManifest.xml:247-255`; backup rules include external domain at `app/src/main/res/xml/backup_rules.xml:1-5`; network security config at `app/src/main/res/xml/network_security_config.xml:1-8`; provider paths at `app/src/main/res/xml/provider_paths.xml:3-6`.

## Connected to

- **owns:** exported components, permission declarations, intent filters, provider authority, Auto metadata.
- **owned-by:** manifest merger with `app/build.gradle.kts` placeholders and debug source set.
- **joins:** `stream-url-import`, `player-service`, `download-finished-receiver`, `ShortcutHelper`, `resources-locales`.
- **looks-like-but-is-not:** `res/xml/shortcuts.xml` defines launcher shortcuts, not manifest components. Build flavor logic does not exist; debug changes come from one build type.

## If you change this

- **Hits:** app installation identity and label, launch and share entry points, foreground service and notification permissions, download completion handling, media button handling, FileProvider sharing, Auto visibility, and backup scope.
- **Does not hit:** Kotlin service and receiver behavior or runtime permission requests, which also need matching code. Changing provider authority or package suffix affects generated URIs in `FileHelper` and `ShortcutHelper`.

## Surfaces

| Surface | Role |
|---|---|
| Android package manager | Registers activities, services, receivers, provider |
| Android launcher and voice search | Start `MainActivity` |
| Browsers and file managers | Send VIEW and SEND intents |
| Android Auto and media framework | Bind to `PlayerService` |

## Outside consumers

- Installed app package is `org.y20k.transistor`; debug suffix `.debug` creates `org.y20k.transistor.debug` (`app/build.gradle.kts:14`, `app/build.gradle.kts:43-46`, `app/src/main/AndroidManifest.xml:249`).
- Android notifications, media session, media button receiver, and foreground service bind the exported service and receivers (`app/src/main/AndroidManifest.xml:212-244`).
- Android Storage Access Framework and FileProvider interact through `${applicationId}.provider` paths (`app/src/main/AndroidManifest.xml:247-255`, `app/src/main/res/xml/provider_paths.xml:3-6`).

## See

- Source: `app/src/main/AndroidManifest.xml`
- Doc: `app/src/main/res/xml/locales_config.xml`
