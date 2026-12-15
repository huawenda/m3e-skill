# Compose 设计规范审计流程

> 适用：对现有 Android Jetpack Compose 项目做 M3E 设计规范评审 / 审计。
> 输入：项目源码 + 目标说明（是否完整 M3E、目标屏幕清单）。
> 输出：带条目 ID、严重级别与证据的审计报告（模板见文末）。
> 默认**只读审计**：不直接改用户代码，除非用户要求修复。
> 规则来源：`checklist.md`、`../design/principles.md`、`../design/decision-guide.md`、
> `../recipes/`、`../design-tokens.md`、`../version-baseline.md`；官方依据 m3.material.io 与
> developer.android.com（快照 `2026-12-08_15-50-10`）。

## 0. 先确认目标和边界

1. **目标版本线**：完整 M3E（material3 1.5.0 stable / 1.6.0-alpha02）还是遗留 M3 / 1.4.0？
   这决定 COMP-01、SHAPE-02、TYPE-03 等条目是否适用（见 `checklist.md` 常见误报）。
2. **审计范围**：模块、屏幕/路由清单、公共组件库、主题层；明确不包含的范围（如性能、安全）。
3. **审计类型**：全量设计审计 / 仅布局审计（`../layout-checklist.md`）/ 仅主题与 token /
   迁移前检查。
4. **项目现状**：包名、Compose 与 material3 版本、是否用 BOM、是否用动态取色、最小 API。

不知道的信息不要猜：从 Gradle 文件与源码读取；确实读不到的列为「待确认」。

## 1. 收集项目画像（静态）

按顺序读取：

1. **构建文件**：`libs.versions.toml` / `build.gradle(.kts)` → material3 版本、Compose core
   版本、BOM、compileSdk、AGP、图标依赖 → 先查 `VER-*`。
2. **主题层**：`Theme.kt`、`Color.kt`、`Type.kt`、`Shape.kt`（或 `ui/theme/`）→
   `MaterialExpressiveTheme`、明暗 scheme、动态取色与回退、`MotionScheme`、自定义 typography /
   shapes → 查 `THEME-*`、`COL-*`、`TYPE-*`、`SHAPE-*`。
3. **导航与布局骨架**：Activity / NavHost、Scaffold、多栏脚手架、WindowSizeClass 读取方式
   → 查 `LAYOUT-*`。
4. **屏幕与组件清单**：逐屏记录使用的组件家族与自定义 Composable → 为第 3、4 步做准备。

## 2. 静态扫描（先拿高置信度问题）

用只读检索找明显违规（命令按项目实际情况调整；PowerShell / bash 均可）：

```bash
# 主题入口 / 主题 API
rg -n "MaterialTheme\b|MaterialExpressiveTheme|expressiveLightColorScheme|MotionScheme" --glob "*.kt"

# 已移除 / 改名 API 与淘汰组件
rg -n "LocalMotionScheme|TopSearchBar|TonalToggleButton|RichTimePickerDialog|WavyProgressIndicator|rememberWithGapSearchBarState|standardMotionScheme|expressiveMotionScheme|ComponentOverride" --glob "*.kt"
rg -n "SegmentedButton|SingleChoiceSegmentedButtonRow|MultiChoiceSegmentedButtonRow|BottomAppBar|MediumTopAppBar|LargeTopAppBar|SmallFloatingActionButton|ModalNavigationDrawer|PermanentNavigationDrawer|DismissibleNavigationDrawer" --glob "*.kt"
rg -n "NavigationBar\b|NavigationRail\b|ExtendedFloatingActionButton" --glob "*.kt"

# 硬编码颜色 / 尺寸 / 废弃 API
rg -n "Color\\(0x|surfaceTint|left\\s*=|right\\s*=" --glob "*.kt"
rg -n "\\b[0-9]+\\.dp\\b" --glob "*.kt"

# 自定义组件是否缺 modifier 参数（人工复核输出）
rg -n "fun [A-Z][A-Za-z0-9]*\\(" --glob "*.kt"

# 字符串是否硬编码在界面（人工复核输出）
rg -n "Text\\(\\s*\\"" --glob "*.kt"
```

注意：
- 检索结果要**逐条验证**再写进报告：不同上下文下 `NavigationBar` 可能是第三方组件，
  `40.dp` 可能是合法尺寸，`left/right` 出现在非布局代码中不算问题。
- 静态扫描只覆盖 `静态` 类条目；视觉层级、对比度、动效体验等必须进入第 3、4 步。
- 不要执行会修改项目或安装依赖的命令；只读检查即可。

## 3. 逐屏设计走查（人工 / 预览）

对每个范围内屏幕按以下维度过一遍 `checklist.md`：

