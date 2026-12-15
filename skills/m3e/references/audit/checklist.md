# Compose 设计规范审计清单

> 用途：对 Compose 项目做 **M3E 设计规范审计**时逐条对照，结论必须带条目 ID 与证据。
> 执行流程见 `workflow.md`；设计判断标准见 `../design/principles.md` 与
> `../design/decision-guide.md`。
> 规则依据：`../recipes/`、`../design-tokens.md`、`../version-baseline.md`、`../layout-checklist.md`、
> `../recipes/foundations.md`、`../recipes/layout.md`，对应官方来源 m3.material.io 与
> developer.android.com（官方快照 `2026-12-08_15-50-10`；知识基线 2026-12-08，
> material3 1.5.0 stable / 1.6.0-alpha02，Compose core 1.13.1）。
> 本清单只做判定与分级，不重复数值；数值一律回到引用文件查。

## 严重级别

| 级别 | 定义 | 处理 |
| --- | --- | --- |
| **Blocker** | 功能失效、无法编译、严重可用性 / 无障碍缺陷，或主题 / 版本与目标完全不符 | 必须修 |
| **Major** | 明确偏离 M3E 当前推荐或规范，影响体验、一致性或可维护性 | 应修，给出替换方案 |
| **Minor** | 细节打磨、优化项，不影响核心任务 | 排期修 |

## 验证方式

| 标记 | 含义 |
| --- | --- |
| `静态` | 读取 / 检索 Kotlin 与 Gradle 源码即可判定 |
| `构建` | 依赖解析、编译、Lint 或单测结果 |
| `预览` | `@Preview` 多尺寸 / 深色 / 大字号渲染，或 Layout Inspector 量尺寸 |
| `交互` | 真机 / 模拟器运行与手动走查 |

> 规则条目里「判定标准」写的是**通过条件**；不满足即记为问题。

---

## A. 版本与依赖（VER）

| ID | 检查项 | 级别 | 判定标准（通过条件） | 验证 | 依据 |
| --- | --- | --- | --- | --- | --- |
| VER-01 | material3 版本线与目标一致 | Major | 目标是完整 M3E 时使用 **1.5.0 stable**（或明确的 **1.6.0-alpha02** 预览）；只有明确遗留目标才使用 1.4.0 并接受部分 Expressive | 静态 / 构建 | `../version-baseline.md` §1 |
| VER-02 | 工具链满足约束 | Major | Compose 1.12+ 项目 AGP ≥ 9.1.2、compileSdk ≥ 37；1.13 线 compileSdk ≥ 37.1（或使用满足映射的 BOM） | 静态 / 构建 | `../version-baseline.md` §2 |
| VER-03 | 实验性 API 的 opt-in 正确 | Major | 使用 🧪 变体时带 `@OptIn(ExperimentalMaterial3ExpressiveApi::class)` 等对应注解；不把 1.5.0 已毕业后 API 当实验性 | 静态 / 构建 | `../recipes/INDEX.md`、`../version-baseline.md` |
| VER-04 | 图标依赖显式声明 | Major | 未使用 `androidx.compose.material.icons` 则不必声明；使用时显式声明 `material-icons-core`（不再传递），优先 Material Symbols | 静态 / 构建 | `../version-baseline.md` §2 |
| VER-05 | BOM / 独立依赖映射一致 | Minor | 使用 BOM 时其映射落在目标版本线（`2026.11.01` 映射 1.5.0 线）；未入选 BOM 的依赖（navigation3-runtime/ui、window、lifecycle 等）显式声明 | 静态 / 构建 | `../version-baseline.md` §1 |
| VER-06 | 未使用不存在的 artifact / API | Blocker | Navigation 3 使用 `navigation3-runtime` / `navigation3-ui`（无 `navigation3` artifact）；不编造 Compose 无 API 的组件（🚫） | 静态 / 构建 | `../version-baseline.md` §1、`../recipes/INDEX.md` |

## B. 主题与 Token（THEME）

