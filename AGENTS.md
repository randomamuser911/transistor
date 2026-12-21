# transistor

Fork of the Transistor Android radio app, reworking the UI with a dark-first theme and refreshed station list, tabs, and player.

System map: [map/AGENTS.md](map/AGENTS.md) routes nouns, processes, and change impact.

## Layout

- `app/src/main/java/org/y20k/transistor/`: app code (UI, collection, players, search, dialogs, helpers, extensions).
- `app/src/main/res/`: layouts, drawables, strings, and locale resources.
- `app/build.gradle.kts`, `gradle/libs.versions.toml`: module config, dependencies, and version catalog.
- `metadata/`: per-locale store listings and screenshots for F-Droid.
- `tasks/todo.md`, `tasks/lessons.md`: task ledger and release/QA lessons.
- `tools/release.sh`: release APK build and signing script, documented as macOS only.

## Build and run

From the repo README and `tasks/todo.md`:

```bash
./gradlew assembleDebug
./gradlew :app:assembleDebug
```

The debug APK lands under `app/build/outputs/apk/debug/`. A connected device or emulator is required to run the app; no emulator is run here.

## Checks

```bash
./gradlew test
./gradlew lintDebug
```

No test source directories were found under `app/src`, so `test` only exercises build wiring. `tasks/lessons.md` warns that `lintDebug` has pre-existing upstream errors and fails builds, so run `assembleRelease` and `lintDebug` in separate invocations.

## Notes

- Fork lineage: upstream is `y20k/transistor` on Codeberg (`origin`); the fork lives at `randomamuser911/transistor` (`github`). See `README.md` and `AUTHORS.md`.
- Current version is `1.5.0` (`versionCode 150`) with `compileSdk` and `targetSdk` 37, `minSdk` 25, Java and Kotlin JVM 17.
- `local.properties` points `sdk.dir` at `/home/home/Android/Sdk` on this machine and is gitignored.
- `CLAUDE.md` holds general agent directives, not repo architecture; it is gitignored and must stay untouched. `tasks/lessons.md` requires verifying release APKs with `aapt dump badging` before upload and testing collections with stations that have downloaded images.
