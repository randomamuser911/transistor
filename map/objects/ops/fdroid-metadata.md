---
type: object
cluster: ops
universe: live
status: verified
title: F-Droid metadata
description: Per-locale store listings, screenshots, and changelogs for the F-Droid page.
entity: metadata/README.md
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# F-Droid metadata

`metadata/` holds F-Droid store assets: per-locale titles, short and full descriptions, icon, feature graphic, screenshots, and version changelogs.

## Why this shape

F-Droid reads fastlane-style metadata directories keyed by locale and version code. The tree keeps `metadata/README.md` and per-locale folders such as `en-US`, `de`, `cs-CZ`, `es-ES`, `ru`, and others. English listing files are short, and screenshots live under `en-US/images/phoneScreenshots/`. Changelogs describe upstream 4.3.x releases and stop at 118, while the app module version is 1.5.0 code 150, so metadata is behind the live fork version and still says the app has no radio station discovery feature.

## Shape

- README links the F-Droid store page for `org.y20k.transistor` and asset guidance at `metadata/README.md:1-2`.
- English title, short description, full description, icon, feature graphic, and screenshots live under `metadata/en-US`; short description at `metadata/en-US/short_description.txt:1`.
- English full description still states there is no station discovery feature at `metadata/en-US/full_description.txt:1`; live app has Discover in `MainFragment` at `app/src/main/java/org/y20k/transistor/MainFragment.kt:417-502`.
- Latest English changelog is `metadata/en-US/changelogs/118.txt:1-7` for version 4.3.11 dated 2026-11-14; app module version is 1.5.0 code 150 at `app/build.gradle.kts:17-18`.
- Locale folders include bg, ckb, cs-CZ, cy, de, en-US, es-ES, et, fi, fr, ga, gl-ES, he, hi-IN, hr, hu-HU, ia, id, it, ja-JP, ko-KR, nb-NO, nl, pl-PL, pt, pt-BR, ro, ru, sk, sr, ta-IN, tr, uk, zh-CN.
- Screen listing count for store assets comes from directory structure under `metadata/en-US/images/phoneScreenshots/`.

Citations: `metadata/README.md:1-2`, `metadata/en-US/full_description.txt:1`, `metadata/en-US/changelogs/118.txt:1-7`, `app/build.gradle.kts:17-18`

## Connected to

- **owns:** store listing text, graphics, screenshots, and version changelogs per locale.
- **owned-by:** F-Droid store page consumers and upstream translation workflow descendants.
- **joins:** `resources-locales`, `build-config` version code, `fork-lineage`.
- **looks-like-but-is-not:** app string resources live under `app/src/main/res/values*/strings.xml`; metadata files are store assets, not runtime UI. Metadata coverage also differs from runtime locale list.

## If you change this

- **Hits:** F-Droid listing text, screenshots, and release notes; parity claims between store description and current app features; version-code changelog lookup.
- **Does not hit:** runtime app strings or APK behavior. If version advances past 118, add matching changelog files and update stale no-discovery prose.

## Surfaces

| Surface | Role |
|---|---|
| F-Droid store page | Reads listing text, images, changelogs |
| Translator or maintainer | Edits localized metadata files |
| Release process | May need new changelog directory entry per version code |

## Outside consumers

- F-Droid store page `https://f-droid.org/repository/browse/?fdid=org.y20k.transistor` consumes this folder (`metadata/README.md:1-2`).
- Feature graphic, icon, and screenshots in `metadata/en-US/images/` are published by the store listing.

## See

- Source: `metadata/README.md`
- Doc: `metadata/en-US/full_description.txt`
