#!/usr/bin/env python3
"""Heuristic M3E design-spec scanner for an Android Jetpack Compose project.

Read-only by default: it never modifies project files. It scans Kotlin sources
(and Gradle files for dependency hints) and reports candidate issues keyed by
the rule IDs in references/audit/checklist.md.

This is a *heuristic* helper, not a replacement for the full audit:
visual hierarchy, contrast, motion feel, accessibility semantics and adaptive
layout still need the manual/preview walkthrough in references/audit/workflow.md.

Usage:
    python scripts/audit_compose.py <project_dir>
    python scripts/audit_compose.py <project_dir> --format json
    python scripts/audit_compose.py <project_dir> --rules COL,COMP,LAYOUT
    python scripts/audit_compose.py <project_dir> --include-tests --fail-on major

Exit codes: 0 = scan completed (see --fail-on), 2 = usage/input error.
Standard library only (Python 3.8+).
"""

import argparse
import json
import os
import re
import sys
from pathlib import Path

BASELINE = '2026-12-08'

SKIP_DIRS = {
    '.git', '.gradle', 'build', '.idea', '.kotlin', 'node_modules',
    '__pycache__', '.cxx', 'generated', '.fleet',
}

MAX_FILE_BYTES = 2 * 1024 * 1024

SEVERITY_RANK = {'Blocker': 3, 'Major': 2, 'Minor': 1}

# (id, severity, regex, advice) — applied per Kotlin code line (comments stripped).
KOTLIN_RULES = [
    ('THEME-07', 'Blocker', re.compile(r'\bLocalMotionScheme\b'),
     'LocalMotionScheme was removed; use MaterialTheme.motionScheme'),
    ('COMP-02', 'Blocker',
     re.compile(r'\b(?:TopSearchBar|TonalToggleButton|RichTimePickerDialog|'
                r'rememberWithGapSearchBarState|WavyProgressIndicator|'
                r'standardMotionScheme|expressiveMotionScheme|ComponentOverride)\b'),
     'Renamed/removed API; see the rename table in SKILL.md'),
    ('COMP-03', 'Major', re.compile(r'\bSplitButton\s*\('),
     'There is no SplitButton composable; use SplitButtonLayout(leadingButton, trailingButton)'),
    ('COMP-01', 'Major',
     re.compile(r'\b(?:SegmentedButton|SingleChoiceSegmentedButtonRow|'
                r'MultiChoiceSegmentedButtonRow|BottomAppBar|MediumTopAppBar|'
                r'LargeTopAppBar|SmallFloatingActionButton|ModalNavigationDrawer|'
                r'PermanentNavigationDrawer|DismissibleNavigationDrawer|'
                r'ExtendedFloatingActionButton)\b'),
     'Retired by the M3E design system for new UI; see the replacement table in SKILL.md '
     '(ignore if intentionally maintaining legacy M3 / 1.4.0 UI)'),
    ('COMP-01', 'Major', re.compile(r'\b(?:NavigationBar|NavigationRail)\s*\('),
     'Baseline navigation component candidate; M3E uses ShortNavigationBar / WideNavigationRail '
     '(verify it is not a custom wrapper)'),
    ('THEME-01', 'Major', re.compile(r'(?<![\w])MaterialTheme\s*[\(\{]'),
     'Theme entry candidate: M3E UI should use MaterialExpressiveTheme'),
    ('COL-01', 'Major', re.compile(r'\bColor\s*\(\s*0x[0-9A-Fa-f]{6,8}\b'),
     'Hardcoded color; use MaterialTheme.colorScheme roles or a centralized theme definition'),
    ('COL-08', 'Major', re.compile(r'\bsurfaceTint\b'),
     'surfaceTint is deprecated; use elevation levels / surfaceContainer* roles'),
    ('RTL-01', 'Major',
     re.compile(r'\.(?:padding|offset)\s*\([^\n]*\b(?:left|right)\s*='),
     'Use start/end instead of left/right for RTL-safe padding/offset'),
    ('RTL-02', 'Major',
     re.compile(r'\bIcons\.(?:Filled|Outlined|Rounded|Sharp|TwoTone)\.'
                r'(?:ArrowBack|ArrowForward|Send|KeyboardArrowLeft|'
                r'KeyboardArrowRight|ExitToApp|Login|Logout|TrendingFlat|Reply|Forward)\b'),
     'Directional icon should use Icons.AutoMirrored.* for RTL'),
    ('TYPE-01', 'Major', re.compile(r'\bfontSize\s*=\s*\d+(?:\.\d+)?\.sp'),
     'Hardcoded fontSize candidate; prefer MaterialTheme.typography styles '
     '(legit in a centralized Type.kt)'),
    ('TYPE-05', 'Minor', re.compile(r'\bletterSpacing\s*=\s*-?\d+(?:\.\d+)?\.dp\b'),
     'letterSpacing must use sp, not dp'),
    ('CONTENT-01', 'Major',
     re.compile(r'\bText\s*\(\s*(?:text\s*=\s*)?"'),
     'Hardcoded user-facing string candidate; prefer stringResource(...)'),
    ('LAYOUT-01', 'Major', re.compile(r'\bscreenWidthDp\b'),
     'Do not compute breakpoints from screenWidthDp; use currentWindowAdaptiveInfoV2()'),
]

