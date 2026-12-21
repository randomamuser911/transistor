---
type: object
cluster: helpers
universe: live
status: verified
title: ShortcutHelper
description: Pins station shortcuts to the home screen with adaptive station artwork and start intent.
entity: app/src/main/java/org/y20k/transistor/helpers/ShortcutHelper.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# ShortcutHelper

`ShortcutHelper` requests a pinned home screen shortcut for a station with a generated icon and an `ACTION_START` intent carrying the station UUID.

## Why this shape

Shortcuts start playback directly without opening to a generic list. The helper checks `ShortcutManagerCompat.isRequestPinShortcutSupported`, builds a `ShortcutInfoCompat` with short and long label set to station name, creates an intent with `ACTION_START` and `EXTRA_STATION_UUID`, and requests pinning. The icon is built from station image and color with `UiHelper.createSquareImage`; the pinned shortcut is launched into `MainActivity`, which passes the UUID to the controller. Static last-station shortcuts also exist in XML.

## Shape

- `placeShortcut` checks pin support, builds shortcut, creates icon and intent, requests pin, or toasts failure at `app/src/main/java/org/y20k/transistor/helpers/ShortcutHelper.kt:50-71`.
- Shortcut intent targets `MainActivity` with `Keys.ACTION_START` and `Keys.EXTRA_STATION_UUID` at `app/src/main/java/org/y20k/transistor/helpers/ShortcutHelper.kt:93-100`.
- Icon loads station artwork with Glide and wraps `UiHelper.createSquareImage` with adaptive padding for API 26 plus and legacy sizes at `app/src/main/java/org/y20k/transistor/helpers/ShortcutHelper.kt:104-134`.
- Edit card button calls `ShortcutHelper.placeShortcut` at `app/src/main/java/org/y20k/transistor/collection/CollectionAdapter.kt:304-309`.
- Activity handles `ACTION_START` with `EXTRA_STATION_UUID` at `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:421-435`.
- Static shortcut XML for release at `app/src/main/res/xml/shortcuts.xml:2-18` and debug variant targeting `.debug` package at `app/src/debug/res/xml/shortcuts.xml:2-18`.
- Manifest shortcut metadata at `app/src/main/AndroidManifest.xml:205-207`.

## Connected to

- **owns:** pinned station shortcut creation, icon creation, start intent construction.
- **owned-by:** `CollectionAdapter` edit card action.
- **joins:** `UiHelper`, `Station`, `BaseMainActivity`, Android ShortcutManagerCompat.
- **looks-like-but-is-not:** static `shortcuts.xml` defines the launcher long-press last station shortcut; this helper creates per-station pin shortcuts at runtime.

## If you change this

- **Hits:** placing station shortcuts from edit mode, shortcut icons, and launch extras consumed by `BaseMainActivity`.
- **Does not hit:** static launcher shortcut XML or station playback itself. Changing action or extra names requires matching `BaseMainActivity.handleStartPlayer`.

## Surfaces

| Surface | Role |
|---|---|
| User | Pins a station shortcut from edit card |
| Android launcher | Stores and renders pinned shortcut |
| `BaseMainActivity` | Receives `ACTION_START` and station UUID |
| `CollectionAdapter` | Exposes place-on-home-screen button |

## Outside consumers

- Android launcher receives `requestPinShortcut` and later launches `MainActivity` with action and UUID extras (`app/src/main/java/org/y20k/transistor/helpers/ShortcutHelper.kt:53-61`, `app/src/main/res/xml/shortcuts.xml:10-15`).

## See

- Source: `app/src/main/java/org/y20k/transistor/helpers/ShortcutHelper.kt`
- Doc: `app/src/main/res/xml/shortcuts.xml`
