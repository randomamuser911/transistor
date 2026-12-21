# transistor map - how to walk it

The map is a record library of nouns, a shelf of verbs, and a change-impact index. It never moves or replaces repo files. `map/` is the catalog; `app/`, `gradle/`, `tools/`, `metadata/`, and `tasks/` are the subject.

## Walk order

1. Open [AGENTS.md](AGENTS.md) and pick a cluster from the task.
2. Open that cluster's `_index.md` and choose one card.
3. Follow the card's `entity:` path and citations into source before editing.
4. For change impact, use [effects/CONTEXT.md](effects/CONTEXT.md).

## Universes

| Universe | Meaning |
|---|---|
| live | In force. Implement and cite against these. |
| leftover | Still present, no longer the main path. Touch only if that path is in scope. |
| ghost | Named or filed, not wired. Do not implement against it. |

## Card status

| Status | Meaning |
|---|---|
| stub | Frontmatter placeholder. `entity:` points to what to inspect. |
| verified | Filled against source with date, commit or branch, and citations. |
| stale | Was verified, needs a re-check before trust. |

## Folders

- `objects/<cluster>/`: noun cards and a generated `_index.md`.
- `processes/`: verb process cards, a `CONTEXT.md`, and a generated `_index.md`.
- `effects/`: change-impact catalog and outside consumers in `CONTEXT.md`.
- `_meta/schema.md`: closed node types and frontmatter rules.
- `_templates/`: blank object and process cards.
- `_tools/`: `index.py` rebuilds indexes, `links.py` checks links and input paths.

## Commands

Run from the repo root:

```bash
python3 -I map/_tools/index.py map/objects/core map/objects/player map/objects/collection-ui map/objects/discover-search map/objects/helpers map/objects/ops map/processes
python3 -I map/_tools/links.py
```

Slices 0 to 5 are complete: catalog, noun cards, process cards, effects index, and re-verification. Re-verify against source before trusting a card marked verified.
