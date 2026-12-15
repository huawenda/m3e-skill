# m3e-playground → m3e-skill 重构方案

> 状态：已执行（2026-12-15）；本文件保留为重构记录
> 日期：2026-12-15
> 目标：仓库只保留 **M3E Agent Skill** 及其维护资料，切掉组件库、示例 App、布局实验台与 Android 构建体系。

## 0. 已确认决策

| 项 | 决定 |
| --- | --- |
| 官方文档快照 | **保留在仓库** `docs/official/`（仅维护用，不进入 skill 发布包） |
| 仓库名 | **`m3e-skill`**（GitHub：`huawenda/m3e-skill`；本地目录同步改名） |
| 唯一发布物 | `skills/m3e/`，整个目录自包含，可复制安装或打包 |
| 排除项 | 不发版组件库、不维护示例 App、不保留 Layout 实验台、不保留 Android Gradle 工程 |

---

## 1. 审计结论（重构依据）

### 1.1 仓库当前混合了 5 种角色

1. Android 多模块工程：`app/`（Layout 实验台）、`m3e-core/`、`m3e-components/`、Gradle wrapper、Android CI
2. 可安装的 skill：`skills/m3e/`（SKILL.md + references + assets + scripts + README/CHANGELOG/LICENSE）
3. 规则/指引文档：`docs/AI-GUIDE.md`、`docs/LAYOUT-CHECKLIST.md`、`docs/LAYOUT-LAB.md`、`docs/ARCHITECTURE.md`
4. 事实快照与同步工具：`docs/official/`、`tools/sync-docs/sync.py`
5. 工作区级约定：根 `AGENTS.md`（已移至 `D:\Dev\materials\AGENTS.md`，工作区里显示为删除）

### 1.2 实测问题

| 问题 | 证据 |
| --- | --- |
| skill 引用外部文档，打包后坏链 | `python skills/m3e/scripts/check_links.py` 失败：`references/recipes/layout.md -> docs/LAYOUT-CHECKLIST.md` |
| 审计脚本依赖 cwd | `skills/m3e/audit_run.py` 写“Run from repository root”，实际 `ROOT = os.getcwd()` 且路径以 `references/` 开头；只在 `skills/m3e` 下运行才 69/69 通过 |
| 维护脚本混入发布目录 | `skills/m3e/scripts/` 同时含用户脚本与维护脚本，`package_skill.py` 靠 `EXCLUDE_RELATIVE` 硬编码排除 |
| 审计记录含本机绝对路径与已删内容 | `skills/m3e/references/AUDIT-2026-12-08.md:18` 含 `D:/Dev/materials/...`；`:103/:107/:125` 引用实验台卡片 |
| 发布文档与实际仓库不符 | `skills/m3e/PUBLISH.md` 写 `github.com/mfskys/M3E-Skills`、根目录 `python scripts/package_skill.py`、版本示例 `v1.7.0`（实际 skill 版本 1.9.0）；实际 remote 是 `huawenda/m3e-playground` |
| 基线日期漂移 | `SKILL.md` / README / `audit_run.py` 写知识基线 **2026-12-04**；官方快照与 `AUDIT-2026-12-08.md` 是 **2026-12-08** |
| 规范重复来源 | `docs/AI-GUIDE.md` 与 `SKILL.md` 都写检索顺序 / 硬规则 / 错误黑名单，且前者引用 `app/.../ui/lab` |
| 文档同步脚本会复制整个仓库 | `PUBLISH.md` §5 的 robocopy 源为 `$src = '<repo>'`，清理后会把 snapshots / tools 一并复制进技能目录 |

---

## 2. 目标架构

