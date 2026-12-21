---
type: object
cluster: ops
status: verified
title: Release script
description: macOS-only unsigned Gradle release build, mapping archive, zipalign, apksigner signing, and certificate check.
entity: tools/release.sh
verified_at: 2026-12-21
verified_ref: fa6eaf00
universe: live
---

# Release script
`tools/release.sh` builds a clean unsigned release APK, archives R8 mapping, aligns, signs with the y20k keystore from the macOS Keychain, verifies the certificate, and names outputs for upload.
## Why this shape

Gradle carries no signing config so F-Droid can build from `app/build.gradle.kts` without proprietary keys. The release script replaces Android Studio's signed APK wizard on the maintainer's Mac: secrets live in macOS Keychain under service `y20k-android-keystore`, so machine paths and passwords are not in the repo. It refuses dirty trees unless `--allow-dirty`, requires the R8 mapping file, checks a fixed certificate SHA-256 before writing the final APK, and supports a branch-local `tools/release.conf` override for the non-free branch naming. The lessons file records that assembleRelease must run alone before lint and the artifact must be checked with `aapt dump badging`.

## Shape

- macOS-only guard at `tools/release.sh:57`; Keychain service, alias, output directory, APK prefix at `tools/release.sh:59-62`.
- Expected signing certificate SHA-256 at `tools/release.sh:69-71`; CLI flags for no-clean and allow-dirty at `tools/release.sh:73-81`.
- Optional branch naming override from `tools/release.conf` at `tools/release.sh:85-87`.
- Dirty tree refusal and tree state marker at `tools/release.sh:89-104`.
- Keychain lookup, JDK preference, SDK build-tools detection, keystore validation, versionName read at `tools/release.sh:107-133`.
- Clean and assembleRelease at `tools/release.sh:135-136`; mapping copy check at `tools/release.sh:143-145`.
- zipalign at `tools/release.sh:160`; apksigner with v1, v3, v4 disabled at `tools/release.sh:162-174`; certificate verification and naming at `tools/release.sh:176-190`.
- Release checklist and verification rule at `tasks/lessons.md:3-6`.

## Connected to

- **owns:** release build orchestration, signing, alignment, certificate guard, output naming.
- **owned-by:** maintainer macOS workstation and manual upload to Codeberg releases.
- **joins:** `build-config`, `gradle-toolchain`, `tasks-ledger`.
- **looks-like-but-is-not:** Gradle release build does not sign; `app/build.gradle.kts` has no signing config. F-Droid builds its own signed artifact from the same tree.

## If you change this

- **Hits:** release artifact name, mapping archive name, signing certificate guard, dirty tree policy, clean behavior, and upload readiness.
- **Does not hit:** debug builds, app runtime code, or F-Droid build recipe. Keep the script free of hardcoded secrets and keep certificate check before rename.

## Surfaces

| Surface | Role |
|---|---|
| Maintainer Mac | Runs the script with macOS Keychain items |
| Gradle | Produces unsigned release APK and mapping |
| Android build-tools | zipalign and apksigner sign and verify |
| Codeberg release page | Receives named APK and mapping files |

## Outside consumers

- macOS Keychain service `y20k-android-keystore` holds keystore path and passwords; Keychain access uses `security` (`tools/release.sh:17-37`, `tools/release.sh:107-112`).
- Signing certificate SHA-256 `6105145f...35316dd8` must match existing releases so installed users can upgrade (`tools/release.sh:69-71`, `tools/release.sh:176-183`).
- Android Studio bundled JDK and Android SDK build-tools are required (`tools/release.sh:114-126`); signed APK uploads to Codeberg releases and must be verified before upload (`tools/release.sh:39-41`, `tasks/lessons.md:5-6`).

## See

- Source: `tools/release.sh`
- Doc: `tasks/lessons.md`
