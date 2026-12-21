---
type: object
cluster: player
universe: live
status: verified
title: MediaControllerExt
description: Kotlin extensions for sleep timer and stream preview commands on MediaController.
entity: app/src/main/java/org/y20k/transistor/extensions/MediaControllerExt.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# MediaControllerExt

`MediaControllerExt` adds typed helper extensions for sending Transistor custom session commands and seeking playback from the activity side.

## Why this shape

Media3 exposes custom actions as string session commands with bundles. Wrapping them in extension functions keeps `BaseMainActivity` readable and centralizes the exact command names and extra keys declared in `Keys`. `play` seeks to a station position and plays, while `playStreamDirectly` sends a preview request without adding the stream to the collection.

## Shape

- Sleep timer start, cancel, state requests, and metadata history requests at `app/src/main/java/org/y20k/transistor/extensions/MediaControllerExt.kt:32-58`.
- `play(context, stationPosition)` seeks and plays, or toasts station not found at `app/src/main/java/org/y20k/transistor/extensions/MediaControllerExt.kt:62-70`.
- `playStreamDirectly` bundles stream URI and station name into `CMD_PLAY_STREAM` at `app/src/main/java/org/y20k/transistor/extensions/MediaControllerExt.kt:74-76`.
- `getCurrentMediaId` and `hasMediaItems` inspect the controller timeline at `app/src/main/java/org/y20k/transistor/extensions/MediaControllerExt.kt:81-93`.
- Commands are advertised and handled in `BasePlayerService` at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:432-460` and `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:484-521`.
- Command name and key constants at `app/src/main/java/org/y20k/transistor/Keys.kt:73-81`.
- `ArrayListExt.copy` at `app/src/main/java/org/y20k/transistor/extensions/ArrayListExt.kt:20-24` is a separate list copy helper used by `DownloadHelper`.

Citations: `app/src/main/java/org/y20k/transistor/extensions/MediaControllerExt.kt:32-93`, `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:484-521`

## Connected to

- **owns:** typed controller command wrappers and position play helper.
- **owned-by:** `BaseMainActivity`, `MainFragment` preview flow through activity, shortcuts start intent.
- **joins:** `Keys`, `PlayerService` session callback, `BaseMainActivity`.
- **looks-like-but-is-not:** `play` uses controller timeline seek for collection stations; `playStreamDirectly` sends a custom command for ephemeral previews. It is not a second playback engine.

## If you change this

- **Hits:** sleep timer buttons and requests, Discover preview play and stop, app shortcut playback, and station card playback.
- **Does not hit:** ExoPlayer setup or collection MediaItems. Changing command strings requires matching `Keys` and `BasePlayerService` together.

## Surfaces

| Surface | Role |
|---|---|
| `BaseMainActivity` | Plays stations, previews, and starts or polls sleep timer |
| `BasePlayerService` | Receives custom commands and seek play requests |
| Discover preview flow | Plays streams without saving stations |

## See

- Source: `app/src/main/java/org/y20k/transistor/extensions/MediaControllerExt.kt`
- Doc: `app/src/main/java/org/y20k/transistor/BasePlayerService.kt`