```
m3e-skill/
├── README.md                       # 仓库说明：skill 是什么、怎么安装、目录导航、维护入口
├── AGENTS.md                       # 维护者/agent 入口：边界规则、命令、修改流程（重写）
├── .gitignore                      # Python / IDE / dist / docs/official/**/json
├── .gitattributes                  # 保留 * text=auto eol=lf、*.bat/*.cmd crlf
├── .github/
│   └── workflows/
│       └── skill-check.yml         # check_links + package + audit（替代 android.yml）
│
├── skills/
│   └── m3e/                        # ★ 唯一发布物（self-contained）
│       ├── SKILL.md                # 唯一 agent 入口（frontmatter name: m3e）
│       ├── references/
│       │   ├── ...（现有参考文件）
│       │   ├── layout-checklist.md # ← 由 docs/LAYOUT-CHECKLIST.md 迁入
│       │   └── recipes/...
│       ├── assets/templates/
│       ├── scripts/                # 只保留用户脚本
│       │   ├── generate_theme.py
│       │   └── install_skill.py
│       ├── README.md
│       ├── README.zh-CN.md
│       ├── CHANGELOG.md
│       ├── CONTRIBUTING.md
│       ├── PUBLISH.md
│       ├── LICENSE
│       └── .gitignore
│
├── tools/                          # 维护脚本，不进入发布包
│   ├── audit.py                    # ← skills/m3e/audit_run.py
│   ├── package_skill.py            # ← skills/m3e/scripts/package_skill.py
│   ├── check_links.py              # ← skills/m3e/scripts/check_links.py
│   ├── check_upstream.py           # ← skills/m3e/scripts/check_upstream.py
│   ├── extract_rules.py            # ← skills/m3e/scripts/extract_rules.py
│   ├── grab_tokens.py              # ← skills/m3e/scripts/grab_tokens.py
│   ├── sync-docs/sync.py           # 原地保留（路径按仓库根计算）
│   └── README.md                   # 维护脚本用法（可选，建议加）
│
└── docs/                           # 仅维护资料
    ├── official/                   # 官网快照（保持现状）
    │   ├── latest/{md/,index.json,prev-index.json,diff.md}
    │   └── 2026-12-08_15-50-10/index.json
    ├── audit/
    │   └── AUDIT-2026-12-08.md     # ← 从 skill references 迁出并清洗
    ├── REFACTORING.md              # 本文档
    └── （新增）发布时间线/维护说明如需要
```

### 边界规则（写入根 README 与 AGENTS.md）

1. `skills/m3e/` 内只能引用自身相对路径；禁止出现 `docs/`、`tools/`、`app/`、`../` 等仓库外引用。
2. `skills/m3e/scripts/` 只放最终用户会运行的脚本；维护/校验/打包脚本全部放 `tools/`。
3. 所有脚本用 `__file__` 或显式参数定位目录，**不依赖调用时的 cwd**。
4. `docs/official/` 是事实来源，只用于维护核对，不进入 zip / install。
5. 版本号唯一来源：`skills/m3e/SKILL.md` frontmatter + `skills/m3e/CHANGELOG.md`。
6. 官方快照更新流程：`python tools/sync-docs/sync.py` → 看 `docs/official/latest/diff.md` → 改 `skills/m3e/references/` → 更新基线日期 → `audit`。

---

## 3. 文件级变更清单

### 3.1 删除（`git rm -r`，git 历史保留）

| 路径 | 原因 |
| --- | --- |
| `app/` | Layout 实验台示例 App |
| `m3e-core/` | 组件库主题模块 |
| `m3e-components/` | 组件库组件模块 |
| `build.gradle.kts`、`settings.gradle.kts`、`gradle.properties`、`gradle/`、`gradlew`、`gradlew.bat`、`local.properties` | Android 构建体系 |
| `.kotlin/`、`.gradle/`、`build/`、`*/build/`、`.idea/` | 构建/IDE 缓存（本地未跟踪文件直接删除） |
| `.github/workflows/android.yml` | Android CI，替换为 `skill-check.yml` |
| `tools/run-emulator.bat` | 模拟器启动脚本 |
| `docs/LAYOUT-LAB.md` | 实验台文档 |
| `docs/ARCHITECTURE.md` | 组件库时代架构评审，已失效 |
| `docs/AI-GUIDE.md` | 与 `SKILL.md` 重复且引用已删除的 App；先合并独有内容再删（见 §4） |