DYNAMIC_COLOR_RE = re.compile(r'\bdynamic(?:Light|Dark)ColorScheme\s*\(')
VERSION_GUARD_RE = re.compile(r'\bVERSION_CODES\.S\b|\bSDK_INT\b')
ICONS_IMPORT_RE = re.compile(r'^\s*import\s+androidx\.compose\.material\.icons\b', re.M)


def strip_kotlin_comments(text: str) -> str:
    """Blank out // and /* */ comments while preserving string literals and newlines."""
    out = []
    i = 0
    n = len(text)
    state = 'code'
    depth = 0
    while i < n:
        c = text[i]
        nxt = text[i + 1] if i + 1 < n else ''
        if state == 'code':
            if c == '/' and nxt == '/':
                out.append('  ')
                state = 'line'
                i += 2
            elif c == '/' and nxt == '*':
                out.append('  ')
                state = 'block'
                depth = 1
                i += 2
            elif text[i:i + 3] == '"""':
                out.append('"""')
                state = 'triple'
                i += 3
            elif c == '"':
                out.append(c)
                state = 'string'
                i += 1
            elif c == "'":
                out.append(c)
                state = 'char'
                i += 1
            else:
                out.append(c)
                i += 1
        elif state == 'line':
            if c == '\n':
                out.append('\n')
                state = 'code'
            else:
                out.append(' ')
            i += 1
        elif state == 'block':
            if c == '/' and nxt == '*':
                depth += 1
                out.append('  ')
                i += 2
            elif c == '*' and nxt == '/':
                depth -= 1
                out.append('  ')
                i += 2
                if depth == 0:
                    state = 'code'
            else:
                out.append('\n' if c == '\n' else ' ')
                i += 1
        elif state == 'triple':
            if text[i:i + 3] == '"""':
                out.append('"""')
                state = 'code'
                i += 3
            else:
                out.append(c)
                i += 1
        elif state == 'string':
            out.append(c)
            i += 1
            if c == '\\' and i < n:
                out.append(text[i])
                i += 1
            elif c == '\n':
                state = 'code'
            elif c == '"':
                state = 'code'
        elif state == 'char':
            out.append(c)
            i += 1
            if c == '\\' and i < n:
                out.append(text[i])
                i += 1
            elif c == "'":
                state = 'code'
    return ''.join(out)


