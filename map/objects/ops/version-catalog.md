---
type: object
cluster: ops
universe: live
status: verified
title: Version catalog
description: Gradle libs.versions.toml pinning plugin and library versions.
entity: gradle/libs.versions.toml
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# Version catalog

`gradle/libs.versions.toml` is the single version catalog for plugins and libraries consumed by the app module.

## Why this shape

Centralizing versions in a catalog avoids literal version strings in build scripts and lets root and module scripts share plugin aliases. Current pins include AGP 9.4.1, Kotlin 2.4.20, coroutines 1.11.0, Material 1.14.0, AppCompat 1.8.0, ViewPager2 1.1.0, Media3 1.11.1, Navigation 2.10.1, Work 2.11.2, Gson 2.14.0, Volley 1.2.1, and Glide 5.0.9. The `.ai/PROJECT_BRIEF.md` lines naming AGP 9.4.0 and Kotlin 2.3.21 are stale relative to this catalog.

## Shape

- `[versions]` entries at `gradle/libs.versions.toml:1-20`; AGP and Kotlin at `gradle/libs.versions.toml:2-3`.
- `[libraries]` aliases for Kotlin stdlib, coroutines, Material, AndroidX UI and media, Work, Gson, Volley, Glide at `gradle/libs.versions.toml:22-44`.
- `[plugins]` Android application and Kotlin Android aliases at `gradle/libs.versions.toml:46-48`.
- App module consumes aliases in plugins and dependencies at `app/build.gradle.kts:3-7` and `app/build.gradle.kts:69-100`.
- Root build consumes plugin aliases with apply false at `build.gradle.kts:2-5`.
- Brief toolchain line that names earlier versions at `.ai/PROJECT_BRIEF.md:75`.

Citations: `gradle/libs.versions.toml:1-48`, `app/build.gradle.kts:69-100`

## Connected to

- **owns:** version declarations and catalog aliases for all dependencies and plugins.
- **owned-by:** `build-config`, `gradle-toolchain` for Gradle and JVM pins.
- **joins:** `settings.gradle.kts` repositories, `app/build.gradle.kts`, root `build.gradle.kts`.
- **looks-like-but-is-not:** Gradle distribution version lives in wrapper properties, and daemon JVM version in `gradle-daemon-jvm.properties`, not here. `.ai/WORK_LOG.md` records historical sibling-repo standardization numbers, not current pins.

## If you change this

- **Hits:** dependency resolution, plugin versions, compile behavior, Media3 API compatibility, Compose-free UI libraries, and release APK contents.
- **Does not hit:** Python map tooling or `tools/release.sh` logic beyond reading Gradle output. Update the `.ai` brief if version claims must stay accurate.

## Surfaces

| Surface | Role |
|---|---|
| `app/build.gradle.kts` | Resolves library and plugin aliases |
| `build.gradle.kts` | Declares root plugin aliases |
| Contributor or agent | Reads pinned library versions |

## Outside consumers

- Dependencies are fetched from repositories declared in `settings.gradle.kts` (Google, Maven Central, Gradle Plugin Portal) (`settings.gradle.kts:1-15`).

## See

- Source: `gradle/libs.versions.toml`
- Doc: `app/build.gradle.kts`