> 工作区外（`D:\Dev\materials\`）的 `.screenshots/`、`m3-official-docs/` 属于实验台/旧快照残留，确认后另行清理。

### 3.2 移动 / 迁移

| 原路径 | 新路径 | 说明 |
| --- | --- | --- |
| `docs/LAYOUT-CHECKLIST.md` | `skills/m3e/references/layout-checklist.md` | 成为 skill 内运行时参考；修改其中对 `skills/m3e/references/recipes/layout.md` 的引用为 `recipes/layout.md` |
| `skills/m3e/references/AUDIT-2026-12-08.md` | `docs/audit/AUDIT-2026-12-08.md` | 维护记录，不随包发布；清洗绝对路径与实验台条目；同时从 `SKILL.md` 资源列表移除 |
| `skills/m3e/audit_run.py` | `tools/audit.py` | 维护脚本 |
| `skills/m3e/scripts/package_skill.py` | `tools/package_skill.py` | 维护脚本 |
| `skills/m3e/scripts/check_links.py` | `tools/check_links.py` | 维护脚本 |
| `skills/m3e/scripts/check_upstream.py` | `tools/check_upstream.py` | 维护脚本 |
| `skills/m3e/scripts/extract_rules.py` | `tools/extract_rules.py` | 维护脚本 |
| `skills/m3e/scripts/grab_tokens.py` | `tools/grab_tokens.py` | 维护脚本 |
| `tools/sync-docs/sync.py` | 原地保留 | 已正确以仓库根为 `ROOT`，只更新文档即可 |

保留在 `skills/m3e/scripts/`：`generate_theme.py`、`install_skill.py`。

### 3.3 保留并修改（详见 §4 §5）

- 根 `README.md`（重写）
- 根 `AGENTS.md`（重写为新仓库维护入口）
- `.gitignore`、`.gitattributes`（精简）
- `.github/workflows/skill-check.yml`（新建）
- `skills/m3e/SKILL.md`、`README.md`、`README.zh-CN.md`、`CONTRIBUTING.md`、`PUBLISH.md`、`CHANGELOG.md`
- `skills/m3e/references/recipes/layout.md`、`version-baseline.md` 等
- `docs/official/`（内容不动，仅保留）

---

## 4. 文档与引用修改明细

### 4.1 skill 内坏链与外部引用

| 文件 | 修改 |
| --- | --- |
| `skills/m3e/references/recipes/layout.md:409` | `docs/LAYOUT-CHECKLIST.md` → `references/layout-checklist.md` |
| `skills/m3e/references/layout-checklist.md` | 头部“规则依据”改为 `recipes/layout.md`；确保不引用仓库外路径 |
| `skills/m3e/SKILL.md`（Resources 末尾） | 删除 `references/AUDIT-2026-12-08.md` 条目（已移至 `docs/audit/`） |
| `skills/m3e/references/AUDIT-2026-12-08.md` | 删除本机绝对路径 `D:/Dev/materials/...`；删除/改写 `m3e-playground` 实验台与 `tools/sync-docs` 运行细节（改为指向 `docs/official/` 与 `tools/` 的维护说明） |
| `skills/m3e/README.md`、`README.zh-CN.md` | 技能结构树去掉 `package_skill.py`；可按需在 `references/` 列出 `layout-checklist.md`；更新脚本说明 |
| `skills/m3e/CONTRIBUTING.md` | 命令改为从仓库根执行：`python tools/audit.py`、`python tools/package_skill.py`、`python tools/check_links.py`；主题生成命令写 `python skills/m3e/scripts/generate_theme.py ...` |
| `skills/m3e/PUBLISH.md` | 仓库地址统一为 `https://github.com/huawenda/m3e-skill`；打包命令 `python tools/package_skill.py`；dist 路径为仓库根 `dist/m3e.zip`；版本示例从 `v1.7.0` 更新为当前版本（见 §6）；§5 同步到本地改为：① `install_skill.py` 安装或解压 zip；② 如用 robocopy，源目录必须是 `<repo>\skills\m3e`，排除 `__pycache__` 等 |

