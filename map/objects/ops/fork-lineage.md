---
type: object
cluster: ops
status: verified
title: Fork lineage and workspace
description: Upstream Codeberg origin, GitHub fork remote, fork notice, ignored local files, and stale upstream docs.
entity: README.md
verified_at: 2026-12-21
verified_ref: fa6eaf00
universe: live
---

# Fork lineage and workspace
Fork lineage and workspace cover the Codeberg upstream relation, GitHub fork remote, tracked fork notice, ignored local files, and stale upstream documentation.

## Why this shape

This training fork lives on GitHub at `randomamuser911/transistor` with `github` as remote for branch `master`, while `origin` remains the Codeberg upstream `y20k/transistor`. The fork notice in `README.md` states the UI rework and credits upstream. Local-only files and tooling settings are gitignored: `local.properties` points Android SDK at `/home/home/Android/Sdk`, `tasks/` holds the local ledger, and `CLAUDE.md` holds agent directives. Upstream docs were not rewritten for version 1.5.0: README still says version 4.3.x and no discovery feature, and the `.ai` brief and work log carry older upstream version and toolchain numbers.

## Shape

- Fork notice and upstream credit at `README.md:7`; upstream version prose and no-discovery claim at `README.md:9-11`.
- Live version 1.5.0 code 150 at `app/build.gradle.kts:17-18`; Discover tab exists at `app/src/main/java/org/y20k/transistor/MainFragment.kt:417-502`.
- Authors and upstream maintainer at `AUTHORS.md:4-9`; contribution channels: Weblate only, no public issue tracker or pull requests at `CONTRIBUTE.md:4-11`.
- AGENTS notes fork lineage and version at `AGENTS.md:36-39`.
- Ignore list excludes Gradle artifacts, local properties, releases, `CLAUDE.md`, and `tasks/` at `.gitignore:1-12`.
- Local SDK path at `local.properties:1`; local ledger at `tasks/todo.md:1-52`.
- Stale brief toolchain line at `.ai/PROJECT_BRIEF.md:75` and upstream work log state at `.ai/WORK_LOG.md:1-15`.

## Connected to

- **owns:** repository identity, remote lineage notes, fork notice, workspace ignore rules.
- **owned-by:** git remotes and local workspace; no code imports this card's files.
- **joins:** `tasks-ledger`, `build-config`, `fdroid-metadata`, `release-script`.
- **looks-like-but-is-not:** upstream README version 4.3.x is not the app version. `.ai/WORK_LOG.md` records upstream Gradle standardization history, not this fork's 1.5.0 work.

## If you change this

- **Hits:** contributor expectations, remote selection, what is committed, local SDK resolution, and agent instructions.
- **Does not hit:** runtime app behavior. Do not stage ignored `local.properties`, `tasks/`, or `CLAUDE.md` without explicit intent.

## Surfaces

| Surface | Role |
|---|---|
| Git | Tracks branch `master` with `github` and `origin` remotes |
| Maintainer | Reads fork notice and contribution limits |
| Local agents | Follow `AGENTS.md` and local tasks |
| Gradle | Reads gitignored `local.properties` SDK path |

## Outside consumers

- Codeberg upstream `origin` is `https://codeberg.org/y20k/transistor` and GitHub fork `github` is `https://github.com/randomamuser911/transistor`; branch `master` tracks `github/master` (verified via git config and `AGENTS.md:36`).
- Weblate manages translations at `hosted.weblate.org/projects/transistor/strings/` (`CONTRIBUTE.md:5`).
- Local machine paths `/home/home/Android/Sdk` and gitignored `CLAUDE.md` live outside the tracked tree (`local.properties:1`, `.gitignore:4`, `.gitignore:11`).

## See

- Source: `README.md`
- Doc: `AGENTS.md`
