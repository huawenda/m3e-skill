# M3E 设计决策指南（从意图到 Token）

> 用途：把设计意图翻译成正确的颜色角色、排版样式、形状、动效与组件，避免「看起来对」。
> 用法：先读 `principles.md` 确定层级与手段，再在本文件查对应小节选 token / 组件；
> 审计时配合 `../audit/checklist.md` 的条目 ID。
> 数据来源：`../design-tokens.md`、`../recipes/`、`../components-catalog.md`、
> `../m3e/` 笔记与官方 m3.material.io / developer.android.com 文档（快照 `2026-12-08_15-50-10`）。
> **冲突时**：数值与签名以 `../recipes/` 与 `../design-tokens.md` 为准，本文件只做决策导航，不复制数值。

## 1. 怎么用 & 优先级

1. 先决定「这块内容有多重要」（层级）。
2. 再按本文件选择颜色角色 → 排版样式 → 形状 → 动效 → 组件。
3. 最后用 `../audit/checklist.md` 验收。

数据优先级（与 `../recipes/INDEX.md` 一致）：`*Tokens.kt` 常量 > 组件源码签名 >
官方规范页设计意图 > 官方 sample。

---

## 2. 色彩与表面（COL / THEME）

### 2.1 按层级选表面角色

`surfaceContainer*` 取代了旧的 elevation overlay 体系，按**显著度**选，而不是按阴影高度选
（见 `../design-tokens.md` §1.1、`../design-research.md` §3）：

| 层级意图 | 角色 | 说明 |
| --- | --- | --- |
| 最低显著度背景 | `surfaceDim` | 最低显著度的表面 |
| 基础表面 | `surface` | 应用底色、页面底层 |
| 内容组 / 卡片默认层 | `surfaceContainer` | 卡片的默认层 |
| 低 / 高显著度容器 | `surfaceContainerLow` / `surfaceContainerHigh` | 同一页面的不同强调层 |
| 最低 / 最高层 | `surfaceContainerLowest` / `surfaceContainerHighest` | 模态、嵌套容器、最强调组 |
| 高显著度表面 | `surfaceBright` | 最亮 / 最突出的内容区域 |

规则：
- **同一层级的容器使用同一个角色**；不要同层混用不同 container 角色。
- 最强调的内容用更大的留白 + 更亮的表面映射（`principles.md` 战术 4）。
- 容器色必须与对应的 `on*` 内容色成对使用（例如 `primaryContainer` + `onPrimaryContainer`）。

### 2.2 按语义选颜色角色

（详见 `../design-tokens.md` §1.4）

| 设计意图 | 角色 | 备注 |
| --- | --- | --- |
| 主操作 / 高强调 | `primary` | Filled Button、激活态 |
| 次要操作 / 低强调交互 | `secondary` | 过滤 chip、次要按钮 |
| 强调 / 平衡对比 | `tertiary` | 可用于特定高光元素 |
| 错误 / 破坏性操作 | `error` | 只用于错误语义 |
| 卡片 / 对话框 / 面板 | `surfaceContainer*` | 按显著度选择 |
| 明暗主题下必须不变的元素（品牌、插画） | `*Fixed` 角色 | M3E 新增；普通内容不要用 |
| 分隔 / 描边 | `outline` / `outlineVariant` | 至少满足对比要求；优先用留白分组 |

不要：
- 用 `surfaceTint`（已废弃，见 `../design-tokens.md` §5）。
- 用 `tertiaryContainer` 配 `primaryContainer` 一类不配对组合（对比度不足，见
  `../version-baseline.md` §2）。

### 2.3 动态取色与对比度

- 动态取色只在 **API 31+** 可用，必须提供自定义回退（见 `../recipes/foundations.md` 与
  `../compose-patterns.md`）。
- Android 16 支持 Default / Medium / High 三档对比度（见 `../design-tokens.md` §1.3）。
- 文本对比度：正文 ≥ 4.5:1，大字与图形 ≥ 3:1（`../recipes/foundations.md` §5）。