| ID | 检查项 | 级别 | 判定标准（通过条件） | 验证 | 依据 |
| --- | --- | --- | --- | --- | --- |
| THEME-01 | 主题入口正确 | Major | 使用 `MaterialExpressiveTheme`（除非明确维护 M3 基线目标）；不使用 `MaterialTheme` 作为 M3E 新界面的入口 | 静态 | `SKILL.md`、`../design/decision-guide.md` §1 |
| THEME-02 | 明暗两套配色完整 | Major | 同时提供浅色与深色 `ColorScheme`（如 `expressiveLightColorScheme()` / `darkColorScheme()`），不是只改背景色 | 静态 / 预览 | `SKILL.md` 主题脚手架 |
| THEME-03 | 动态取色有版本门与回退 | Blocker | 动态取色仅在 API 31+ 启用（`Build.VERSION_CODES.S`），低版本走自定义回退，且不因取色失败崩溃 | 静态 / 交互 | `../recipes/foundations.md`、`../compose-patterns.md` §14 |
| THEME-04 | MotionScheme 在主题层统一选择 | Major | `MaterialExpressiveTheme(motionScheme = MotionScheme.expressive() / .standard())`；同一应用内方案一致 | 静态 | `../design-tokens.md` §4.3 |
| THEME-05 | 自定义 Typography / Shapes 通过主题注入 | Minor | 排版与形状集中定义并传给主题，而不是在各屏散落覆盖 | 静态 | `SKILL.md`、`../design-tokens.md` §2/§3 |
| THEME-06 | ColorScheme 不可变用法 | Minor | 不直接修改 `colorScheme` 字段（自 1.2.0-alpha08 起不可变），需要变体时重建 scheme | 静态 | `../version-baseline.md` §2 |
| THEME-07 | 未使用已移除的 `LocalMotionScheme` | Blocker | 通过 `MaterialTheme.motionScheme` 取值，源码中不出现 `LocalMotionScheme` | 静态 / 构建 | `SKILL.md` 改名表、`../version-baseline.md` |

## C. 颜色（COL）

| ID | 检查项 | 级别 | 判定标准（通过条件） | 验证 | 依据 |
| --- | --- | --- | --- | --- | --- |
| COL-01 | 界面不硬编码颜色值 | Major | UI 代码使用 `MaterialTheme.colorScheme.*` 角色；生成的主题文件与显式品牌色定义集中管理，不散落在业务界面（`Color(0x…)` 需有说明） | 静态 | `../design-tokens.md` §1 |
| COL-02 | 按显著度使用表面容器角色 | Major | 分组 / 卡片 / 模态使用 `surfaceContainer*` / `surfaceDim` / `surfaceBright` 中的合适层级，不用 elevation 旧叠加思路解释层级 | 静态 / 预览 | `../design-tokens.md` §1.1、`../design-research.md` §3 |
| COL-03 | 容器色与 `on*` 配对正确 | Major | 每个容器色搭配对应 `on*Container` / `on*`；不出现官方反例（如 `tertiaryContainer` 配 `primaryContainer`） | 静态 / 预览 | `../design-tokens.md` §1.4、`../version-baseline.md` §2 |
| COL-04 | 颜色角色语义正确 | Major | `primary` 用于主操作 / 高强调，`secondary` 次要交互，`tertiary` 强调 / 平衡，`error` 仅错误与破坏性操作 | 静态 / 预览 | `../design-tokens.md` §1.4 |
| COL-05 | `*Fixed` 角色用途克制 | Minor | 仅用于明暗主题下必须保持一致的元素（品牌标识、插画等），不用于普通内容 | 静态 | `../design-tokens.md` §1.4 |
| COL-06 | 容器层级有节制 | Minor | 同一层级容器角色一致；无「卡片套卡片」导致层级抹平，优先用留白与间距分组 | 预览 | `../design/principles.md` 战术 4 |
| COL-07 | 交互状态由状态层表达 | Major | hover / focus / pressed 由 `InteractionSource` + `Surface` 状态层提供，不手写 alpha 覆盖；叠加顺序 hover < focus < pressed | 静态 | `../recipes/foundations.md` §4 |
| COL-08 | 未使用已废弃的 `surfaceTint` | Major | 需要层级时用 `tonalElevation` 或 `surfaceContainer*` 角色，不写 `surfaceTint` | 静态 | `SKILL.md` 集成规则、`../design-tokens.md` §5 |

## D. 排版（TYPE）

