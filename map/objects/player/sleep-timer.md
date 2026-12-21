---
type: object
cluster: player
universe: live
status: verified
title: Sleep timer
description: CountDownTimer in the player service with controller commands and periodic UI updates.
entity: app/src/main/java/org/y20k/transistor/BasePlayerService.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# Sleep timer

The sleep timer is a service-owned `CountDownTimer` controlled through custom MediaController commands and displayed by the sheet.

## Why this shape

Playback continues after the activity disconnects, so the timer must live in `BasePlayerService`. The UI sends custom commands to start, cancel, and query remaining time or running state. When playback pauses the service cancels the timer with a delayed reset, while resuming with time left restarts the countdown. This keeps the timer attached to active listening rather than wall clock time.

## Shape

- Default duration is 15 minutes, tick one second, state stopped constant at `app/src/main/java/org/y20k/transistor/Keys.kt:34-35` and `app/src/main/java/org/y20k/transistor/Keys.kt:130`.
- `startSleepTimer` cancels an existing timer, adds duration, ticks remaining time, pauses player on finish, and persists running state at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:231-260`.
- `cancelSleepTimer` supports optional delayed reset and persists stopped state at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:264-279`.
- Custom commands handle start, cancel, request running, and request remaining at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:486-501`.
- Playback resumes with previous timer duration at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:876-881`, and pauses cancel it at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:879-881`.
- `BaseMainActivity` button handlers and polling runnable at `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:259-282` and `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:377-407`; `MediaControllerExt` commands at `app/src/main/java/org/y20k/transistor/extensions/MediaControllerExt.kt:32-52`.

Citations: `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:231-279`, `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:486-501`, `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:259-282`

## Connected to

- **owns:** countdown state, remaining milliseconds, running flag, pause-on-finish behavior.
- **owned-by:** `BasePlayerService`; UI commands through `MediaControllerExt`.
- **joins:** `BaseMainActivity`, `MainActivityLayoutHolder`, `PlayerState`, `PreferencesHelper`.
- **looks-like-but-is-not:** `PlayerState.sleepTimerRunning` is a cached UI flag, not the timer. The periodic metadata or playback progress paths are unrelated to timer ticks.

## If you change this

- **Hits:** start and cancel button behavior, remaining time display, pause on expiry, saved running flag, and the periodic 500 ms sleep timer query while playing.
- **Does not hit:** playback queue, station metadata, or notification actions. Timer state is not restored as a countdown after process death; only the running preference is stored.

## Surfaces

| Surface | Role |
|---|---|
| `BaseMainActivity` | Starts, cancels, and polls timer through controller |
| `BasePlayerService` | Owns countdown and pauses playback on expiry |
| `MainActivityLayoutHolder` | Displays remaining time and running views |
| `PreferencesHelper` | Persists running flag |

## See

- Source: `app/src/main/java/org/y20k/transistor/BasePlayerService.kt`
- Doc: `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt`
