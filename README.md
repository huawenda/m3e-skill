# m3e-skill

AI agent skill for **Material Design 3 Expressive (M3E)** on Android Jetpack Compose.

The skill is a self-contained folder: [`skills/m3e/`](skills/m3e/). Everything else in this
repository is maintenance material and is not part of the installable skill.

## Install

The full installation guide is in [`skills/m3e/README.md`](skills/m3e/README.md)
(Chinese: [`skills/m3e/README.zh-CN.md`](skills/m3e/README.zh-CN.md)).

Quick start — copy the skill folder to your assistant's skills directory:

```bash
# Claude Code (project-level: .claude/skills/m3e/)
cp -r skills/m3e ~/.claude/skills/m3e
```

Or run the installer script:

```bash
python skills/m3e/scripts/install_skill.py --assistant claude --home
```

Or use a release package: unpack `m3e.zip` and drop the `m3e/` folder into your skills directory.

## Repository layout

```
m3e-skill/
├── skills/m3e/          # the shippable skill (SKILL.md + references/ + assets/ + scripts/)
├── tools/               # maintainer scripts (links check, audit, packaging, doc sync)
├── docs/
│   ├── official/        # m3.material.io snapshot used as the source of truth
│   ├── audit/           # verification logs against official snapshots
│   └── REFACTORING.md   # repository restructuring plan and record
└── .github/workflows/   # skill checks on push / PR
```

Boundary rules:

- Nothing inside `skills/m3e/` may reference files outside the skill folder.
- Files that ship in the release zip come only from `skills/m3e/`.
- `docs/official/` and `tools/` are maintenance-only; they never enter the package.

## Maintenance

Run from the repository root:

```bash
python tools/check_links.py          # every *.md reference resolves inside skills/m3e/
python tools/package_skill.py        # build dist/m3e.zip
python tools/audit.py                # self-audit (frontmatter, required files, zip contents)
python tools/sync-docs/sync.py       # refresh docs/official/latest from m3.material.io
python tools/check_upstream.py --offline   # check recorded version pins
```

See [`tools/README.md`](tools/README.md) for all maintenance scripts.

### Refreshing the knowledge baseline

1. `python tools/sync-docs/sync.py` → read `docs/official/latest/diff.md`.
2. Update only the changed pages under `skills/m3e/references/`.
3. Update the baseline date in `skills/m3e/SKILL.md`, READMEs,
   `references/version-baseline.md`, and `tools/audit.py`.
4. Add a `CHANGELOG.md` entry and bump `metadata.version` in `SKILL.md`.
5. Run `tools/check_links.py`, `tools/package_skill.py`, `tools/audit.py`.

## Version baseline

- material3 **1.5.0** stable (1.6.0-alpha02 pre-release)
- Compose core **1.13.1** stable (1.14.0-alpha02 pre-release)
- Knowledge baseline: **2026-12-08** (official snapshot `2026-12-08_15-50-10`)

## License

Apache License 2.0 — see [`skills/m3e/LICENSE`](skills/m3e/LICENSE).