| ID | 检查项 | 级别 | 判定标准（通过条件） | 验证 | 依据 |
| --- | --- | --- | --- | --- | --- |
| TYPE-01 | 排版取自主题字阶 | Major | 文本使用 `MaterialTheme.typography.*` 样式，不用零散硬编码 `fontSize` / `fontWeight` 拼出层级 | 静态 | `../design-tokens.md` §2 |
| TYPE-02 | 具备至少标题 / 正文 / 标签三层 | Major | 界面层级由字阶区分，而不是全界面同字号或仅靠颜色区分 | 静态 / 预览 | `../design/principles.md` 原则 4 |
| TYPE-03 | `*Emphasized` 用法正确 | Minor | 仅在 1.5.0 线上使用；用于强调内容，不用普通样式的假加粗替代；1.4.0 线不使用该属性 | 静态 / 构建 | `../design-tokens.md` §2 |
| TYPE-04 | 字体族设置方式正确 | Minor | 不依赖不存在的 `Typography.defaultFontFamily` 参数；在每个 `TextStyle` 上设 `fontFamily` 或共享常量 | 静态 | `../design-tokens.md` §2 |
| TYPE-05 | 字距等单位正确 | Minor | `letterSpacing` 使用 `sp` 而不是 `dp` | 静态 | `../design-tokens.md` §2 |
| TYPE-06 | 大字号不截断、不遮挡 | Blocker | 系统字体 200% 时关键信息不截断、关键操作不被遮挡或挤出视野 | 预览 / 交互 | `../recipes/foundations.md` §5 |
| TYPE-07 | 长正文行宽合理 | Minor | 大屏正文保持约 40–60 字符行宽，不被拉成超长横条 | 预览 | `../recipes/layout.md`、`../layout-checklist.md` |

## E. 形状（SHAPE）

| ID | 检查项 | 级别 | 判定标准（通过条件） | 验证 | 依据 |
| --- | --- | --- | --- | --- | --- |
| SHAPE-01 | 圆角取自主题形状 token | Major | 使用 `MaterialTheme.shapes.*` 或 token 对应值（4/8/12/16/20/28/32/48dp 档），不随手写任意圆角 | 静态 | `../design-tokens.md` §3、`../recipes/shapes.md` |
| SHAPE-02 | 形状档位随版本线正确 | Major | 1.5.0 线使用完整 8 档；1.4.0 目标只使用 M3 的 5 档并接受回退 | 静态 / 构建 | `../recipes/shapes.md`、`../version-baseline.md` |
| SHAPE-03 | 形状变化有语义 | Minor | 形状混搭服务于层级 / 状态 / 品牌张力，不随机变化；同层级组件形状一致 | 预览 | `../design/principles.md` 战术 1 |
| SHAPE-04 | 形状 API 包名正确 | Minor | `MaterialShapes` / `PolygonShape` / `MorphPolygonShape` 来自 `androidx.compose.foundation.shape`（不是 `material3`）；`MaterialShapes` 预设 35 个 | 静态 / 构建 | `SKILL.md`、`../recipes/shapes.md` |
| SHAPE-05 | 状态变化考虑形变 | Minor | 选中 / 展开 / 切换等状态可用形状形变（morph）表达，而不是瞬切或纯颜色变化 | 预览 / 交互 | `../recipes/shapes.md`、`../m3e/motion-physics.md` |

## F. 动效（MOTION）

| ID | 检查项 | 级别 | 判定标准（通过条件） | 验证 | 依据 |
| --- | --- | --- | --- | --- | --- |
| MOTION-01 | 自定义动画取 `MotionScheme` spec | Major | 新代码用 `MaterialTheme.motionScheme.*SpatialSpec()` / `*EffectsSpec()`；不用手写 `tween` 或写死时长替代（页面转场等例外需说明） | 静态 | `../design-tokens.md` §4.8、`../m3e/motion-physics.md` |
| MOTION-02 | spatial 与 effects 区分正确 | Major | 位置 / 尺寸 / 形状变化用 spatial spec；颜色 / 透明度变化用 effects spec，不过冲 | 静态 / 交互 | `../design-tokens.md` §4.4 |
| MOTION-03 | 速度档位与变化范围匹配 | Minor | 小控件用 `fast*`，局部覆盖用 `default*`，全屏 / 大转场用 `slow*` | 静态 | `../design-tokens.md` §4.4 |
| MOTION-04 | 尊重「移除动画」设置 | Major | 系统减少动效时 spatial 运动降级为瞬时 / 极短，effects 可保留；自写 `spring` / `tween` 接入 `LocalMotionDurationScale` | 静态 / 交互 | `../recipes/foundations.md` §4.2 |
| MOTION-05 | 动效风格与产品一致 | Minor | 全应用统一使用 `expressive` 或 `standard` 之一，不混用（除有明确理由的局部） | 静态 | `../design-tokens.md` §4.10 |
| MOTION-06 | 触觉反馈克制且合规 | Minor | 优先平台 `HapticFeedbackConstants` / `LocalHapticFeedback`；不绕过系统开关；不滥用 | 静态 / 交互 | `../recipes/foundations.md` §4.1 |
| MOTION-07 | 不再新写 easing + duration 体系 | Minor | 新组件动效不依赖已不再维护的 easing & duration 系统（页面转场等仍可沿用） | 静态 | `../design-tokens.md` §4 |

