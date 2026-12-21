---
type: object
cluster: ops
universe: live
status: verified
title: Task ledger and lessons
description: Local task log for the 1.5.0 UI work and release or QA lessons, both gitignored.
entity: tasks/todo.md
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# Task ledger and lessons

`tasks/todo.md` records the 1.5.0 swipe, buffering, tabs, and Discover preview work, and `tasks/lessons.md` records release and image-testing rules.

## Why this shape

The fork used a local task ledger and lessons file for agent work across versions. Both files exist on disk but `.gitignore` excludes `/tasks`, so they are not in commit `fa6eaf00` and disappear from a fresh clone. The ledger lists five completed phases and known trade-offs; the lessons file captures two hard-earned rules: release build and lint must run separately with `aapt dump badging` verification, and test collections need a station with a downloaded image plus an app restart to exercise the blurred backdrop path.

## Shape

- Root `AGENTS.md` points at `tasks/todo.md` and `tasks/lessons.md` at `AGENTS.md:11` and describes lesson implications at `AGENTS.md:32`.
- Ledger declares five phases: swipe crash, buffering, tab order and swiping, Discover preview, final verification at `tasks/todo.md:1-44`.
- Version bump to 1.5.0 code 150 recorded at `tasks/todo.md:44`; build and device smoke-test gap at `tasks/todo.md:47`.
- Known trade-offs cover card swipe conflict and English-only "Saved Radios" label at `tasks/todo.md:49-52`.
- Release lesson: assembleRelease alone, then lint, verify `aapt dump badging`, re-check release asset at `tasks/lessons.md:3-6`.
- Image lesson: test a station with downloaded image and restart; immutable decoded bitmap must be copied mutable at `tasks/lessons.md:8-11`.
- Git ignore excludes `/tasks` at `.gitignore:12`.

Citations: `tasks/todo.md:1-52`, `tasks/lessons.md:3-11`, `.gitignore:12`, `AGENTS.md:11`

## Connected to

- **owns:** local work plan, release checklist lesson, QA image lesson.
- **owned-by:** local workspace only; not tracked in git under `fa6eaf00`.
- **joins:** `fork-lineage`, `release-script`, `image-helper`, `resources-locales`.
- **looks-like-but-is-not:** `.ai/WORK_LOG.md` is a tracked upstream Gradle standardization log, not this fork UI ledger. `metadata/*/changelogs` are store release notes, not agent tasks.

## If you change this

- **Hits:** future local agent decisions, release verification workflow, and QA testing expectations documented for this fork.
- **Does not hit:** any fresh clone or CI, because git ignores the folder. Do not rely on these files as tracked project history.

## Surfaces

| Surface | Role |
|---|---|
| Local agent or maintainer | Reads and updates task phases and lessons |
| `AGENTS.md` | Routes readers to these files |
| Git ignore | Keeps folder out of commits |

## Outside consumers

- The local workspace holds `tasks/todo.md` and `tasks/lessons.md` outside version control; no tracked file contains them in `fa6eaf00` (`.gitignore:12`).

## See

- Source: `tasks/todo.md`
- Doc: `tasks/lessons.md`