### 4.2 合并 `docs/AI-GUIDE.md` 的独有内容再删除

`SKILL.md` 已覆盖检索顺序、停推清单的大部分；以下条目目前只在 `AI-GUIDE.md` 中出现，需并入 `SKILL.md`（建议新增一个 `## Project integration rules` 或并入 `## Deprecated` 表）：

1. 状态外提：组件不持有选中态（`selectedIds` 进、`onSelectionChange` 出）
2. `Modifier` 必传：自定义 Composable 第一个可选参数 `modifier: Modifier = Modifier` 并交给最外层容器
3. 文案外部化：组件不硬编码文案，用参数传入
4. `AppBarWithSearch(state, inputField) { 结果 }` 错误：第 3 个位置参数是 `SearchBarScrollBehavior?`，无 content slot；结果放 `Expanded*SearchBar` 或页面正文
5. `Modifier.surfaceTint` / 手工 tint 叠色 → `tonalElevation` 或 `surfaceContainer*`
6. `Icons.Filled.GridView`（app 内）→ 仅用 `material-icons-core`，或显式加 extended 依赖（约 10 MB 进 APK）
7. 小按钮 `contentPadding` 24dp → 16dp
8. `Text("业务文案")` → 参数传入 / `stringResource`

合并完成后删除 `docs/AI-GUIDE.md`。

### 4.3 根文档重写

- `README.md`：仓库定位（M3E Agent Skill）→ 安装方式（引用 `skills/m3e/README*.md`）→ 目录结构 → 维护命令（`tools/`）→ 官方快照说明 → License / 来源说明。
- `AGENTS.md`（新建/恢复）：给 agent 的维护规则，包含 §2 边界规则、命令、修改流程、官方文档同步规则、禁止项。
- `tools/README.md`（可选）：列出每个维护脚本用途与用法。

---

## 5. 脚本改造明细

### 5.1 通用约定

- 所有 `tools/*.py` 以脚本自身位置推导仓库根：`REPO_ROOT = Path(__file__).resolve().parent.parent`；skill 目录默认 `REPO_ROOT / "skills" / "m3e"`。
- 支持从任意 cwd 运行；命令行可用 `--skill-dir` / `--out` 覆盖。
- 顶层 docstring 与 usage 改成新路径。

### 5.2 各脚本