## G. 布局与自适应（LAYOUT）

> 详细逐项检查见 `../layout-checklist.md`；这里是审计层面的必查项。

| ID | 检查项 | 级别 | 判定标准（通过条件） | 验证 | 依据 |
| --- | --- | --- | --- | --- | --- |
| LAYOUT-01 | 断点判断来源正确 | Major | 用 `currentWindowAdaptiveInfoV2()`（或旧官方 API）；不用 `LocalConfiguration.screenWidthDp` 自算断点 | 静态 | `../recipes/foundations.md` §1 |
| LAYOUT-02 | 各断点 pane 数量符合矩阵 | Major | compact / medium 1 个；expanded / large 2 个；extra-large 2（可 3）个；多栏至少一个 flexible | 静态 / 预览 | `../recipes/layout.md`、`../layout-checklist.md` §3 |
| LAYOUT-03 | canonical 布局用官方 scaffold | Major | 列表-详情用 `ListDetailPaneScaffold`，主+辅用 `SupportingPaneScaffold`，信息流按 feed 规则；不手写 `if (width…) Column else Row` | 静态 | `../recipes/layout.md` §5/§6 |
| LAYOUT-04 | 边距、间距符合刻度 | Major | 页面边距 compact 16dp / 其余 24dp；pane 间距恒 24dp；间距走 8dp 刻度（2/4/6/8/10/16/24/32/48…），无 15dp、22dp 等魔法值 | 静态 / 预览 | `../layout-checklist.md` §2、`../recipes/layout.md` §3 |
| LAYOUT-05 | 导航组件随断点替换 | Major | compact 用 `ShortNavigationBar`（或模态展开轨），expanded 及以上不用底部栏而用 rail；medium 双栏时导航选型符合提醒；无双重导航 | 静态 / 预览 | `../recipes/foundations.md` §1、`../recipes/navigation.md` |
| LAYOUT-06 | 大屏是重组不是拉伸 | Major | 大屏增加列 / pane / 可见内容，不把卡片或列表拉宽成超长横条；正文行宽 40–60 字符 | 预览 | `../recipes/foundations.md` §1 |
| LAYOUT-07 | pane 固定宽度与触控 | Minor | 固定栏使用 360 / 412dp；drag handle 触控目标 ≥ 48dp；pane 组合 1–3 个 | 静态 / 预览 | `../recipes/layout.md` §2、`../layout-checklist.md` |
| LAYOUT-08 | 多栏栅格对齐 pane 内边缘 | Minor | 多栏页面栅格对齐 pane 内边缘而不是窗口边缘；每列等宽；统一边距常量 | 预览 | `../layout-checklist.md` §2 |
| LAYOUT-09 | 密度默认不开启 | Minor | 不默认启用紧凑密度；触控目标保持 ≥ 48dp；密度步长 4dp/档且字号不变 | 静态 / 预览 | `../layout-checklist.md` §5 |

## H. 组件选型与 API 使用（COMP）

