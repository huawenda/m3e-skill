# AGENTS.md

This repository is a single-purpose **M3E Agent Skill** project. The shippable artifact is the
folder `skills/m3e/`; everything outside it is repository maintenance material.

## Start here

1. Read `skills/m3e/SKILL.md` — the agent entry point (trigger description, workflow, API rules).
2. Read `skills/m3e/references/recipes/INDEX.md` — implementation spec coverage table.
3. Read `tools/README.md` — maintenance commands and what each script expects.

## Hard rules

- **Skill self-containment**: files under `skills/m3e/` must only reference paths inside
  `skills/m3e/`. Never reference `docs/`, `tools/`, `app/` or `../` from the skill.
- **No new Android/Gradle modules** in this repository — it is documentation/scripts only.
- **Single source of truth**: the official site snapshot lives in `docs/official/`; rules live in
  `skills/m3e/references/`; when they conflict, fix the rules to match the official snapshot.
- **Verify before claiming**: API signatures and token values come from `references/` (which cite
  official sources). Do not fill in APIs from memory.
- **Versioning**: bump `metadata.version` in `skills/m3e/SKILL.md` and add an entry to
  `skills/m3e/CHANGELOG.md`.
- **Baseline date**: keep the knowledge baseline date consistent across `SKILL.md`, the skill
  READMEs, `references/version-baseline.md` and `tools/audit.py`.
- **Maintenance scripts** must resolve paths from their own file location (`__file__`) or
  explicit CLI arguments — never from the current working directory.

## Layout

```
skills/m3e/      # shippable skill: SKILL.md, references/, assets/, scripts/ (user scripts only)
tools/           # maintainer scripts: audit, package, check_links, check_upstream, sync-docs, ...
docs/official/   # m3.material.io snapshot (maintenance fact source; not shipped)
docs/audit/      # verification logs against official snapshots (not shipped)
```

## Commands

Run from the repository root:

```bash
python tools/check_links.py          # check all skill-internal md references resolve
python tools/package_skill.py        # build dist/m3e.zip from skills/m3e
python tools/audit.py                # self-audit skill + package
python skills/m3e/scripts/generate_theme.py --seed #6750A4 --output ./theme/
python skills/m3e/scripts/install_skill.py --assistant claude --home --dry-run
python tools/sync-docs/sync.py       # refresh docs/official/latest + diff.md
```

## Editing rules

- Keep `SKILL.md` concise; long specifications belong in `references/recipes/`.
- Add new reference files only for genuinely reusable specifications; link them from
  `SKILL.md` or `recipes/INDEX.md` so they are discoverable.
- Recipes: include variant status markers (✅ / ⚠️ / 🧪 / 🚫), token values from `*Tokens.kt`,
  runnable snippets, and cite official sources.
- Update the English mirror (`*.en.md`) together with any `references/m3e/*.md` change.
- Do not hardcode local absolute paths, usernames, or emails in repository files.
- Do not leave `dist/` or generated `theme/` output tracked.
