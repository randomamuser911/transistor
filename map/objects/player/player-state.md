---
type: object
cluster: player
universe: live
status: verified
title: PlayerState
description: Parcelable UI snapshot of station position, station UUID, playing state, and sleep timer flag.
entity: app/src/main/java/org/y20k/transistor/ui/PlayerState.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# PlayerState

`PlayerState` is the small UI-facing snapshot of the selected station position, loading into `BaseMainActivity` from preferences.

## Why this shape

The activity needs to know which station position its play buttons refer to and whether playback appears active, without holding the collection or session. The snapshot is Parcelable and Gson-exposed, though current persistence stores fields separately as preference keys. `stationUuid` is declared and saved by `savePlayerState` but is not loaded by `loadPlayerState`, which reads position, playing state, and sleep timer running.

## Shape

- `@Parcelize data class PlayerState` at `app/src/main/java/org/y20k/transistor/ui/PlayerState.kt:25-29`.
- Fields: `stationPosition`, `stationUuid`, `isPlaying`, `sleepTimerRunning` at `app/src/main/java/org/y20k/transistor/ui/PlayerState.kt:26-29`.
- Preference load reads position, isPlaying, and sleepTimerRunning at `app/src/main/java/org/y20k/transistor/helpers/PreferencesHelper.kt:164-170`; save writes position, UUID, and isPlaying at `app/src/main/java/org/y20k/transistor/helpers/PreferencesHelper.kt:173-180`.
- Activity holds player state at `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:78`, loads it on create and resume at `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:105` and `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:144`.
- Play button tap compares preview and station positions at `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:287-320`; preview sets position to minus one at `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:331-338`.
- Service saves last played position and station id on playing change at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:848-858`.

Citations: `app/src/main/java/org/y20k/transistor/ui/PlayerState.kt:25-29`, `app/src/main/java/org/y20k/transistor/helpers/PreferencesHelper.kt:164-180`, `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:287-320`

## Connected to

- **owns:** UI selection position, playing flag, sleep timer running flag, station UUID field.
- **owned-by:** `BaseMainActivity`; persisted through `PreferencesHelper`.
- **joins:** `Sleep timer`, `MainActivityLayoutHolder`, `BasePlayerService` saved position, `MediaControllerExt`.
- **looks-like-but-is-not:** `Station` holds durable station data. `PlayerState` is transient UI state and does not include collection contents or queue.

## If you change this

- **Hits:** mini player and sheet play button targets, preview toggle logic, random station exclusion of current position, sleep timer UI polling, and saved station restoration.
- **Does not hit:** collection JSON. If you add a field, add matching preference keys and load or save code; Gson parceling alone does not persist it.

## Surfaces

| Surface | Role |
|---|---|
| `BaseMainActivity` | Loads, mutates, and reads state |
| `PreferencesHelper` | Persists position, UUID, playing, sleep flag |
| `MainActivityLayoutHolder` | Receives state indirectly through activity updates |
| `BasePlayerService` | Writes last played position and station id |

## See

- Source: `app/src/main/java/org/y20k/transistor/ui/PlayerState.kt`
- Doc: `app/src/main/java/org/y20k/transistor/helpers/PreferencesHelper.kt`