| ID | 检查项 | 级别 | 判定标准（通过条件） | 验证 | 依据 |
| --- | --- | --- | --- | --- | --- |
| COMP-01 | 新界面不使用已淘汰组件 | Major | 面向 M3E 目标时，`SegmentedButton`、`BottomAppBar`、基线 `NavigationBar` / `NavigationRail`、`ModalNavigationDrawer` 等已淘汰组件不作为新界面选型（替换表见 `SKILL.md`） | 静态 | `SKILL.md` 淘汰表、`../components-catalog.md` |
| COMP-02 | 不使用已改名 / 移除 API | Blocker | 不出现 `TopSearchBar`、`LocalMotionScheme`、`TonalToggleButton`、`RichTimePickerDialog` / `richColors`、`WavyProgressIndicator`、`rememberWithGapSearchBarState`、`standardMotionScheme` / `expressiveMotionScheme`、`ComponentOverride` API | 静态 / 构建 | `SKILL.md` 改名表 |
| COMP-03 | 分割按钮容器正确 | Major | 使用 `SplitButtonLayout` + `SplitButtonDefaults.LeadingButton` / `TrailingButton`；不寻找不存在的 `SplitButton` composable | 静态 / 构建 | `SKILL.md`、`../m3e-api-signatures.md` |
| COMP-04 | 特殊 API 陷阱已规避 | Major | 如 `AppBarWithSearch` 无 content 槽（第三参是 `SearchBarScrollBehavior?`，结果放 `Expanded*SearchBar` 或页面主体）；搜索状态使用槽式 `SearchBar` + `SearchBarState` | 静态 | `SKILL.md` 集成规则、`../m3e-api-signatures.md` |
| COMP-05 | 变体使用符合 recipe 状态 | Major | 使用 ✅ / 🧪（带 opt-in）变体；⚠️ 仅用于维护旧代码或 1.4.0 目标；🚫 不自造 API | 静态 | `../recipes/INDEX.md` |
| COMP-06 | 图标方案合规 | Major | 优先 Material Symbols 矢量；若使用 `androidx.compose.material.icons` 已显式声明 `material-icons-core`；扩展图标（`material-icons-extended`）有意识使用并配 R8 | 静态 / 构建 | `../recipes/icons.md`、`SKILL.md` 集成规则 |
| COMP-07 | 自定义组件接受 `Modifier` | Major | 自定义 Composable 第一个可选参数为 `modifier: Modifier = Modifier` 并应用到最外层容器 | 静态 | `SKILL.md` 集成规则 |
| COMP-08 | 组件签名与参数用法正确 | Major | 参数名、默认值、必填项与 `../m3e-api-signatures.md` / `../compose-api-full.md` 一致；例如 `Slider` 的 `onValueChange` 必填且位置变化时使用带状态重载 | 静态 | `../version-baseline.md` §2、`../m3e-api-signatures.md` |

## I. 状态与交互（STATE）

| ID | 检查项 | 级别 | 判定标准（通过条件） | 验证 | 依据 |
| --- | --- | --- | --- | --- | --- |
| STATE-01 | 状态提升 | Major | 业务组件接受选中 / 输入值并回调 `on*Change`，不持有业务状态；状态只在一个可信来源维护 | 静态 | `SKILL.md` 集成规则 |
| STATE-02 | 加载 / 空 / 错误态齐全 | Major | 数据界面覆盖加载、空数据、错误与重试状态，且用对应官方组件（`LoadingIndicator` / 进度 / Snackbar 等） | 静态 / 交互 | `../recipes/feedback.md`、`../components-catalog.md` |
| STATE-03 | 选择模式语义正确 | Major | 单选 `Role.RadioButton`、多选 `Role.Checkbox`、开关 `Role.Switch`；批量选择长按进入，并有选中计数与退出入口 | 静态 / 交互 | `../recipes/foundations.md` §3.3 |
| STATE-04 | 手势符合官方约定 | Major | 长按不是唯一入口；滑动只用于相关内容切换；不用左右滑动切换顶部导航 destination；不抢系统边缘返回区 | 静态 / 交互 | `../recipes/foundations.md` §3.1 |
| STATE-05 | 窗口 inset 处理正确 | Minor | 键盘 / 系统栏使用 `WindowInsets`，不硬编码 padding 顶起底部组件 | 静态 / 交互 | `../recipes/foundations.md` §3.2 |
| STATE-06 | 交互元素状态反馈完整 | Major | 可交互元素具备默认 / 聚焦 / 按下 / 禁用等必要状态，禁用态可辨识且不可触发 | 静态 / 交互 | `../recipes/foundations.md` §4 |

## J. 内容与设计意图（CONTENT）

| ID | 检查项 | 级别 | 判定标准（通过条件） | 验证 | 依据 |
| --- | --- | --- | --- | --- | --- |
| CONTENT-01 | 用户文案外置 | Major | 组件与界面不硬编码用户可见字符串；应用代码使用 `stringResource(...)` / 资源文件 | 静态 | `SKILL.md` 集成规则 |
| CONTENT-02 | 信息分组与主次清晰 | Major | 相关内容通过容器 / 间距 / 颜色分组；单屏主动作或主信息明确，第一眼焦点与主任务一致 | 预览 / 人工 | `../design/principles.md` 原则 5、战术 4 |
| CONTENT-03 | 高光时刻克制且相关 | Minor | 每产品至多 1–2 个高光交互，绑定关键产品动作，不干扰主任务 | 交互 / 人工 | `../design/principles.md` 战术 7 |
| CONTENT-04 | 强调手段不滥用 | Minor | 主色、加粗、`*Emphasized` 等强调手段用于焦点，不遍地使用 | 预览 | `../design/principles.md` 反模式 |

