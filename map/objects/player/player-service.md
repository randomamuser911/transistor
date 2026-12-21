---
type: object
cluster: player
universe: live
status: verified
title: PlayerService and BasePlayerService
description: Foreground MediaLibraryService that owns ExoPlayer, the station queue, and the MediaSession.
entity: app/src/main/java/org/y20k/transistor/PlayerService.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# PlayerService and BasePlayerService
`PlayerService` is the foreground media service; almost all playback logic lives in abstract `BasePlayerService`.

## Why this shape

Media3 requires a `MediaSessionService` for background playback, notification controls, and Android Auto browsing. `PlayerService` is a thin subclass that supplies the lazy local player, leaving the abstract base reusable for the non-free branch's cast player. `BasePlayerService` builds the queue from the collection, registers custom session commands for sleep timer, metadata history, and Discover previews, and persists playback state and listening stats as playback changes. The browser callback exposes root and station children while `onPlayerCommandRequest` adds live stream seek and play behavior.

## Shape

- `PlayerService` overrides `player` with `localPlayer` and leaves `initializePlayer` empty at `app/src/main/java/org/y20k/transistor/PlayerService.kt:24-34`.
- `BasePlayerService` extends `MediaLibraryService` at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:96-97`; `onCreate` loads collection, registers broadcast receiver, initializes player, session, media items, and notification provider at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:124-140`.
- The local ExoPlayer sets audio attributes, becoming noisy handling, load control, media source factory, listeners, and repeat all at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:805-837`.
- `initializeMediaItems` rebuilds station MediaItems and seeks to the saved station at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:198-217`.
- Custom commands are registered and handled at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:432-521`.
- Media library browser callbacks return root, children, items, resumption, and allowed untrusted player commands at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:399-482`.
- `onIsPlayingChanged` persists playing state, position, station id, listening stats, and collection playback flags at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:848-909`.
- Service declaration and intent filters at `app/src/main/AndroidManifest.xml:212-224`.

## Connected to

- **owns:** ExoPlayer instance, MediaLibrarySession, custom session commands, playback persistence, collection reload receiver.
- **owned-by:** manifest service declaration and `MediaController` connections from `BaseMainActivity`.
- **joins:** `CollectionHelper`, `FileHelper`, `PreferencesHelper`, `EqualizerManager`, `AudioHelper`, `CustomMediaNotificationProvider`.
- **looks-like-but-is-not:** `PlayerState` is the UI snapshot persisted in preferences; it is not the session or ExoPlayer. `MediaControllerExt` sends commands across the session boundary rather than calling the service directly.

## If you change this

- **Hits:** playback start and stop, queue order, notification, Android Auto browsing, sleep timer, metadata history, listening stats, preview streams, and audio session equalizer attachment.
- **Does not hit:** station list rendering or collection JSON schema except the playback `isPlaying` flag saved by `savePlaybackState`. Do not assume `PlayerService` owns the collection file; `FileHelper` does.

## Surfaces

| Surface | Role |
|---|---|
| `BaseMainActivity` | Connects a MediaController and controls playback |
| Android media session and notification | Displays and controls current station |
| Android Auto and external controllers | Browse stations and send player commands |
| `CollectionViewModel` | Receives collection changes through local broadcast |

## Outside consumers

- Android MediaSessionService, foreground playback notifications, audio focus, media button receiver, and Android Auto metadata in the manifest (`app/src/main/AndroidManifest.xml:212-244`, `app/src/main/AndroidManifest.xml:28-33`).
- AudioFX system equalizer session broadcast and app equalizer attachment at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:1018-1030`.

## See

- Source: `app/src/main/java/org/y20k/transistor/BasePlayerService.kt`
- Doc: `app/src/main/java/org/y20k/transistor/PlayerService.kt`