→ 审计：`../audit/checklist.md` `THEME-*`、`COL-*`

---

## 3. 排版（TYPE）

- **基础 15 个样式**：5 组 × 3 档（`display` / `headline` / `title` / `body` / `label`）。
- **M3E `*Emphasized` 15 个槽位**（如 `titleLargeEmphasized`）：仅 1.5.0 线提供，1.4.0 不存在；
  其数值在 `TypographyTokens`，不是简单加粗。按需用于标题与强调内容（`../design-tokens.md` §2）。
- **可变字体**：M3E 鼓励用可变字体调整字重 / 宽度（如 Roboto Flex，见 `../design-research.md` §4）。
- **默认字体族**：`Typography` 没有 `defaultFontFamily` 参数，需在每个 `TextStyle` 上设置
  `fontFamily`（或使用共享常量）。

决策表：

| 意图 | 样式组 | 说明 |
| --- | --- | --- |
| 页面主标题 / 关键数字 | `headline*` / `display*` | 制造编辑式层级；高光内容可用 `*Emphasized` |
| 区块标题 | `title*` | 正文之上的第二层级 |
| 正文 | `body*` | 默认 `bodyMedium`；长文保持 40–60 字符行宽 |
| 按钮、标签、导航文字 | `label*` | 配合组件默认样式，不要另起字号 |

不要：
- 用单一字号 + 加粗硬撑所有层级。
- 用硬编码 `sp` 覆盖组件默认排版（除非是品牌排版系统，并且集中管理）。
- 忘记大字号（200% font scale）下的截断与遮挡检查。

→ 审计：`../audit/checklist.md` `TYPE-*`

---

## 4. 形状（SHAPE）

- **8 档主题形状**（1.5.0 线）：`extraSmall`(4dp)、`small`(8dp)、`medium`(12dp)、`large`(16dp)、
  `largeIncreased`(20dp, M3E)、`extraLarge`(28dp)、`extraLargeIncreased`(32dp, M3E)、
  `extraExtraLarge`(48dp, M3E)。数值见 `../design-tokens.md` §3。
- **形状库**：`MaterialShapes` 提供 35 个预设 `RoundedPolygon` + `toShape()`，用于图片裁剪、头像、
  装饰元素（见 `../recipes/shapes.md`）。
- **形变**：`PolygonShape` / `MorphPolygonShape` 位于 `androidx.compose.foundation.shape`
  （不是 `material3`），用于状态形变；官方示例见 `../recipes/shapes.md`。
- **组件级形状**：`ButtonShapes` / `ChipShapes` / `SplitButtonShapes`。

决策表：

| 意图 | 选择 |
| --- | --- |
| 常规卡片 / 容器 | `medium` 或 `large`（跟随组件默认） |
| 强调性大容器 / 底部面板 / 搜索栏 | `extraLarge` 及 M3E 档位 |
| 需要视觉张力时 | 用形状对比（圆 / 方 / 抽象）打破周围风格 |
| 状态变化（展开、选中、切换） | 形状形变（morph），而不是瞬切 |

不要：
- 随意混用非主题圆角值；同一层级的组件使用不一致的圆角。
- 为了「表现力」给所有元素套不同形状——形状变体要有语义。

→ 审计：`../audit/checklist.md` `SHAPE-*`

---

## 5. 动效（MOTION）

- 主题层通过 `MaterialExpressiveTheme(motionScheme = ...)` 一次性选择：
  - `MotionScheme.expressive()`：推荐默认，活泼、允许过冲，用于面向消费者的产品。
  - `MotionScheme.standard()`：克制、较少弹跳，用于工具 / 专业类产品。
- **规范分类**（`../design-tokens.md` §4.4）：
  - spatial specs 用于位置、方向、大小、形状变化；
  - effects specs 用于颜色和透明度变化（**不应过冲**）。
  - `default*` / `fast*` / `slow*` 三档：小控件用 `fast`，局部面板用 `default`，全屏 / 大转场用 `slow`。