| 脚本 | 需要改动 |
| --- | --- |
| `tools/check_links.py` | `ROOT` 改为 `REPO_ROOT / "skills" / "m3e"`；只扫描 skill 目录内 `*.md` 与 `references/**/*.md`；若引用指向 `docs/`、`app/`、`../` 等 skill 外路径直接判 broken；保留 SKIP_NAMES / SKIP_PARTS |
| `tools/audit.py` | 用 `SKILL_ROOT` 定位所有读取；不再要求 `scripts/package_skill.py` 在 skill 内（改为检查 `tools/package_skill.py` 存在或移除该检查）；zip 路径默认 `REPO_ROOT / "dist" / "m3e.zip"`，支持 `--dist`；`KNOWLEDGE_BASELINE` 更新为 `2026-12-08`；PUBLISH.md 检查从 `SKILL_ROOT / "PUBLISH.md"` 读取 |
| `tools/package_skill.py` | `--source` 默认 `REPO_ROOT / "skills" / "m3e"`；`--out` 默认 `REPO_ROOT / "dist"`；移除或精简 `EXCLUDE_RELATIVE`（维护脚本已不在 skill 内）；输出内容不变：`m3e/SKILL.md + references/ + assets/ + scripts/ + README/CHANGELOG/LICENSE` |
| `tools/check_upstream.py` | 当前 `ROOT = ...parent.parent` 在移到 `tools/` 后会错误指向仓库根；改为 `SKILL_ROOT = REPO_ROOT / "skills" / "m3e"`，`BASELINE = SKILL_ROOT / "references" / "version-baseline.md"` |
| `tools/extract_rules.py` | 确认无硬编码相对路径；文档说明输入输出参数 |
| `tools/grab_tokens.py` | 仅用临时缓存目录，无仓库路径依赖，确认即可 |
| `tools/sync-docs/sync.py` | 保持在 `tools/sync-docs/`；`ROOT` 计算仍为仓库根（三层 dirname）；文档示例已为 `python tools/sync-docs/sync.py` |
| `skills/m3e/scripts/install_skill.py` | 无需改源码（`SOURCE = script.parent.parent` 仍指向 skill 根）；验证 `SHIP_FILES`/`SHIP_DIRS` 在新结构下仍正确；建议 REQUIRED 增加 `references/recipes/INDEX.md`、`references/layout-checklist.md`（或保持现状） |
| `skills/m3e/scripts/generate_theme.py` | 无改动 |

> 注意：`audit_run.py` 中 zip 检查会读取 `dist/m3e.zip` 并断言 zip 内 `scripts/generate_theme.py` 存在等；移动后需保证 audit 仍能找到 zip（CI 先 package 再 audit，或 audit 跳过并单独跑 package 校验）。

---

## 6. 版本与基线统一

当前不一致：

- `skills/m3e/SKILL.md` frontmatter / 描述 / README（中英）/ `audit_run.py` 写 **2026-12-04**
- 官方快照与 `AUDIT-2026-12-08.md` 为 **2026-12-08_15-50-10**
- `skills/m3e/CHANGELOG.md` 顶部 `1.9.0 - 2026-12-04`

计划：

1. 全局知识基线改为 **`2026-12-08`**：
   - `SKILL.md` frontmatter 的 `compatibility` 文本、`description` 文本、`metadata.baseline`
   - `README.md` / `README.zh-CN.md` 中所有 `2026-12-04`
   - `tools/audit.py` 的 `KNOWLEDGE_BASELINE`
   - `references/version-baseline.md` 顶部基线日期（如有）
   - `references/m3e/*.md` 内的 “核对 2026-10-23” 属于各文件自身核对来源，可保留；不要与全局基线混淆
2. 在 `CHANGELOG.md` 顶部新增一条版本记录（日期 2026-12-15）：
   - 建议版本 **`1.9.1`**（仅修正/重构与基线对齐；若希望把 AI-GUIDE 合入视为小功能则用 `1.10.0`，执行时二选一并同步 `SKILL.md` 的 `metadata.version`）
   - 内容：skill-only 仓库重构、layout-checklist 迁入 references、审计记录移出发布物、基线对齐 2026-12-08、脚本路径固定
3. 更新 `PUBLISH.md` 中的版本示例为最新版本号。

---

## 7. CI 设计

删除 `.github/workflows/android.yml`，新增 `.github/workflows/skill-check.yml`：

```yaml
name: skill-check
on:
  push:
    branches: [main]
  pull_request:
  workflow_dispatch:

jobs:
  check:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-python@v5
        with:
          python-version: '3.12'
      - name: Check skill links
        run: python tools/check_links.py
      - name: Package skill
        run: python tools/package_skill.py
      - name: Audit skill
        run: python tools/audit.py
      - name: Upload package
        uses: actions/upload-artifact@v4
        with:
          name: m3e-skill-zip
          path: dist/m3e.zip
```

验收：CI 全绿，且 `dist/m3e.zip` 内不含 `docs/`、`tools/`、`audit.py`、`package_skill.py`、`check_links.py` 等维护文件。

