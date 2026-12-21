---
type: object
cluster: collection-ui
universe: live
status: verified
title: PlayerSheetGestureFrameLayout
description: Nested scrolling frame layout that closes the player sheet on downward drag and switches stations on horizontal fling.
entity: app/src/main/java/org/y20k/transistor/ui/PlayerSheetGestureFrameLayout.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# PlayerSheetGestureFrameLayout

`PlayerSheetGestureFrameLayout` is the custom root of `player_sheet.xml` that turns vertical nested scroll into sheet drag and horizontal flings into station switching.

## Why this shape

The sheet contains a scrollable content view, so the sheet should only follow a downward drag after the inner scroll reaches the top. Implementing `NestedScrollingParent3` lets the inner `NestedScrollView` consume upward scrolling while unconsumed downward movement moves the sheet. A `GestureDetector` fed from `dispatchTouchEvent` sees horizontal flings even when the scroll view consumes the stream. On release, distance or velocity decides close versus spring back.

## Shape

- Extends `FrameLayout` and implements `NestedScrollingParent3` at `app/src/main/java/org/y20k/transistor/ui/PlayerSheetGestureFrameLayout.kt:37`.
- Listener interface with drag, drag-end, next, and previous callbacks at `app/src/main/java/org/y20k/transistor/ui/PlayerSheetGestureFrameLayout.kt:40-45`.
- Horizontal fling detector has a 2500 velocity threshold and sideways gesture flag at `app/src/main/java/org/y20k/transistor/ui/PlayerSheetGestureFrameLayout.kt:58-74`.
- `dispatchTouchEvent` resets swipe flag, cancels settle animation, and feeds detector at `app/src/main/java/org/y20k/transistor/ui/PlayerSheetGestureFrameLayout.kt:78-87`.
- Nested scroll acceptance and pre-scroll moves sheet only when content cannot scroll up at `app/src/main/java/org/y20k/transistor/ui/PlayerSheetGestureFrameLayout.kt:91-147`.
- `settleSheet` closes past height divided by six or velocity 1000, otherwise animates back at `app/src/main/java/org/y20k/transistor/ui/PlayerSheetGestureFrameLayout.kt:151-186`.
- Wired as sheet root in `app/src/main/res/layout/player_sheet.xml:2-12` and connected in holder at `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt:691-713`.

Citations: `app/src/main/java/org/y20k/transistor/ui/PlayerSheetGestureFrameLayout.kt:37-87`, `app/src/main/java/org/y20k/transistor/ui/PlayerSheetGestureFrameLayout.kt:122-186`

## Connected to

- **owns:** nested scroll handling, sheet drag offset, horizontal fling detection, settle animation.
- **owned-by:** `player_sheet.xml`; listener set by `MainActivityLayoutHolder`.
- **joins:** `MainActivityLayoutHolder`, `BaseMainActivity` swipe listeners, `NestedScrollView`.
- **looks-like-but-is-not:** `UiHelper.SwipeToDeleteCallback` and `SwipeToMarkStarredCallback` handle station card swipes, not sheet gestures. This view does not move playback itself; it invokes listener callbacks.

## If you change this

- **Hits:** swipe down to close sheet, spring back, horizontal swipe to previous or next station, and touch conflict with sheet scroll content.
- **Does not hit:** station list pager swipes or card gestures. Gesture thresholds and nested scroll order affect both close feel and accidental station switches.

## Surfaces

| Surface | Role |
|---|---|
| User touch on sheet | Drives drag and fling detection |
| `NestedScrollView` content | Delegates unconsumed vertical scroll |
| `MainActivityLayoutHolder` | Sets listener and animates visibility |
| `BaseMainActivity` | Receives next and previous station callbacks |

## See

- Source: `app/src/main/java/org/y20k/transistor/ui/PlayerSheetGestureFrameLayout.kt`
- Doc: `app/src/main/res/layout/player_sheet.xml`
