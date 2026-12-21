---
type: process
status: verified
title: Play and stop station
description: Card or player tap sends a seek or play command to PlayerService, updates notification and persisted state.
verified_at: 2026-12-21
verified_ref: fa6eaf00
consumes: [../objects/collection-ui/main-activity.md, ../objects/collection-ui/collection-adapter.md, ../objects/player/media-controller-ext.md, ../objects/player/player-service.md, ../objects/player/playback-notification.md, ../objects/player/player-state.md, ../objects/collection-ui/main-activity-layout-holder.md, ../objects/core/collection-helper.md]
produces: [../objects/core/collection-storage.md, ../objects/player/listening-stats.md, ../objects/player/playback-notification.md]
---

# play-and-stop-station

A user taps a station card or player button, the activity sends a play or pause command across the MediaController, and the service plays audio while updating notification, collection playback flags, and listening statistics.

## Input → Movement → Output

Input is a station card or mini player and sheet play button tap, plus a controller connection to `PlayerService`. Movement resolves the station position, applies preview or stop or loading-cancel cases in `BaseMainActivity`, and calls `MediaController.play(position)` or pause. Output is playing or stopped audio, updated notification and button animation, persisted player state, collection `isPlaying` flags, and accumulated listening time.

## Why this shape

Playback lives in a foreground service so audio survives activity stop, while the activity keeps only UI state and a controller. Position-based seeking works because the ExoPlayer queue mirrors the sorted collection. The activity shows buffering optimistically, then follows player callbacks; the service saves last played position only for collection stations so Discover previews do not corrupt restoration.

## Steps

1. `CollectionAdapter` play button calls the listener with original collection position at `app/src/main/java/org/y20k/transistor/collection/CollectionAdapter.kt:387-389`; fragment forwards to activity at `app/src/main/java/org/y20k/transistor/MainFragment.kt:248-253`.
2. Activity connects a MediaController in `onStart` through a session token for `PlayerService` at `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:212-235`.
3. `onPlayButtonTapped` checks preview toggle, stop when playing, loading cancel, or new station play, showing buffering optimistically at `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:287-320`.
4. `MediaControllerExt.play` seeks to the station index and calls play, or toasts station not found at `app/src/main/java/org/y20k/transistor/extensions/MediaControllerExt.kt:62-70`.
5. Service `onSetMediaItems` replaces the requested item with the whole collection queue at the station position at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:415-425`; local ExoPlayer configures attributes and repeat at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:805-837`.
6. `onIsPlayingChanged` persists playing, position, and station id, resets restart counter, starts or flushes listening stats, and saves collection playback flags at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:848-909`.
7. Notification provider rebuilds title, subtitle, icon, and media buttons from current station and metadata at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:594-656`.
8. Activity listener updates button morph, buffering, player visibility, and sleep timer state at `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:462-528`.

## If you change this

- **Hits:** station card play, mini player and sheet play, preview toggle, stop on delete, persisted last played station, notification transport controls, collection play indicator, and listening stats.
- **Does not hit:** Discover preview creation or station add flow, except through preview branch. Playback state is not durable audio; service owns audio engine.

## Surfaces

| Surface | Role |
|---|---|
| User | Taps play on card, mini player, sheet, or notification |
| `BaseMainActivity` | Routes button taps and controller commands |
| `BasePlayerService` | Plays audio, updates session and notification |
| `CollectionViewModel` | Loads collection flags saved by service |
| Android media notification | Shows and controls playback |

## See

- Objects: [MainActivity](../objects/collection-ui/main-activity.md), [CollectionAdapter](../objects/collection-ui/collection-adapter.md), [MediaControllerExt](../objects/player/media-controller-ext.md), [PlayerService](../objects/player/player-service.md), [Playback notification](../objects/player/playback-notification.md), [PlayerState](../objects/player/player-state.md)
- Source: `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt`, `app/src/main/java/org/y20k/transistor/BasePlayerService.kt`