| 维度 | 要看的点 | 主要条目 |
| --- | --- | --- |
| 层级与焦点 | 第一眼落在哪？主任务是否清晰？容器分组是否合理？ | CONTENT-02/04、COL-02/06 |
| 颜色 | 角色语义、配对、对比度、明暗主题、动态取色 | COL-01…08、A11Y-04 |
| 排版 | 字阶层级、`*Emphasized`、大字号、行宽 | TYPE-01…07 |
| 形状 | 圆角一致性与语义、形状库、形变 | SHAPE-01…05 |
| 动效 | MotionScheme、spatial/effects、减少动效、触觉 | MOTION-01…07 |
| 布局与自适应 | 5 档断点、pane、边距、导航、canonical | LAYOUT-01…09、`../layout-checklist.md` |
| 组件 | 淘汰组件、改名 API、变体状态、图标依赖 | COMP-01…08 |
| 状态 | 加载 / 空 / 错误、选择模式、手势、inset | STATE-01…06 |
| 无障碍 | 触控目标、语义、焦点、对比度 | A11Y-01…06 |
| RTL | start/end、AutoMirrored、不镜像例外 | RTL-01…04 |

视觉验证手段（与 `../layout-checklist.md` 一致，不靠「看起来对」）：

- **多尺寸预览**：`@Preview(widthDp = 412 / 700 / 1000 / 1300 / 1700)` 对应五档断点；
- **深色与动态色**：浅色 / 深色各看一遍，动态取色与回退各看一遍；
- **大字号**：系统字体 200% 检查截断与遮挡；
- **RTL**：切换伪语言 / RTL 语言检查镜像与例外；
- **减少动效**：打开系统「移除动画」检查动效降级；
- **Layout Inspector**：量真实 padding、pane 宽度、触控目标；
- **交互运行**：加载 / 空 / 错误 / 禁用 / 长按 / 多选 / 返回。

## 4. 分级、证据与判定

| 步骤 | 要求 |
| --- | --- |
| 定级 | 按 `checklist.md` 的 Blocker / Major / Minor；不要自行发明级别 |
| 证据 | 每条发现必须可复核：`file:line`、Git 路径、或 Preview / 截图 + 复现步骤 |
| 依据 | 引用条目 ID + 被引用的文件与章节（如 `recipes/layout.md` §2） |
| 去重 | 同一根因在多屏出现时合并为一条发现，列出所有受影响位置 |
| 误报检查 | 对照 `checklist.md`「常见误报与边界」逐条排除后再定稿 |
| 分级汇总 | 给出 Blocker / Major / Minor 数量与优先修复顺序 |

## 5. 报告输出

### 汇总

| 级别 | 数量 | 结论 |
| --- | --- | --- |
| Blocker | n | 是否阻塞发布 |
| Major | n | 主要偏差领域 |
| Minor | n | 打磨项 |

一句话结论：是否达到 M3E 设计规范（注明目标版本线与审计范围）。

### 发现列表

| ID | 级别 | 位置 | 问题与证据 | 影响 | 修复建议 | 依据 |
| --- | --- | --- | --- | --- | --- | --- |
| COL-01 | Major | `ui/home/HomeScreen.kt:42` | 直接使用 `Color(0xFF...)` 作为强调色 | 深色主题下对比度不足，且脱离主题 token | 改用 `MaterialTheme.colorScheme.primary` | `../design/decision-guide.md` §2.2 |
| LAYOUT-01 | Major | `MainActivity.kt:18` | 用 `LocalConfiguration.screenWidthDp` 判断断点 | 多窗口 / 折叠屏下布局错误 | 改用 `currentWindowAdaptiveInfoV2()` | `recipes/foundations.md` §1 |

（以上两行为示例，审计时替换为真实发现。）

### 未覆盖 / 待确认

列出因权限、缺少运行环境、无法查看视觉稿等原因未验证的条目，不要遗漏或写成「通过」。

### 修复建议顺序

1. 先修 Blocker（主题 / 版本 / 无障碍 / 布局失效）。
2. 再修高影响 Major（淘汰组件批量替换、断点与 canonical 布局、硬编码颜色）。
3. 最后处理 Minor 与持续治理（CI 校验、preview 覆盖、组件库收敛）。

## 6. 审计边界

- 本流程面向 **M3E 设计规范与实现一致性**，不是性能 / 安全 / 包体积审计。
- 不凭主观审美判定对错：每个结论都要能落到 `checklist.md` 条目或 `../design/principles.md` 的
  原则 / 战术。
- 无法静态或视觉确认的条目，标为「待确认」，不要臆测通过。
- 修复用户代码或生成补丁需另行征求用户同意；默认只输出报告与建议。
