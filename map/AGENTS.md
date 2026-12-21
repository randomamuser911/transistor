# transistor system map

Map of the Transistor Android radio app's nouns, movements, and change impact. The repo tree is the source of truth; cards cite it and never copy it.

Name collisions to settle before reading cards:
- `MainActivity` is a one-line subclass; the real activity logic lives in `BaseMainActivity`.
- `PlayerService` is a thin subclass; playback logic lives in `BasePlayerService`.
- `Collection` alone means the `core.Collection` data model, not `CollectionAdapter`, `CollectionHelper`, or `CollectionViewModel`.
- `PAGE_SAVED` and the "Saved Radios" tab are the same page; the string resource key is still `tab_station_list`.
- `PlayerService` in `app/src/main/keepRules/rules.keep` points at nonexistent package `playback`; the live class is `org.y20k.transistor.PlayerService`.
- `README.md` still carries upstream version 4.3.x and no-discovery prose; the live module is version 1.5.0 with a Discover tab.

## Route by task

| Need | Go to |
|---|---|
| map layout, universes, status meanings | [CONTEXT.md](CONTEXT.md) |
| frontmatter fields and card rules | [_meta/schema.md](_meta/schema.md) |
| app class, station model, collection, keys, storage, backup, playlists | [objects/core/_index.md](objects/core/_index.md) |
| playback service, notification, sheet, sleep timer, equalizer, audio | [objects/player/_index.md](objects/player/_index.md) |
| activity, fragment, adapters, tabs, layouts, swipes, settings UI | [objects/collection-ui/_index.md](objects/collection-ui/_index.md) |
| radio-browser search, discover, dialogs, URL and intent import | [objects/discover-search/_index.md](objects/discover-search/_index.md) |
| preferences, theme, downloads, workers, files, images, network, dates | [objects/helpers/_index.md](objects/helpers/_index.md) |
| build config, catalog, toolchain, manifest, release, metadata, locales | [objects/ops/_index.md](objects/ops/_index.md) |
| processes, movements, and flows | [processes/_index.md](processes/_index.md) |
| change impact and outside consumers | [effects/CONTEXT.md](effects/CONTEXT.md) |

## Current slice

Slices 0 to 5 are complete: catalog, schema, templates, noun cards, process cards, effects index, and re-verification.

Open the cited source file before trusting a card. Do not load a whole cluster; start at its generated `_index.md`.