def iter_files(root: Path, include_tests: bool):
    """Yield project files, skipping build/vendor dirs and optionally test sources."""
    for dirpath, dirnames, filenames in os.walk(root):
        dirnames[:] = sorted(d for d in dirnames if d not in SKIP_DIRS)
        for name in sorted(filenames):
            path = Path(dirpath) / name
            rel = path.relative_to(root).as_posix()
            if not include_tests:
                parts = rel.split('/')
                if 'test' in parts or 'androidTest' in parts:
                    continue
            yield path, rel


def rule_enabled(rule_id: str, prefixes):
    if not prefixes:
        return True
    return any(rule_id.upper().startswith(p) for p in prefixes)


def scan(root: Path, include_tests: bool, prefixes):
    findings = []
    seen = set()
    kotlin_files = 0
    gradle_files = 0
    first_dynamic = None
    first_icon_import = None
    gradle_texts = []  # (rel, text)
    icon_import_present = False
    version_guard_present = False
    extended_icons = None

    def add(rule_id, severity, rel, line, evidence, advice):
        if not rule_enabled(rule_id, prefixes):
            return
        key = (rule_id, rel, line)
        if key in seen:
            return
        seen.add(key)
        findings.append({
            'id': rule_id,
            'severity': severity,
            'file': rel,
            'line': line,
            'evidence': evidence.strip(),
            'message': advice,
        })

    for path, rel in iter_files(root, include_tests):
        try:
            if path.stat().st_size > MAX_FILE_BYTES:
                continue
        except OSError:
            continue

        if path.suffix == '.kt':
            kotlin_files += 1
            try:
                raw = path.read_text(encoding='utf-8', errors='replace')
            except OSError:
                continue
            stripped = strip_kotlin_comments(raw)
            raw_lines = raw.splitlines()
            lines = stripped.splitlines()
            for lineno, line in enumerate(lines, 1):
                if not line.strip():
                    continue
                evidence = raw_lines[lineno - 1] if lineno - 1 < len(raw_lines) else line
                for rule_id, severity, rx, advice in KOTLIN_RULES:
                    if rx.search(line):
                        add(rule_id, severity, rel, lineno, evidence, advice)
                if DYNAMIC_COLOR_RE.search(line) and first_dynamic is None:
                    first_dynamic = (rel, lineno, evidence)
            if VERSION_GUARD_RE.search(stripped):
                version_guard_present = True
            if ICONS_IMPORT_RE.search(stripped):
                icon_import_present = True
                if first_icon_import is None:
                    for lineno, line in enumerate(lines, 1):
                        if ICONS_IMPORT_RE.search(line):
                            first_icon_import = (
                                rel, lineno,
                                raw_lines[lineno - 1] if lineno - 1 < len(raw_lines) else line,
                            )
                            break
        elif path.name in ('build.gradle', 'build.gradle.kts', 'settings.gradle',
                           'settings.gradle.kts', 'libs.versions.toml',
                           'gradle.properties'):
            gradle_files += 1
            try:
                text = path.read_text(encoding='utf-8', errors='replace')
            except OSError:
                continue
            gradle_texts.append((rel, text))
            if 'material-icons-extended' in text and extended_icons is None:
                line = next((i for i, l in enumerate(text.splitlines(), 1)
                             if 'material-icons-extended' in l), 1)
                extended_icons = (rel, line)

    gradle_all = '\n'.join(t for _r, t in gradle_texts)

    if first_dynamic is not None and not version_guard_present:
        rel, line, evidence = first_dynamic
        add('THEME-03', 'Major', rel, line, evidence,
            'Dynamic color found without an SDK_INT / VERSION_CODES.S gate; '
            'dynamic color requires API 31+ with a custom fallback')

    if icon_import_present and 'material-icons-core' not in gradle_all:
        if first_icon_import is not None:
            rel, line, evidence = first_icon_import
            add('VER-04', 'Major', rel, line, evidence,
                'androidx.compose.material.icons imported but material-icons-core is not '
                'declared in Gradle files (not transitive since material3 1.4.0)')

    if extended_icons is not None:
        rel, line = extended_icons
        add('COMP-06', 'Minor', rel, line, 'material-icons-extended dependency',
            'material-icons-extended increases APK size; prefer Material Symbols, '
            'or keep R8/optimization enabled')

    findings.sort(key=lambda f: (-SEVERITY_RANK.get(f['severity'], 0), f['file'], f['line'], f['id']))
    return {
        'project': str(root),
        'baseline': BASELINE,
        'scanned': {'kotlin_files': kotlin_files, 'gradle_files': gradle_files},
        'findings': findings,
    }


