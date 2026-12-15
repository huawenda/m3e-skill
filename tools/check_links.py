#!/usr/bin/env python3
"""Verify that `*.md` references in the skill resolve inside the skill folder.

Only files inside `skills/m3e/` are scanned. A reference that escapes the skill
folder (for example `docs/...`, `app/...` or `../...`) is reported as broken:
the skill must stay self-contained after installation or packaging.

Skips references that are intentionally not files in this repo: the rules-mode
install targets (AGENTS.md, GEMINI.md, QWEN.md, .cursor/.clinerules/... ) and the
post-install path `m3e/SKILL.md`.

Usage:
    python tools/check_links.py
    python tools/check_links.py --skill-dir skills/m3e
"""
import argparse
import re
import sys
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parent.parent
DEFAULT_SKILL_DIR = REPO_ROOT / "skills" / "m3e"

SKIP_NAMES = {
    "AGENTS.md",
    "GEMINI.md",
    "QWEN.md",
    "SKILL.md",  # post-install path m3e/SKILL.md
}
SKIP_PARTS = (".clinerules/", ".continue/", ".github/", ".trae/", ".windsurf/", ".cursor/")


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument(
        "--skill-dir",
        default=str(DEFAULT_SKILL_DIR),
        help="skill folder to scan (default: skills/m3e)",
    )
    args = parser.parse_args()
    root = Path(args.skill_dir).resolve()

    if not (root / "SKILL.md").is_file():
        print(f"error: {root} does not look like a skill folder (SKILL.md missing)")
        return 1

    bad = []
    checked = 0

    for f in list(root.glob("*.md")) + list((root / "references").rglob("*.md")):
        text = f.read_text(encoding="utf-8")
        for m in re.finditer(r"`([A-Za-z0-9_\-./]+\.md)`", text):
            ref = m.group(1)
            if ref.startswith(("http", "androidx")) or ref == ".en.md":
                continue
            if ref.split("/")[-1] in SKIP_NAMES or any(p in ref for p in SKIP_PARTS):
                continue
            checked += 1
            cands = (root, root / "references", root / "references" / "m3e", f.parent)
            found = False
            for c in cands:
                resolved = (c / ref).resolve()
                try:
                    resolved.relative_to(root)
                except ValueError:
                    continue  # escapes the skill folder
                if resolved.is_file():
                    found = True
                    break
            if not found:
                bad.append(f"{f.relative_to(root)} -> {ref}")

    print(f"checked {checked} in-repo md refs against {root}")
    if bad:
        print("BROKEN:")
        for b in sorted(set(bad)):
            print("  ", b)
        return 1
    print("no broken refs")
    return 0


if __name__ == "__main__":
    sys.exit(main())
