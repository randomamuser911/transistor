---
type: object
cluster: player
universe: live
status: verified
title: Player sheet
description: Full screen now playing sheet with blurred art backdrop, transport, sleep timer, volume, metadata history, and overflow menu.
entity: app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# Player sheet

The player sheet is the full screen now playing overlay inflated from `player_sheet.xml` and controlled by `MainActivityLayoutHolder` and `BaseMainActivity`.

## Why this shape

The mini player opens into a single sheet that keeps playback, sleep timer, volume, metadata history, and equalizer access in one place. It uses a blurred and darkened copy of station artwork as backdrop, cached by image timestamp and station UUID so list refreshes do not rebuild the blur. Sheet drag and horizontal fling gestures are handled by `PlayerSheetGestureFrameLayout`; activity listeners translate flings into previous and next station seeks. The overflow menu exposes streaming link actions and the equalizer dialog.

## Shape

- Layout root is `PlayerSheetGestureFrameLayout` with nested scroll view, artwork, title, metadata, transport, sleep timer, volume slider, metadata history, and hidden streaming link at `app/src/main/res/layout/player_sheet.xml:2-26` and `app/src/main/res/layout/player_sheet.xml:285-303`.
- `showPlayerSheet` syncs volume and animates translation, `hidePlayerSheet` slides out and hides sleep timer views at `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt:448-475`.
- Preview updates replace names and metadata at `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt:260-266`.
- Blurred backdrop builds via `ImageHelper.decodeSampledBitmap` and `boxBlur`, with color fallback at `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt:270-307`.
- Metadata history navigation and copy at `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt:164-187` and `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt:331-345`.
- Volume slider and overflow menu actions at `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt:490-538`; equalizer and streaming link dialogs at `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt:543-646`.
- Activity wires sheet play, shuffle, sleep timer, and swipe listeners at `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:240-282`; back press closes sheet first at `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:110-119`.

Citations: `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt:448-475`, `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt:270-307`, `app/src/main/res/layout/player_sheet.xml:1-26`

## Connected to

- **owns:** sheet visibility, backdrop, volume control, metadata history display, overflow menu, sheet gesture listener wiring.
- **owned-by:** `MainActivityLayoutHolder`; opened and closed from mini player and back handling.
- **joins:** `BaseMainActivity`, `PlayerSheetGestureFrameLayout`, `ImageHelper`, `EqualizerManager`, `Sleep timer`.
- **looks-like-but-is-not:** the mini player is `card_player.xml`, not the sheet. `PlayerSheetGestureFrameLayout` is the gesture container class, not the sheet content or player state.

## If you change this

- **Hits:** full screen player layout, blurred backdrop performance, metadata history copy, equalizer dialog entry, sleep timer controls, volume slider sync, and back press behavior.
- **Does not hit:** playback notification, station list cards, or collection data. Do not change image blur code without checking immutable bitmap handling in `ImageHelper.boxBlur`.

## Surfaces

| Surface | Role |
|---|---|
| User | Opens sheet, adjusts volume, starts sleep timer, browses metadata |
| `BaseMainActivity` | Sets listeners and supplies swipe and play callbacks |
| `MainActivityLayoutHolder` | Inflates and updates sheet views |
| Android clipboard and share chooser | Receive copied or shared streaming links |

## See

- Source: `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt`
- Doc: `app/src/main/res/layout/player_sheet.xml`