---

## 8. 仓库外配套变更（工作区级）

1. **GitHub 仓库改名**：`huawenda/m3e-playground` → `huawenda/m3e-skill`
   - GitHub 设置里改名后旧 URL 会重定向；本地执行：
     `git remote set-url origin https://github.com/huawenda/m3e-skill.git`
2. **本地目录改名**：`D:\Dev\materials\m3e-playground` → `D:\Dev\materials\m3e-skill`
3. **更新 `D:\Dev\materials\AGENTS.md`**：
   - 路径 `m3e-playground/` → `m3e-skill/`
   - 删除“参照实现 / 布局实验台 (`app/.../ui/lab`)”资产行与 `./gradlew` 命令
   - 改为 skill 目录说明、维护命令（`python tools/...`）、保留 NetScope 小节不变
   - 同步“通用硬规则”中仍适用的规则（它们现在主要服务 NetScope，不再指向 m3e-playground）
4. **工作区残留清理**：删除 `D:\Dev\materials\.screenshots\`、`D:\Dev\materials\m3-official-docs\`（确认无其他项目引用后）
5. 注意：父目录 `AGENTS.md` 不在本仓库 git 管理内，改动不会随仓库提交。

---

## 9. 执行步骤（操作清单）

1. **打备份 tag**（保留回滚点）：
   ```bash
   git tag pre-skill-only
   git push origin pre-skill-only   # 或仅本地 tag
   ```
2. **移动文件**：按 §3.2 用 `git mv` 迁移；新建 `docs/audit/` 与 `tools/` 目标目录。
3. **修改引用**：按 §4.1 §4.2 更新 `layout.md`、`layout-checklist.md`、`SKILL.md`、README、CONTRIBUTING、PUBLISH；合并 `AI-GUIDE.md` 独有规则后删除它。
4. **改造脚本**：按 §5 修改 6 个维护脚本，确保从仓库根与任意目录都能运行。
5. **删除 Android 资产**：按 §3.1 执行 `git rm -r`，删除本地缓存目录，精简 `.gitignore` / `.gitattributes`。
6. **文档重写**：根 `README.md`、`AGENTS.md`、新增 `tools/README.md`（可选）。
7. **基线/版本统一**：按 §6 更新基线日期与 CHANGELOG 版本。
8. **替换 CI**：按 §7 新增 workflow 并删除 `android.yml`。
9. **本地验证**（见 §10）。
10. **仓库改名/目录改名/remote 更新**：按 §8 执行。
11. **提交**：建议拆成可审计的提交：
    - `docs: add refactoring plan`
    - `refactor: make repository skill-only`（移动+删除+脚本路径）
    - `docs: align skill docs, paths and baseline`
    - `ci: replace android workflow with skill checks`
12. 首次 push 后确认 GitHub Actions 通过，打发布 tag（如 `v1.9.1`）并按 `PUBLISH.md` 发布。

---

## 10. 验证与验收标准

### 10.1 命令验证

在仓库根目录执行：

```bash
python tools/check_links.py          # 期望：checked N in-repo md refs / no broken refs
python tools/package_skill.py        # 期望：Packaged N files → dist/m3e.zip
python tools/audit.py                # 期望：SUMMARY 全部 passed，0 failed（含 zip 检查）
python skills/m3e/scripts/install_skill.py --target ./tmp-skills --dry-run
```

### 10.2 静态检查

```bash
# skill 内不应再出现仓库外路径、旧模块名、旧 remote、本机路径
grep -rn -E '(docs/|tools/|app/|m3e-core|m3e-components|LAYOUT-LAB|m3e-playground|mfskys|D:/Dev|/Users/|C:\\\\)' skills/m3e
# 期望：无匹配（README 中的安装示例路径除外）

