# AGENTS.md

本仓库是 **M3E 参照工程**：给 AI 写 Material 3 Expressive 代码用的参照系，不是对外发布的组件库。

## 开始前

按顺序读，不要凭记忆补 API：

1. `skills/m3e/SKILL.md` — 技能入口：检索顺序、版本基线、停推 API 黑名单、硬规则
2. `skills/m3e/references/recipes/INDEX.md` — 实现规格覆盖表（组件 + 布局 + 图标 + 形状）
3. `docs/AI-GUIDE.md` — 按任务的检索路径与提交前自检清单

支持 skills 约定的 agent 可以直接把 `skills/m3e` 当作技能目录加载，入口仍是 `SKILL.md`。

## 三件资产

| 资产 | 位置 | 用途 |
| --- | --- | --- |
| 规则 | `skills/m3e/references/` | 组件选型、尺寸、错误黑名单，带官方出处 |
| 事实 | `docs/official/latest/md/` | 官网正文快照（108 页，基线 2026-12-08） |
| 参照实现 | `app/src/main/java/io/github/huawenda/m3e/sample/ui/lab/` | 布局实验台：六张卡把 margin / padding / gap / pane / 栅格 / 密度 / 触控目标画出来 |

规则引用事实，示例证明规则。规则与官方原文冲突时，**以 `docs/official/` 为准**，并回头修正规则。

## 硬规则

- 不确定就查，不要凭记忆补 API 签名。
- 组件不持有选中态：`selectedIds` 进、`onSelectionChange` 出。
- 自定义 Composable 的第一个可选参数是 `modifier: Modifier = Modifier`，并交给最外层容器。
- 库组件不硬编码文案，用参数传入。
- 版本绑死：material3 **1.5.0** / compileSdk **37** / AGP **9.1** / Gradle **9.3.1**。
  **不要**再加 `org.jetbrains.kotlin.android`（AGP 9.1 内置 Kotlin，会报 extension already registered）。
- 不要生成停推组件（AssistChip、SuggestionChip、SegmentedButton、SmallFAB、NavigationDrawer 等），
  清单见 `skills/m3e/SKILL.md` 的 Deprecated 一节。

## 命令

```bash
./gradlew assembleDebug          # app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest      # 注册表约束 + 选中逻辑纯函数
./gradlew lintDebug
python tools/sync-docs/sync.py   # 拉官网最新快照，输出 docs/official/latest/diff.md
```

## 约定

- 官方快照只提交 `md/` 与 `index.json`，`docs/official/**/json/` 已被 `.gitignore` 排除。
- 新增实验内容：在 `app/src/main/java/io/github/huawenda/m3e/sample/ui/lab/` 下建一个卡片文件，再在 `LayoutLabCards.kt` 里挂上；一张卡只讲一件事。
- 官方文档更新后：先跑 `sync.py` 看 `diff.md`，只改变化的页面，并同步 `skills/m3e/references/` 的口径。
- skill 自带版本号与 CHANGELOG：`skills/m3e/SKILL.md` 的 frontmatter、`skills/m3e/CHANGELOG.md`。
