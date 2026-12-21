---
type: object
cluster: collection-ui
universe: live
status: verified
title: MainActivityLayoutHolder
description: Holds mini player, download indicator, full screen sheet views, sheet animations, and player interactions.
entity: app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# MainActivityLayoutHolder

`MainActivityLayoutHolder` resolves all activity-level player views, updates station and metadata displays, animates playback state, and manages sheet visibility and player controls.

## Why this shape

The activity and fragment both need player view handles without view binding, so a data class holder finds every view once and exposes properties and update methods. It also owns the player sheet's full screen presentation: opening slides it from the bottom, back closes it first, the blurred station backdrop is cached by image timestamp and UUID, and the overflow menu builds the equalizer and streaming link dialogs. Drag state callbacks fade the mini player when the transparency preference is on.

## Shape

- Declares both list drag listener interfaces and all mini player and sheet view fields at `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt:73-119`.
- Initializer finds views, loads metadata history, sets history buttons, edge-to-edge, sheet gestures, and player setup at `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt:123-197`.
- Updates station name, artwork, color, background, streaming link, and copy listeners at `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt:213-256`; preview names at `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt:260-266`.
- Backdrop blur and scrim at `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt:270-307`.
- Play button toggle, buffering, visibility, animation at `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt:364-444`.
- Sheet show, hide, and hide-if-visible at `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt:448-486`.
- Volume slider, overflow menu, streaming link and equalizer dialogs at `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt:490-646`.
- Setup taps, sheet gestures wiring, drag transparency, and edge-to-edge insets at `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt:673-758`.

Citations: `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt:123-197`, `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt:213-307`, `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt:448-486`

## Connected to

- **owns:** mini player and sheet view state, sheet animation, metadata history display, sheet menu, volume slider.
- **owned-by:** `BaseMainActivity`, created in `onCreate`.
- **joins:** `PlayerSheetGestureFrameLayout`, `ImageHelper`, `EqualizerManager`, `UiHelper`, `PreferencesHelper`, `MainFragmentLayoutHolder`, `SettingsFragment`.
- **looks-like-but-is-not:** `PlayerSheetGestureFrameLayout` handles raw touch and nested scrolling; this holder reacts to gesture callbacks. `PlayerState` stores position flags, not view state.

## If you change this

- **Hits:** mini player and sheet UI, sheet open and close animation, metadata history buttons, playback button morph animation, buffering display, volume slider, equalizer dialog, streaming link menu, and player opacity during scroll.
- **Does not hit:** playback service state or station collection. Do not change blur code without preserving the immutable bitmap copy in `ImageHelper.boxBlur`.

## Surfaces

| Surface | Role |
|---|---|
| `BaseMainActivity` | Calls update, visibility, and animation methods |
| `MainFragment` | Supplies current station to update player views |
| User | Taps mini player, sheet controls, overflow menu, volume |
| Settings screen | List drag state fades player if enabled |

## See

- Source: `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt`
- Doc: `app/src/main/res/layout/card_player.xml`
