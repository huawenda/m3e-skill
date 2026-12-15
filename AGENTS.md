# AGENTS.md

本仓库是单一用途的 **M3E Agent Skill** 项目（GitHub `huawenda/m3e-skill`）。唯一发布物是
`skills/m3e/` 目录（可安装 / 可打包）；目录之外的都是仓库维护资料。

## 入口

1. 读 `skills/m3e/SKILL.md` —— 技能入口（触发描述、工作流、API 规则；支持 skills 约定的 agent 可直接把 `skills/m3e` 当技能目录加载）。
2. 读 `skills/m3e/references/recipes/INDEX.md` —— 实现规格覆盖索引。
3. 读 `skills/m3e/references/layout-checklist.md` —— 布局自查清单。
4. 读 `tools/README.md` —— 维护命令及各脚本的输入输出。
5. 官方事实快照：`docs/official/latest/md/`（基线 `2026-12-08_15-50-10`）。
6. 核对记录：`docs/audit/`。

## 硬性规则

- **技能自包含**：`skills/m3e/` 下的文件只能引用 `skills/m3e/` 内部的路径；绝不要从 skill 内引用 `docs/`、`tools/`、`app/` 或 `../`。
- **不要在本仓库新增 Android/Gradle 模块** —— 这里只有文档和脚本。
- **单一事实来源**：官方站点快照位于 `docs/official/`，规则位于 `skills/m3e/references/`；两者冲突时以官方快照为准，并回头修正 `skills/m3e/references/`。
- **先核实再下结论**：API 签名与 token 值取自 `references/`（其引用官方来源），不要凭记忆补 API。
- **版本号**：修改 `skills/m3e/SKILL.md` 的 `metadata.version`，并在 `skills/m3e/CHANGELOG.md` 添加记录（两者是版本号与变更记录的唯一来源）。
- **基线日期**：`SKILL.md`、skill READMEs、`references/version-baseline.md` 与 `tools/audit.py` 四处保持一致的知识基线日期。
- **维护脚本**：路径必须从脚本自身位置（`__file__`）或显式 CLI 参数解析，绝不依赖当前工作目录。

## 目录结构

```
skills/m3e/      # 可发布技能：SKILL.md、references/、assets/、scripts/（仅用户脚本）
tools/           # 维护脚本：audit、package、check_links、check_upstream、sync-docs、...
docs/official/   # m3.material.io 快照（维护事实来源，不发布）
docs/audit/      # 对照官方快照的核对记录（不发布）
```

## 命令

在仓库根目录执行：

```bash
python tools/check_links.py          # 校验 skill 内 md 引用都在 skill 内可解析
python tools/package_skill.py        # 打包 skills/m3e → dist/m3e.zip
python tools/audit.py                # 自检（frontmatter / 必需文件 / 发布包）
python skills/m3e/scripts/generate_theme.py --seed #6750A4 --output ./theme/
python skills/m3e/scripts/install_skill.py --assistant claude --home --dry-run
python tools/sync-docs/sync.py       # 拉官网最新快照，输出 docs/official/latest/diff.md
```

## 编辑约定

- `SKILL.md` 保持精简；长规格放到 `references/recipes/`。
- 只为真正可复用的规格新增 reference 文件；从 `SKILL.md` 或 `recipes/INDEX.md` 链接，保证可发现。
- Recipes：包含变体状态标记（✅ / ⚠️ / 🧪 / 🚫）、来自 `*Tokens.kt` 的 token 值、可运行代码片段，并引用官方来源。
- 修改 `references/m3e/*.md` 时，同步更新英文镜像 `*.en.md`。
- 官方快照只提交 `md/` 与 `index.json`；`docs/official/**/json/` 已被 `.gitignore` 排除。
- 官方文档更新后：先跑 `python tools/sync-docs/sync.py` 看 `diff.md`，只改变化页面并同步 `skills/m3e/references/` 与全局基线日期。
- 仓库内文档不要写本机绝对路径、用户名或真实邮箱。
- 不要将 `dist/` 或生成的 `theme/` 输出纳入版本跟踪。
