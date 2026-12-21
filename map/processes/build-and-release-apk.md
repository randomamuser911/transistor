---
type: process
status: verified
title: Build and release APK
description: Gradle builds debug or unsigned release APKs and the macOS release script signs and verifies the release artifact.
verified_at: 2026-12-21
verified_ref: fa6eaf00
consumes: [../objects/ops/build-config.md, ../objects/ops/version-catalog.md, ../objects/ops/gradle-toolchain.md, ../objects/ops/release-script.md, ../objects/ops/tasks-ledger.md, ../objects/ops/android-manifest.md]
produces: [../objects/ops/release-script.md, ../objects/ops/tasks-ledger.md]
---

# build-and-release-apk

A committed tree and local SDK build debug or unsigned release APKs, and on a maintainer Mac the release script archives mapping, aligns, signs, verifies the certificate, and names the upload files.

## Input → Movement → Output

Input is the working tree, pinned Gradle wrapper and catalog, Android SDK in `local.properties`, and macOS Keychain secrets. Movement runs Gradle for debug or release, then release script checks macOS, clean tree, JDK and SDK, runs clean and `assembleRelease`, copies mapping, zipaligns with 16 KB alignment, signs with apksigner, and verifies certificate digest. Output is debug APK under app build outputs, or signed release APK and mapping in the release output folder named for Codeberg upload.

## Why this shape

Gradle stays unsigned so F-Droid can build from the repo without signing secrets. The release script keeps machine secrets in macOS Keychain and refuses dirty trees so an artifact matches a commit. The certificate digest guard prevents shipping an APK signed by the wrong key, which would break upgrades. R8 mapping is required beside the APK for readable stack traces, and lessons require verifying the APK version with `aapt dump badging` before upload.

## Steps

1. Module version and SDK settings at `app/build.gradle.kts:9-20`; release optimization and mapping generation at `app/build.gradle.kts:37-42`; keep rules at `app/src/main/keepRules/rules.keep:14-26`.
2. Gradle wrapper pins 9.6.1 at `gradle/wrapper/gradle-wrapper.properties:3`; catalog pins plugins and libraries at `gradle/libs.versions.toml:1-48`.
3. Debug build uses `./gradlew assembleDebug` or `./gradlew :app:assembleDebug` as documented at `AGENTS.md:18-23`; debug suffix and label at `app/build.gradle.kts:43-46`.
4. Release script requires macOS, reads Keychain service and alias, and expected certificate SHA-256 at `tools/release.sh:57-71`.
5. Script refuses a dirty tree unless allow-dirty, reads JDK and Android SDK build-tools, locates keystore, and reads versionName at `tools/release.sh:89-133`.
6. Script runs clean when requested and `./gradlew assembleRelease` at `tools/release.sh:135-136`, then requires and copies mapping at `tools/release.sh:143-145`.
7. Script zipaligns with `-P 16` at `tools/release.sh:158-160`, signs with apksigner and stdin passwords at `tools/release.sh:162-174`.
8. Script verifies certificate digest and names signed APK and mapping at `tools/release.sh:176-190`.
9. Lessons require separate assembleRelease and lint runs, `aapt dump badging` verification, and release asset re-check at `tasks/lessons.md:3-6`.

## If you change this

- **Hits:** debug and release APK outputs, version metadata, R8 mapping, signing certificate verification, output naming, and release upload readiness.
- **Does not hit:** F-Droid metadata contents or app runtime behavior except built code. Do not run lint in the same invocation before assembleRelease, because stale APK risk is documented.

## Surfaces

| Surface | Role |
|---|---|
| Developer or maintainer | Runs Gradle and release script |
| Gradle and Android build-tools | Compile, optimize, align, and sign |
| macOS Keychain | Supplies keystore path and passwords |
| Codeberg release page | Receives signed APK and mapping |

## See

- Objects: [Build configuration](../objects/ops/build-config.md), [Release script](../objects/ops/release-script.md), [Gradle toolchain](../objects/ops/gradle-toolchain.md), [Task ledger and lessons](../objects/ops/tasks-ledger.md)
- Source: `tools/release.sh`, `app/build.gradle.kts`