# 根目录不应残留 Android 工程文件
ls app m3e-core m3e-components gradlew settings.gradle.kts 2>/dev/null
# 期望：均不存在
```

### 10.3 zip 内容验收

解压 `dist/m3e.zip` 后应只有：

```
m3e/
├── SKILL.md
├── README.md
├── README.zh-CN.md
├── CHANGELOG.md
├── LICENSE
├── references/   # 含 layout-checklist.md；不含 AUDIT-2026-12-08.md
├── assets/
└── scripts/      # 只有 generate_theme.py + install_skill.py
```

### 10.4 功能验收

- [ ] `audit.py` 无论 cwd 在哪都能找到 `skills/m3e` 与 `dist/m3e.zip`
- [ ] `check_links.py` 零 broken，且能拦截指向 skill 外的引用
- [ ] 安装后的 skill（拷贝目录或解压 zip）中所有 `references/...` 路径可解析
- [ ] 基线日期 2026-12-08 在 SKILL/README/audit/version-baseline 一致
- [ ] `PUBLISH.md` 的仓库地址、脚本路径、版本示例与实际一致
- [ ] CI 通过，无 Android 构建步骤

---

## 11. 风险与回滚

| 风险 | 缓解 |
| --- | --- |
| 删除文件后误删仍有价值内容 | 先打 `pre-skill-only` tag；git history 完整保留；删除前确认 `AI-GUIDE.md` 独有规则已合入 |
| 脚本路径改动导致维护命令失效 | 所有脚本统一 `__file__` 定位 + 支持参数；在 README/CONTRIBUTING/PUBLISH 同步命令 |
| `audit.py` / `package_skill.py` 的 zip 检查顺序依赖 | CI 与文档统一顺序：package → audit；本地验证按 §10.1 |
| 仓库改名后旧链接 | GitHub 自动重定向；更新本地 remote、工作区 AGENTS；文档内统一新地址 |
| 官方快照被误打进包 | `package_skill.py` 白名单只从 `skills/m3e/` 取文件，且 audit 可加断言 zip 不含 `docs/` |
| `docs/official` 维护工具与新路径不兼容 | `sync-docs/sync.py` 保持位置；只核对 `ROOT` 计算不变 |

**回滚**：`git reset --hard pre-skill-only`（或 revert 重构提交）；工作区外改动（目录改名、remote、父 AGENTS）手动还原。

---

## 12. 待确认的小项（执行前一并定）

1. CHANGELOG 版本号：推荐 `1.9.1`（或 `1.10.0`，若把 AI-GUIDE 合入视为新内容）。
2. 是否在 `tools/` 下补一份 `tools/README.md`（推荐补，方便查找维护命令）。
3. `docs/audit/AUDIT-2026-12-08.md` 是留在仓库维护文档，还是直接删除只保留 git 历史（推荐保留并清洗）。
4. 仓库改名后是否保留工作区父级 `AGENTS.md` 的 NetScope 小节（推荐保留，只改 m3e 部分）。

---

## 13. 执行记录（2026-12-15）

- 已创建本地备份 tag：`pre-skill-only`（未推送）。
- 已执行 §3 的删除/移动：Android 模块、Gradle 文件、旧文档与旧 CI 全部移除；`skills/m3e/` 收拢为唯一发布物。
- 已按 §5 改造维护脚本并移至 `tools/`；`check_links`、`package_skill`、`audit`（90/90）全部通过。
- 已按 §6 将知识基线统一为 `2026-12-08`，CHANGELOG 新增 `1.9.1`（2026-12-15）。
- 已按 §7 用 `skill-check.yml` 替换 Android CI。
- GitHub 仓库已改名为 `huawenda/m3e-skill`，本地 `origin` 已更新。
- 工作区父级 `AGENTS.md` 已重写为仅保留 M3E Skill 内容；`.screenshots/`、`m3-official-docs/` 已清理。
- 本地文件夹改名（`m3e-playground` → `m3e-skill`）需在关闭占用该目录的会话后手动完成。
