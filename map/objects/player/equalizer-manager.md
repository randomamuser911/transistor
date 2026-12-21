---
type: object
cluster: player
universe: live
status: verified
title: EqualizerManager
description: Single Android Equalizer attached to the player audio session with saved band levels.
entity: app/src/main/java/org/y20k/transistor/helpers/EqualizerManager.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# EqualizerManager

`EqualizerManager` owns the optional Android `Equalizer` audio effect attached to the current ExoPlayer audio session and restores saved settings.

## Why this shape

The Android audio effect must attach to each new audio session id. `BasePlayerService` listens to `onAudioSessionIdChanged` and calls `attach`, which releases the previous effect, creates a new one, enables it from preferences, and applies saved band levels only when the band count matches. The full screen sheet opens a dialog that edits the same instance and saves changes. The service releases the effect in `onDestroy`.

## Shape

- Mutable `equalizer` property with private setter at `app/src/main/java/org/y20k/transistor/helpers/EqualizerManager.kt:31-32`.
- `attach` releases previous, creates `Equalizer(0, audioSessionId)`, applies enabled state and matching band levels, catches errors at `app/src/main/java/org/y20k/transistor/helpers/EqualizerManager.kt:36-51`.
- `release` releases and nulls the effect at `app/src/main/java/org/y20k/transistor/helpers/EqualizerManager.kt:55-62`.
- Service analytics listener broadcasts AudioFX session open and calls attach at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:1018-1030`; destroy releases at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:148-149`.
- Equalizer dialog checks control, builds band rows, toggles enabled, saves levels, and offers flat reset at `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt:558-646`.
- Preference persistence at `app/src/main/java/org/y20k/transistor/helpers/PreferencesHelper.kt:261-299`.

Citations: `app/src/main/java/org/y20k/transistor/helpers/EqualizerManager.kt:31-62`, `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt:558-646`, `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:1018-1030`

## Connected to

- **owns:** equalizer instance lifecycle and preference application.
- **owned-by:** `BasePlayerService` audio session callbacks; edited by player sheet dialog.
- **joins:** `PreferencesHelper`, `MainActivityLayoutHolder`, `BasePlayerService`, Android `AudioEffect`.
- **looks-like-but-is-not:** Android system equalizer session broadcast is only an integration signal; Transistor hosts its own in-app dialog. It is not part of the notification.

## If you change this

- **Hits:** equalizer dialog availability, per-band rendering, saved levels and enabled switch, audio session changes, and release on service destroy.
- **Does not hit:** ExoPlayer audio format or stream buffering. The dialog only exists while playback has attached an equalizer with control.

## Surfaces

| Surface | Role |
|---|---|
| Player sheet overflow menu | Opens equalizer dialog |
| `BasePlayerService` | Attaches effect on audio session change |
| `PreferencesHelper` | Stores enabled flag and band levels |
| Android AudioFX | Provides Equalizer effect object |

## See

- Source: `app/src/main/java/org/y20k/transistor/helpers/EqualizerManager.kt`
- Doc: `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt`