def render_markdown(result):
    findings = result['findings']
    counts = {s: 0 for s in ('Blocker', 'Major', 'Minor')}
    for f in findings:
        counts[f['severity']] = counts.get(f['severity'], 0) + 1
    lines = [
        '# M3E Compose Audit (heuristic)',
        '',
        f"- Project: `{result['project']}`",
        f"- Scanned: {result['scanned']['kotlin_files']} Kotlin files, "
        f"{result['scanned']['gradle_files']} Gradle files",
        f"- Knowledge baseline: {result['baseline']}",
        '- Scope: static heuristic scan only. Visual hierarchy, contrast, motion feel, '
        'semantics and adaptive layout still need the manual/preview walkthrough in '
        '`references/audit/workflow.md`.',
        '',
        '## Summary',
        '',
        '| Severity | Count |',
        '| --- | --- |',
        f"| Blocker | {counts['Blocker']} |",
        f"| Major | {counts['Major']} |",
        f"| Minor | {counts['Minor']} |",
        '',
        '## Findings',
        '',
    ]
    if not findings:
        lines.append('No heuristic findings. Continue with the manual checklist.')
    else:
        lines += [
            '| ID | Severity | Location | Evidence | Guidance |',
            '| --- | --- | --- | --- | --- |',
        ]
        for f in findings:
            evidence = f['evidence'].replace('|', '\\|').strip()
            if len(evidence) > 120:
                evidence = evidence[:117] + '...'
            lines.append(
                f"| {f['id']} | {f['severity']} | `{f['file']}:{f['line']}` | "
                f"`{evidence}` | {f['message']} |"
            )
    lines += [
        '',
        'Rule details and manual follow-ups: `references/audit/checklist.md` '
        '(run from the skill root).',
        '',
    ]
    return '\n'.join(lines)


def main():
    parser = argparse.ArgumentParser(
        description='Heuristic M3E design-spec scanner for Compose projects (read-only).')
    parser.add_argument('project', nargs='?', default='.',
                        help='Compose project directory (default: current directory)')
    parser.add_argument('--format', choices=['md', 'json'], default='md',
                        help='output format (default: md)')
    parser.add_argument('--include-tests', action='store_true',
                        help='also scan src/test and src/androidTest')
    parser.add_argument('--rules', default='',
                        help='comma-separated rule prefixes or IDs, e.g. COL,COMP,LAYOUT-01')
    parser.add_argument('--fail-on', choices=['none', 'minor', 'major', 'blocker'],
                        default='none',
                        help='exit 1 when findings at or above this severity exist (default: none)')
    args = parser.parse_args()

    root = Path(args.project).resolve()
    if not root.is_dir():
        print(f'error: project directory not found: {root}', file=sys.stderr)
        return 2

    prefixes = [p.strip().upper() for p in args.rules.split(',') if p.strip()]
    result = scan(root, args.include_tests, prefixes)

    if args.format == 'json':
        print(json.dumps(result, ensure_ascii=False, indent=2))
    else:
        print(render_markdown(result))

    if args.fail_on != 'none' and result['findings']:
        threshold = SEVERITY_RANK[args.fail_on.capitalize()]
        if any(SEVERITY_RANK.get(f['severity'], 0) >= threshold for f in result['findings']):
            return 1
    return 0


if __name__ == '__main__':
    sys.exit(main())