- 自定义动画用 `MaterialTheme.motionScheme.defaultSpatialSpec()` / `defaultEffectsSpec()`，
  不要访问已移除的 `LocalMotionScheme`。
- **旧 easing + duration** 仍可用于页面转场等场景，但官方已不再维护，新代码优先 springs
  （见 `../design-tokens.md` §4）。
- **减少动效**：遵循 `LocalMotionDurationScale`；spatial 可降级为瞬时，effects 可保留（见
  `../recipes/foundations.md` §4.2）。
- **触觉反馈**：与关键交互配合（平台常量优先，遵循系统开关，见 `../recipes/foundations.md` §4.1）。

不要：
- 手写 `tween` 或固定时长替代 `MotionScheme`（无法自然中断，且不随设备适配）。
- 给颜色 / 透明度变化加过冲弹簧。
- 忽略减少动效开关。

→ 审计：`../audit/checklist.md` `MOTION-*`

---

## 6. 组件选型与淘汰（COMP）

原则：M3E 可用时优先 M3E API；未更新的组件回退到 M3。已淘汰组件新代码不要用（完整表见
`SKILL.md` 与 `../components-catalog.md`）：

| 需求 | 不要用（⚠️ 已淘汰） | 用 |
| --- | --- | --- |
| 分段选择 | `SegmentedButton` + `Single/MultiChoiceSegmentedButtonRow` | connected `ButtonGroup` |
| 展开式侧边导航 | `ModalNavigationDrawer` / `PermanentNavigationDrawer` / `DismissibleNavigationDrawer` | `ModalWideNavigationRail` / `WideNavigationRail` |
| 底部导航（compact） | 基线 `NavigationBar` | `ShortNavigationBar` |
| 导航轨（medium+） | 基线 `NavigationRail` | `WideNavigationRail` |
| 顶部栏 | `MediumTopAppBar` / `LargeTopAppBar` | `MediumFlexibleTopAppBar` / `LargeFlexibleTopAppBar` |
| 底部应用栏 | `BottomAppBar` | 停靠的 `HorizontalFloatingToolbar` |
| 小 FAB | `SmallFloatingActionButton`（40dp） | 56dp `FloatingActionButton` |
| 扩展 FAB | 基线 `ExtendedFloatingActionButton` | 56dp 小扩展 FAB |
| 分割按钮 | 不存在 `SplitButton` | `SplitButtonLayout(leadingButton, trailingButton)` |
| 搜索栏 | `TopSearchBar` | `AppBarWithSearch` + 槽式 `SearchBar` / `SearchBarState` |
| 加载指示器 | `WavyProgressIndicator` | `LinearWavyProgressIndicator` / `CircularWavyProgressIndicator`、`LoadingIndicator` / `ContainedLoadingIndicator` |

说明：这些是**设计系统级淘汰**，Compose 源码中这些 API 仍可编译、未标 `@Deprecated`；但面向
M3E 目标时不应作为新界面选型。维护旧代码或目标是 1.4.0 稳定线时基线组件仍可用。

改名 / 移除 API 与版本门槛（如 `LocalMotionScheme`、`TonalToggleButton`、
`RichTimePickerDialog`、`rememberWithGapSearchBarState`、`standardMotionScheme` 等）见
`SKILL.md` 与 `../version-baseline.md`。

组件细节、变体与尺寸必须以 `../recipes/INDEX.md` 对应文件为准；签名查
`../m3e-api-signatures.md`。

→ 审计：`../audit/checklist.md` `COMP-*`、`VER-*`

---

## 7. 布局与自适应（LAYOUT）

