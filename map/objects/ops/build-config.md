---
type: object
cluster: ops
status: verified
title: Build configuration
description: Root and app Gradle Kotlin DSL scripts defining SDK levels, version, locales, R8, and dependencies.
entity: app/build.gradle.kts
verified_at: 2026-12-21
verified_ref: fa6eaf00
universe: live
---

# Build configuration

Build configuration is the `:app` module script plus root plugins and settings that define the single-module Android build.

## Why this shape

The project is a single Android application module with no flavors and no signing configs in Gradle, leaving F-Droid builds unsigned and `tools/release.sh` signing afterwards. `app/build.gradle.kts` sets namespace and application id `org.y20k.transistor`, versions 1.5.0 code 150, compile and target SDK 37, min SDK 25, JVM 17, enabled BuildConfig for version name in User-Agent and settings, release optimization, debug suffix `.debug`, lint MissingTranslation disabled, and dependency metadata disabled. Root plugins apply AGP and Kotlin aliases without applying here, and settings declares repositories plus the app include.

## Shape

- App plugins and namespace, SDK, application id, version, and label placeholder at `app/build.gradle.kts:3-20`.
- Locale filters list, Java 17 compile options, BuildConfig feature, release optimization, debug suffix and label, lint, dependency info at `app/build.gradle.kts:22-59`.
- Kotlin JVM target 17 at `app/build.gradle.kts:63-67`; dependencies include coroutines, Material, AndroidX media3, work, Gson, Volley, Glide at `app/build.gradle.kts:69-100`.
- Root plugin aliases with apply false at `build.gradle.kts:1-5`; repositories and module include at `settings.gradle.kts:1-15`.
- Release keep rules keep core, radio-browser result, and a stale `org.y20k.transistor.playback.PlayerService` class that does not match current package `org.y20k.transistor` at `app/src/main/keepRules/rules.keep:21-26`.

Citations: `app/build.gradle.kts:3-20`, `app/build.gradle.kts:28-46`, `app/build.gradle.kts:69-100`, `gradle/libs.versions.toml:1-48`

## Connected to

- **owns:** module configuration, dependencies, version metadata, locale filter list, R8 optimization, debug application id.
- **owned-by:** root build scripts, Gradle wrapper, settings repositories.
- **joins:** `version-catalog`, `gradle-toolchain`, `android-manifest`, `release-script`, `resources-locales`.
- **looks-like-but-is-not:** `tools/release.sh` does signing; Gradle produces an unsigned release APK. `.ai/PROJECT_BRIEF.md` lists older AGP and Kotlin versions, so trust the catalog instead.

## If you change this

- **Hits:** every build, installed package names, app version and User-Agent, supported API range, dependency resolution, locale list filtering, live and debug labels, and APK output naming.
- **Does not hit:** signing keys or release upload; those live outside this file. Changing versionCode requires updating metadata changelogs and release checks.

## Surfaces

| Surface | Role |
|---|---|
| Gradle build | Evaluates module configuration and dependencies |
| F-Droid recipe | Builds from this file with no signing config |
| Android manifest merger | Receives namespace, application id suffix, and label placeholder |
| `tools/release.sh` | Reads versionName and builds unsigned release |

## Outside consumers

- Android SDK path comes from gitignored `local.properties` `sdk.dir=/home/home/Android/Sdk` (`local.properties:1`) and Android SDK/build-tools are required by Gradle and `tools/release.sh`.
- Google and Maven Central repositories declared in settings serve plugins and dependencies (`settings.gradle.kts:1-15`, `gradle/libs.versions.toml:46-48`).

## See

- Source: `app/build.gradle.kts`
- Doc: `gradle/libs.versions.toml`
