---
type: object
cluster: player
universe: live
status: verified
title: Playback errors and buffering
description: Retry policy, local network hint, restart guard, and buffering indicator lifecycle.
entity: app/src/main/java/org/y20k/transistor/BasePlayerService.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# Playback errors and buffering

Playback error handling spans a custom load error policy in `BasePlayerService`, a restart guard, a local network permission hint, and buffering UI driven by player listener callbacks.

## Why this shape

Internet radio streams drop and reconnect often, so the load policy retries HTTP data source errors every five seconds up to twenty times instead of failing immediately. On Android 17+ local streams can fail for missing `ACCESS_LOCAL_NETWORK`, so the first connection error shows a settings hint when permission is absent. The UI shows buffering optimistically on play tap and then follows both play-when-ready and playback-state buffering changes, because switching stations can keep play-when-ready true while the new stream buffers.

## Shape

- `loadErrorHandlingPolicy` retries `HttpDataSource` errors up to `DEFAULT_MAX_RECONNECTION_COUNT` with `RECONNECTION_WAIT_INTERVAL`, otherwise returns `TIME_UNSET` at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:722-739`; retry count constant at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:741-744`.
- `showLocalNetworkHintIfNeeded` checks API 37+, first error, connection failure code, and missing permission at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:363-374`.
- `tryToRestartPlayback` allows five restarts before stopping and toasting at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:309-318`; error callback only logs at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:930-934`.
- `BaseMainActivity.onPlayButtonTapped` shows optimistic buffering and cancels loading on second tap at `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:287-320`.
- Player listener maps `playWhenReady`, `STATE_BUFFERING`, and `onPlayerError` to indicator and play button at `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:490-519`.
- Holder toggles the indicator on mini player and sheet at `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt:379-384`.
- Settings local network permission handling at `app/src/main/java/org/y20k/transistor/SettingsFragment.kt:415-437`; manifest permission at `app/src/main/AndroidManifest.xml:11`.

## Connected to

- **owns:** retry timing, local network hint, buffering indicator state, error callback UI reset.
- **owned-by:** `BasePlayerService` media source factory and `BaseMainActivity` player listener.
- **joins:** `MainActivityLayoutHolder`, `Keys`, `NetworkHelper`, Android permission system.
- **looks-like-but-is-not:** `DownloadHelper` error handling concerns DownloadManager files, not streams. `playbackRestartCounter` is reset in `onIsPlayingChanged`, so it is not a persistent failure counter.

## If you change this

- **Hits:** slow-stream behavior, reconnection delay, stop behavior after repeated failures, buffering spinner on mini player and sheet, and local stream onboarding hint.
- **Does not hit:** station validity checks or network content detection used when adding stations. Also does not change notification actions beyond their state.

## Surfaces

| Surface | Role |
|---|---|
| `BasePlayerService` | Supplies retry policy and local network hint |
| `BaseMainActivity` | Drives buffering indicator from controller events |
| `MainActivityLayoutHolder` | Renders spinner and play button |
| Settings screen | Requests local network permission on API 37+ |

## Outside consumers

- Android permission `ACCESS_LOCAL_NETWORK` gates local stream connections on API 37+ (`app/src/main/AndroidManifest.xml:11`, `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:366-372`).

## See

- Source: `app/src/main/java/org/y20k/transistor/BasePlayerService.kt`
- Doc: `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt`