| 意图 | 决策 |
| --- | --- |
| 窗口尺寸判断 | 用 `currentWindowAdaptiveInfoV2()`，不要用 `screenWidthDp` 自己算 |
| 断点 | compact < 600 / medium 600–839 / expanded 840–1199 / large 1200–1599 / extra-large ≥ 1600dp |
| 页面边距 | compact 16dp；medium 及以上 24dp；pane 间距恒 24dp |
| 间距刻度 | 8dp 基准（`space100 = 8dp`）；只用刻度值 |
| 列表 → 详情 | `ListDetailPaneScaffold`（窄屏单栏，宽屏双栏） |
| 主 + 辅 | `SupportingPaneScaffold`（辅助 pane 固定 360dp） |
| 平级信息流 | feed（列数随断点增加） |
| 导航 | 按断点用 `NavigationSuiteScaffold` 或显式选择对应组件 |

完整规则、pane 组合、栅格与标尺见 `../recipes/layout.md`；完成后逐条跑 `../layout-checklist.md`。

→ 审计：`../audit/checklist.md` `LAYOUT-*`

---

## 8. 交互、状态与无障碍（STATE / A11Y / RTL）

- **状态提升**：组件接受 `selectedIds` 等输入并发出 `on*Change`，不持有业务状态。
- **`Modifier` 参数**：自定义组件第一个可选参数为 `modifier: Modifier = Modifier`，应用到最外层。
- **状态层**：交互状态（hover / focus / pressed）交给 `InteractionSource` + `Surface`，不要手写
  alpha 覆盖。
- **选择语义**：单选 `Role.RadioButton`、多选 `Role.Checkbox`、即时开关 `Role.Switch`、批量选择用
  长按进入 + checkbox（见 `../recipes/foundations.md` §3.3）。
- **触摸目标**：≥ 48×48dp；精确指针下框架可能缩到 36dp，不要写死。
- **文案外置**：组件不硬编码用户可见字符串，应用代码用 `stringResource(...)`。
- **无障碍**：每个可交互元素都有 role + label；焦点顺序与视觉一致；弹层焦点移入 / 归还；
  200% 字号不截断关键信息；装饰性图片 `contentDescription = null`、交互图标必须带描述。
- **RTL**：布局用 `start` / `end`，方向图标用 `Icons.AutoMirrored.*`；图表、圆形进度、时钟不镜像；
  线性进度多数镜像（希伯来语例外）；邮箱 / URL / 电话保持 LTR。

→ 审计：`../audit/checklist.md` `STATE-*`、`A11Y-*`、`RTL-*`

---

## 9. 快速问题 → 条目对照

| 你正在问的问题 | 去哪看 |
| --- | --- |
| 主题入口、动态色回退、版本是否正确？ | `../audit/checklist.md` `THEME-*`、`VER-*` |
| 颜色层级、容器配对、硬编码颜色？ | `COL-*` |
| 字号层级、强调样式、大字号截断？ | `TYPE-*` |
| 圆角/形状混搭/形变？ | `SHAPE-*` |
| 动效方案、减少动效、过冲？ | `MOTION-*` |
| 断点、pane、间距、栅格、导航替换？ | `LAYOUT-*` |
| 淘汰组件、改名 API、图标依赖？ | `COMP-*` |
| 组件是否持有状态、缺 `modifier`？ | `STATE-*`、`COMP-*` |
| 对比度、触控目标、语义、焦点？ | `A11Y-*` |
| RTL 镜像与例外？ | `RTL-*` |
| 文案/高光时刻/内容分组？ | `CONTENT-*`、`principles.md` |

## 来源

- `../design-tokens.md` — 颜色角色、字阶、形状、动效、 elevation / spacing token
- `../recipes/` — 每个组件家族的实现规格与数值（权威）
- `../components-catalog.md`、`../version-baseline.md` — 组件状态与版本门槛
- `../m3e/color-typography-shape.md`、`../m3e/motion-physics.md`、`../m3e/design-system.md`
- `../expressive-design-tactics.md`、`../design-research.md`
- `../layout-checklist.md`、`../recipes/layout.md`、`../recipes/foundations.md`
