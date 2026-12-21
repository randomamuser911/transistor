---
type: object
cluster: player
universe: live
status: verified
title: Playback notification
description: Colorized ongoing media notification with channel creation and previous, play-stop, and next actions.
entity: app/src/main/java/org/y20k/transistor/BasePlayerService.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# Playback notification

The playback notification is the custom `MediaNotification.Provider` inside `BasePlayerService` that renders station art, metadata, and transport controls for foreground playback.

## Why this shape

Media3 requires a notification channel before `startForeground` and supplies an action factory for media buttons. The provider creates the channel lazily, then builds a colorized notification whose title prefers current ICY metadata and subtitle shows station name. It also publishes three media button preferences for Android 13+ system controls. Artwork falls back to the bundled default image, and color falls back to dark surface if no palette color exists.

## Shape

- Provider returns channel id `notificationChannelIdPlayback` at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:570-575`; id and channel constants at `app/src/main/java/org/y20k/transistor/Keys.kt:42-44`.
- `ensureNotificationChannel` creates an importance-low channel without badges on API 26+ at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:577-591`.
- `createNotification` resolves current station, metadata, playing state, media button preferences, builder fields, and large icon at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:594-628`.
- Previous, play-stop, and next actions use `SEEK_TO_PREVIOUS`, `PLAY_PAUSE`, and `SEEK_TO_NEXT` with compact MediaStyle view at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:631-656`.
- `getMediaButtons` builds the same three system media buttons at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:665-685`.
- Bitmap loading and darkened station color fallback at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:688-711`; notification channel wiring in onCreate at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:139`.
- Media3 notification drawable overrides use `ic_notification_play_36dp`, stop, and clear at `app/src/main/res/values/values.xml:3-5`.

## Connected to

- **owns:** notification channel, notification layout content, action buttons, and station artwork decoding.
- **owned-by:** `BasePlayerService` in `setMediaNotificationProvider` during service creation.
- **joins:** `MediaSession`, `Keys`, `UiHelper.getDefaultStationImageAsByteArray`, `Station.imageColor`, `metadataHistory`.
- **looks-like-but-is-not:** `MediaButtonReceiver` in the manifest handles hardware media keys; the notification actions are separate MediaStyle controls. The notification is not the full screen player sheet in `player_sheet.xml`.

## If you change this

- **Hits:** foreground playback on all Android versions, System UI media controls, Android 13+ media button tray, notification title and subtitle, icon, and color.
- **Does not hit:** in-app mini player and full screen sheet views, or ExoPlayer buffering logic. Removing channel creation makes `startForeground` fail on Android 8+.

## Surfaces

| Surface | Role |
|---|---|
| Android notification shade and lock screen | Displays and triggers media actions |
| Android 13+ system media controls | Reads published media buttons |
| Foreground service | Posts notification through Media3 |
| Headphone and Bluetooth controls | Send media keys through the session |

## Outside consumers

- Android notification manager owns channel `notificationChannelIdPlayback` and notification id 42 (`app/src/main/java/org/y20k/transistor/BasePlayerService.kt:577-591`, `app/src/main/java/org/y20k/transistor/Keys.kt:42-44`).
- System media controls and the manifest media button receiver consume the published buttons and session commands (`app/src/main/java/org/y20k/transistor/BasePlayerService.kt:608-609`, `app/src/main/AndroidManifest.xml:237-244`).

## See

- Source: `app/src/main/java/org/y20k/transistor/BasePlayerService.kt`
- Doc: `app/src/main/AndroidManifest.xml`