## K. 无障碍（A11Y）

| ID | 检查项 | 级别 | 判定标准（通过条件） | 验证 | 依据 |
| --- | --- | --- | --- | --- | --- |
| A11Y-01 | 触控目标达标 | Major | 所有可点击 / 可拖拽目标 ≥ 48×48dp（精确指针下框架可缩至 36dp，属框架行为，不写死） | 预览 / 交互 | `../recipes/foundations.md` §3.2/§5 |
| A11Y-02 | 图标语义正确 | Major | 交互性图标提供 `contentDescription`；纯装饰图标设为 `null`；按钮类图标不重复冗余描述 | 静态 | `../recipes/icons.md`、`../recipes/foundations.md` §5 |
| A11Y-03 | 可交互元素有 role 与 label | Major | 自定义可交互组件设置语义 role 与可读标签；批量操作有明确语义 | 静态 / 交互 | `../recipes/foundations.md` §5 |
| A11Y-04 | 对比度达标 | Blocker | 正文文本 ≥ 4.5:1；大字与图形 ≥ 3:1；不靠纯颜色单独传达状态 | 预览 / 工具 | `../recipes/foundations.md` §5 |
| A11Y-05 | 焦点顺序与弹层焦点 | Major | 焦点顺序与视觉顺序一致；弹层打开焦点移入、关闭后归还 | 交互 | `../recipes/foundations.md` §5 |
| A11Y-06 | 语义叠加与屏幕阅读 | Minor | 避免重复朗读；列表项、分组标题语义合理 | 交互 / 人工 | `../recipes/foundations.md` §5 |

## L. RTL（RTL）

| ID | 检查项 | 级别 | 判定标准（通过条件） | 验证 | 依据 |
| --- | --- | --- | --- | --- | --- |
| RTL-01 | 布局使用 start / end | Major | 内边距、对齐、偏移使用 `start` / `end`，不写 `left` / `right` | 静态 | `../recipes/foundations.md` §2.4 |
| RTL-02 | 方向性图标自动镜像 | Major | back / forward / send 等使用 `Icons.AutoMirrored.*`；手写 painter 自行处理镜像 | 静态 / 预览 | `../recipes/foundations.md` §2.4 |
| RTL-03 | 不镜像例外正确 | Major | 图表、圆形进度、时钟表盘不镜像；线性进度多数镜像（希伯来语例外）；邮箱 / URL / 电话保持 LTR | 静态 / 预览 | `../recipes/foundations.md` §2.1/§2.3 |
| RTL-04 | 对齐与方向同时正确 | Minor | RTL 下文本右对齐且元素从右往左流动，两者都检查 | 预览 | `../recipes/foundations.md` §2.2 |

---

## 常见误报与边界（审计前必读）

1. **已淘汰组件仍可编译**：`SegmentedButton`、`BottomAppBar` 等只是设计系统层淘汰，源码未标
   `@Deprecated`；是否算问题取决于目标（M3E 新界面 = Major；维护旧界面或 1.4.0 目标 = 不报）。
2. **1.4.0 是合法遗留目标**：若项目明确固定在 1.4.0，按 M3 + 部分 Expressive 的标准审计，不要求
   1.5.0 专属 API / `*Emphasized` / 3 个新形状档位。
3. **精确指针缩小控件不是缺陷**：`ButtonDefaults.MinHeight` 等框架行为（40dp → 36dp）不算违反
   触控目标，除非自定义控件本身小于 48dp 且未用 `minimumInteractiveComponentSize` 等机制。
4. **动态取色失败回退不是缺陷**：API 31 以下使用静态/自定义配色是正确实现。
5. **非镜像项是规范要求**：图表、圆形进度在 RTL 下不镜像，不要误报为「未适配 RTL」。
6. **自定义品牌色不一定是硬编码**：集中管理、有注释/主题化的品牌色可接受；只在业务界面散落魔法
   色值算问题。

## 输出要求

每条发现至少包含：条目 ID、严重级别、位置（`file:line` 或 `@Preview` / 截图描述）、证据与影响、
修复建议、依据文件/章节。报告模板与完整流程见 `workflow.md`。
