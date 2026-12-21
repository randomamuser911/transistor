---
type: object
cluster: helpers
universe: ghost
status: verified
title: DownloadWorker and WorkerHelper
description: Dormant WorkManager periodic update worker and its scheduler helper with no live call site.
entity: app/src/main/java/org/y20k/transistor/helpers/DownloadWorker.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# DownloadWorker and WorkerHelper

`DownloadWorker` is a WorkManager worker and `WorkerHelper` schedules it, but no current source calls the scheduler and the worker update method is empty.

## Why this shape

The periodic collection refresh feature once used WorkManager to trigger a background update four hours apart. Current source retains the worker and scheduler classes as ghost wiring: `WorkerHelper.schedulePeriodicUpdateWorker` has no caller, `DownloadWorker.updateCollection` is an empty todo, and housekeeping does not persist its flag. Live station updates run from `MainFragment` and `SettingsFragment` arguments through `UpdateHelper` and `DownloadHelper` instead. Do not build new behavior against this path without first deciding to revive or remove it.

## Shape

- `DownloadWorker` extends `Worker` at `app/src/main/java/org/y20k/transistor/helpers/DownloadWorker.kt:26`.
- `doWork` switches on request code, runs housekeeping and `updateCollection`, and returns success at `app/src/main/java/org/y20k/transistor/helpers/DownloadWorker.kt:33-44`.
- `updateCollection` body is only a todo comment at `app/src/main/java/org/y20k/transistor/helpers/DownloadWorker.kt:47-50`; housekeeping only reads flag at `app/src/main/java/org/y20k/transistor/helpers/DownloadWorker.kt:53-61`.
- `WorkerHelper.schedulePeriodicUpdateWorker` builds a periodic request with update request data, network constraint uncommented off, unique work name replace policy at `app/src/main/java/org/y20k/transistor/helpers/WorkerHelper.kt:38-53`.
- No caller exists for `schedulePeriodicUpdateWorker` in `app/src/main/java`.
- Constants for request code, repeat interval, and unique work name at `app/src/main/java/org/y20k/transistor/Keys.kt:32-33` and `app/src/main/java/org/y20k/transistor/Keys.kt:249-263`.
- Work runtime dependency declared at `app/build.gradle.kts:94` via catalog entry.

Citations: `app/src/main/java/org/y20k/transistor/helpers/DownloadWorker.kt:26-61`, `app/src/main/java/org/y20k/transistor/helpers/WorkerHelper.kt:38-53`

## Connected to

- **owns:** dormant periodic work request and worker entry point.
- **owned-by:** no live caller; `WorkerHelper` would enqueue it with WorkManager.
- **joins:** `Keys`, `PreferencesHelper.isHouseKeepingNecessary`, Android WorkManager.
- **looks-like-but-is-not:** live update flow uses `UpdateHelper` and `SettingsFragment` navigation arguments, not this worker. `DownloadFinishedReceiver` handles DownloadManager broadcasts, not WorkManager jobs.

## If you change this

- **Hits:** only future code that calls `WorkerHelper.schedulePeriodicUpdateWorker` or WorkManager jobs already scheduled on a device from an older build.
- **Does not hit:** current settings Update Station Images or Update Collection flows. Do not assume removing this class changes today's app behavior.

## Surfaces

| Surface | Role |
|---|---|
| WorkManager | Would run `DownloadWorker` if scheduled |
| `WorkerHelper` | Schedules the unique periodic work |
| `PreferencesHelper` | Supplies housekeeping flag |

## See

- Source: `app/src/main/java/org/y20k/transistor/helpers/DownloadWorker.kt`
- Doc: `app/src/main/java/org/y20k/transistor/helpers/WorkerHelper.kt`
