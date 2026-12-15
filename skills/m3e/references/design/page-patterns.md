# M3E 页面模式指南（Page Patterns）

> 用途：从「这一屏是什么关系 / 要完成什么任务」出发，组合布局、组件、颜色、排版与动效，得到可实现的
> Compose 页面方案。本文件不引入新数值或新 API：实现细节一律回到 `../recipes/` 与
> `../compose-patterns.md`。
> 判断标准见 `principles.md`，决策表见 `decision-guide.md`，验收用 `../audit/checklist.md`。
> 规则依据：`../recipes/layout.md`（canonical 决策树、pane、断点）、`../recipes/navigation.md`、
> `../recipes/text-fields.md`、`../recipes/selection.md`、`../recipes/containers.md`、
> `../recipes/feedback.md`、`../recipes/carousel.md`、`../recipes/buttons.md`、
> `../recipes/app-bars.md`，官方来源 m3.material.io 与 developer.android.com
> （官方快照 `2026-12-08_15-50-10`）。

## 怎么用

1. **先定关系**：列表-详情 / 主+辅 / 平级浏览 / 单任务表单 / 首页概览 → 选对应模式。
2. **再定布局**：按 `../recipes/layout.md` §5 的 canonical 决策树和断点矩阵决定 pane 与导航。
3. **再选组件**：从 `../recipes/INDEX.md` 找对应组件文件，避免淘汰组件（见 `SKILL.md`）。
4. **补层级与动效**：按 `principles.md` 与 `decision-guide.md` 选表面、字阶、形状、动效。
5. **验收**：按 `../audit/checklist.md` 对应条目自检；布局细节跑 `../layout-checklist.md`。

是否官方 canonical：`list-detail`、`supporting pane`、`feed` 是官方三种 canonical 布局；其余页面
模式是**从官方组件与原则组合出的常用模式**，按同样规则验收，但不是独立官方模板。

---

## 1. 列表-详情（list-detail，官方 canonical）

**适用**：内容是从列表进入某一条详情（邮件、会话、设置项详情、商品详情等父子关系）。

| 维度 | 指南 |
| --- | --- |
| 布局 | 用 `ListDetailPaneScaffold`；compact / medium 单栏，≥840dp 双栏；medium 双栏仅限低密度内容 |
| 导航 | 单栏时详情页有返回；双栏时选中态只出现在列表栏；双栏无选中时详情栏显示占位内容 |
| 组件 | 列表项用 `ListItem` / 卡片（`../recipes/containers.md`）；详情用相应内容组件；顶部栏按 `../recipes/app-bars.md` |
| 层级与颜色 | 列表项选中态用状态层 / secondaryContainer 类角色，不用整行主色；详情标题用 `headline*` 或 `titleLarge`，正文 `body*` |
| 动效 | 切换详情用默认 spatial spec；选中形变遵循组件默认 `MotionScheme`，不手写时长 |
| 常见错误 | 双栏时把选中态画在详情栏；无选中时详情栏留白；把父子关系做成 supporting pane |
| 审计条目 | `LAYOUT-01…04`、`COMP-01`、`STATE-01/02`、`MOTION-01` |
| 实现参考 | `../recipes/layout.md` §5/§6.3、`../compose-patterns.md` §3、`../layout-checklist.md` §4 |

---

## 2. 支撑面板（supporting pane，官方 canonical）

**适用**：次要内容只对主内容有意义（评论、Up next、属性面板、辅助信息）。

| 维度 | 指南 |
| --- | --- |
| 布局 | 用 `SupportingPaneScaffold`；<840dp 面板在主内容下方（可用 bottom sheet 承载）；≥840dp 面板在侧边，固定 **360dp** |
| 导航 | 不需要额外导航；主内容与面板各有标题层级 |
| 组件 | 主内容按内容类型选组件；面板内容用列表 / 卡片 / 文本块；面板入口用合适按钮 / 图标按钮 |
| 层级与颜色 | 面板用 `surfaceContainerLow` / `surfaceContainer` 等低显著度表面，避免抢主内容焦点 |
| 动效 | 面板展开 / 收起跟随 theme `MotionScheme` 的 spatial spec；不要写死动画时长 |
| 常见错误 | 把父子关系（列表 → 详情）误做成 supporting；把 side sheet 当通用第三栏（只有 extra-large 允许，且 Compose 无 `SideSheet` API） |
| 审计条目 | `LAYOUT-02/03/04`、`COMP-01`、`MOTION-01` |
| 实现参考 | `../recipes/layout.md` §5/§6.4、`../compose-patterns.md` §3、`../layout-checklist.md` §4 |

---

## 3. 信息流（feed，官方 canonical）

**适用**：大量同类条目、以浏览发现为主（新闻、照片、商品、社交动态）。

| 维度 | 指南 |
| --- | --- |
| 布局 | compact 单列纵向；medium 多列且允许不同宽度；expanded+ 列数继续增加，**不要只是把卡片拉宽**；栅格对齐 pane 内边缘 |
| 导航 | 按断点选 `ShortNavigationBar` / `WideNavigationRail`（见 `../recipes/navigation.md`） |
| 组件 | 卡片 / 列表项按 `../recipes/containers.md`；图片裁剪与形状可用 `MaterialShapes`（`../recipes/shapes.md`）；多图轮播用 `../recipes/carousel.md` |
| 层级与颜色 | 重点条目（头条、大图）用**尺寸与位置**建立层级，不靠颜色；卡片用同一层级的 `surfaceContainer*` 角色 |
| 排版 | 标题用 `title*`，摘要 `body*`，元信息 `label*`；长文保持 40–60 字符行宽 |
| 动效 | 列表滚动 / 图片切换使用组件默认 `MotionScheme`；不额外堆叠高光动画（全产品最多 1–2 个） |
| 常见错误 | expanded 上仍单列铺满；卡片被拉成超长横条；高密度内容在 medium 就开双栏 |
| 审计条目 | `LAYOUT-02/04/06/08`、`TYPE-01/02/07`、`CONTENT-02/04` |
| 实现参考 | `../recipes/layout.md` §5/§6.5、`../layout-checklist.md` §4 |

---

## 4. 首页 / 仪表盘（dashboard / home，组合模式）

**适用**：需要同时呈现概览、关键指标与主操作入口的首页。

| 维度 | 指南 |
| --- | --- |
| 布局 | 以 canonical 布局为基础叠层（levitate）或组合 pane；大屏增加可见信息与列，不拉伸单列内容 |
| 导航 | compact 用 `ShortNavigationBar`，medium+ 用 rail（`WideNavigationRail`）；不要双导航，不要用 drawer 导航大屏 |
| 组件 | 关键指标卡片 / 内容容器（`../recipes/containers.md`）、主操作用 FAB / docked `HorizontalFloatingToolbar`（`../recipes/fabs.md`、`../recipes/app-bars.md`）；列表区按需要选组件 |
| 层级与颜色 | 用容器分组（`surfaceContainer*`）区分模块；**只有一个**第一眼焦点；主色只给主操作；指标强调可用 `tertiary` 或 `*Emphasized` 排版 |
| 排版 | 关键数字可用 `headline*` / `display*` + `*Emphasized`；模块标题 `title*`；标签 `label*` |
| 形状 | 卡片默认 `medium` / `large`；突出模块可用更大档位，但同层级保持一致 |
| 动效 | 最多 1–2 个高光时刻，绑定关键产品动作（如完成目标）；其余交互使用主题 `MotionScheme` 默认动效 |
| 常见错误 | 每个模块都用强调色；卡片套卡片；大屏把卡片拉宽；同时存在多个「高光」动画 |
| 审计条目 | `THEME-01/02/04`、`COL-02…04/06`、`TYPE-01…03`、`LAYOUT-05/06`、`CONTENT-02…04`、`MOTION-01/04` |
| 实现参考 | `../recipes/layout.md`、`../recipes/containers.md`、`../m3e/design-system.md` |

---

## 5. 设置 / 表单（settings / form，组合模式）

**适用**：设置页、资料编辑、提交类表单、筛选面板。

| 维度 | 指南 |
| --- | --- |
| 布局 | 单列为主；medium / expanded 下输入框**不要横跨全宽**，使用弹性边距或容器约束；长表单分组 |
| 导航 | 顶栏简化，返回语义清晰；提交类流程避免每步都有多个同等强调按钮 |
| 组件 | 输入用 `../recipes/text-fields.md`（Filled / Outlined / 安全输入 / `ScrollField`）；选择控件按 `../recipes/selection.md` 的选型表：单选 Radio / connected ButtonGroup，多选 Checkbox / FilterChip，即时开关 Switch；按钮用 `../recipes/buttons.md`（主操作 Filled，次操作 Text/Outlined，分割按钮用 `SplitButtonLayout`） |
| 层级与颜色 | 分组用 `surfaceContainer*` 或间距；错误提示用 `error` 角色 + 文本，不仅靠颜色；不用 `tertiaryContainer` 配 `primaryContainer` |
| 排版 | 分组标题 `titleMedium` 左右，字段标签 `label*`，正文 `body*`；验证错误文字与字段关联 |
| 形状 | 输入框 / 卡片使用组件默认形状，不单独写圆角；确认按钮跟随主题 `Shapes` |
| 动效 | 字段出现 / 错误提示用 effects spec；展开 / 折叠区域用 spatial spec；减少动效时正确降级 |
| 交互状态 | 加载 / 提交中 / 成功 / 失败态齐全（`../recipes/feedback.md`）；禁用态清晰；键盘 / insets 用 `WindowInsets` 处理 |
| 常见错误 | 输入框横跨全宽；用底部导航放表单操作；长按 / 滑动作为唯一入口；提交按钮与取消按钮同等强调 |
| 审计条目 | `LAYOUT-01/04/06`、`TYPE-01/02/06`、`COMP-01/03/07`、`STATE-01/02/05`、`CONTENT-01`、`A11Y-01…05`、`RTL-01/02` |
| 实现参考 | `../recipes/text-fields.md`、`../recipes/selection.md`、`../recipes/buttons.md`、`../compose-patterns.md` |

---

## 6. 搜索（search，组合模式）

**适用**：应用内检索、筛选结果、全局搜索入口。

| 维度 | 指南 |
| --- | --- |
| 布局 | 搜索入口放顶部栏区域；结果放页面主体或 `Expanded*SearchBar`；compact 全屏展开，宽屏可保留结果与详情 |
| 组件 | 槽式 `SearchBar` + `SearchBarState`；`AppBarWithSearch` 替代 `TopSearchBar` —— **注意 `AppBarWithSearch` 没有 content 槽**，第三参是 `SearchBarScrollBehavior?`，结果放 `Expanded*SearchBar` 或页面主体 |
| 状态 | 必须覆盖：空查询引导、加载中、无结果、错误 / 重试；结果列表项选中态清晰 |
| 层级与颜色 | 结果列表用标准列表项；搜索框与结果用 `surfaceContainer*` 区分，选中 / 聚焦用状态层而非自定义 alpha |
| 排版 | 查询文本 `bodyLarge` 级别（跟随组件默认），结果标题 / 摘要 / 元信息分三层 |
| 动效 | 展开 / 收起用 `SearchBarState` 的 suspend API（`animateToExpanded/Collapsed`）；不要自写时长 |
| 常见错误 | 使用已移除的 `TopSearchBar` / `rememberWithGapSearchBarState`；向 `AppBarWithSearch` 里塞 content；用手写焦点/展开逻辑替代 `SearchBarState` |
| 审计条目 | `THEME-04`、`COMP-02/04`、`STATE-02`、`MOTION-01/04`、`A11Y-02/03` |
| 实现参考 | `../recipes/text-fields.md`（搜索一节）、`../compose-patterns.md` §7、`../m3e-api-signatures.md` |

---

## 7. 认证 / 引导（onboarding / auth，组合模式）

**适用**：登录、注册、首次启动引导、权限申请说明。

| 维度 | 指南 |
| --- | --- |
| 布局 | 单任务聚焦；每屏一个主操作；compact 居中 / 单列，大屏用容器限制内容宽度（避免拉伸） |
| 组件 | 主按钮 Filled Button / 必要时 `ButtonGroup`；输入按 `../recipes/text-fields.md`；进度用 `../recipes/feedback.md` |
| 层级与颜色 | 用排版与留白建立焦点，少用装饰色块；品牌不可变元素可用 `*Fixed`；背景 / 卡片用 `surfaceContainer*` |
| 排版 | 欢迎语可用 `headline*` / `display*`，克制使用 `*Emphasized`；正文 `body*`；按钮 `label*` |
| 动效 | 步骤切换可用较少、可中断的 spatial spec；避免多个同时播放的高光动画；尊重减少动效 |
| 常见错误 | 一屏多个同等强调按钮；忽略大字号与键盘 insets；用底部导航承载引导步骤 |
| 审计条目 | `THEME-02/03`、`COL-03/04/05`、`TYPE-02/06`、`LAYOUT-06`、`STATE-02/05`、`CONTENT-02/04`、`A11Y-01…05` |
| 实现参考 | `../design/principles.md`、`../recipes/buttons.md`、`../recipes/text-fields.md`、`../recipes/feedback.md` |

---

## 8. 加载 / 空 / 错误状态（states，跨页面通用）

**适用**：任何数据页面的非成功态（列表为空、加载中、请求失败、无权限、离线）。

| 维度 | 指南 |
| --- | --- |
| 组件 | 加载用 `LoadingIndicator` / `ContainedLoadingIndicator`（`progress: () -> Float`）或 `LinearWavyProgressIndicator` / `CircularWavyProgressIndicator`；错误提示用 `Snackbar` / 对话框 / 内联错误；空态按内容给清晰的下一步操作 |
| 布局 | 状态区域占主内容位置，不要只停留在局部导致布局跳动；按断点保持相同语义层级 |
| 颜色 | 错误用 `error` / `errorContainer` 角色并配对应 `on*`；空态不要用 error 色；对比度满足 `A11Y-04` |
| 排版 | 空 / 错误说明用 `titleMedium` + `bodyMedium` 两层即可；主操作按钮与重启 / 重试动作明确 |
| 动效 | 加载指示器自动跟随主题 / 系统减少动效；错误提示的进入 / 退出用 effects spec |
| 常见错误 | 只有加载态没有空 / 错误态；把错误只做成颜色变化；用无限旋转动画替代官方 `LoadingIndicator`；未提供重试入口 |
| 审计条目 | `STATE-02`、`COL-01/03/04`、`A11Y-04`、`MOTION-04` |
| 实现参考 | `../recipes/feedback.md`、`../recipes/containers.md`、`../compose-patterns.md` §8 |

---

## 9. 媒体 / 轮播（media / carousel，组合模式）

**适用**：图片浏览、推荐内容横向浏览、主视觉区域。

| 维度 | 指南 |
| --- | --- |
| 布局 | 按 feed 或 supporting 关系决定是否多列；轮播只用于**相关内容**的切换（手势约定见 `../recipes/foundations.md` §3.1） |
| 组件 | 用 `../recipes/carousel.md` 的 multi-browse / uncontained / hero 变体；图片裁剪使用 `MaterialShapes` / `PolygonShape`（`../recipes/shapes.md`） |
| 层级与颜色 | 主视觉（hero）用尺寸与位置建立焦点；遮罩保证文本对比度；不使用 `tertiaryContainer` 配 `primaryContainer` |
| 动效 | 轮播 / 视差效果（如 `carouselParallaxScrollEffect`，1.5.0-alpha28）以官方 API 为准；尊重减少动效 |
| 常见错误 | 轮播承载不相关内容；hero 过多；手写视差动画；文本放在无遮罩的复杂图片上导致对比度不足 |
| 审计条目 | `SHAPE-01/04`、`CONTENT-02/03`、`A11Y-04`、`MOTION-04`、`STATE-04` |
| 实现参考 | `../recipes/carousel.md`、`../recipes/shapes.md`、`../recipes/foundations.md` |

---

## 10. 页面模式速查

| 需要… | 选这个模式 | 先看 |
| --- | --- | --- |
| 从列表点进详情 | 列表-详情 | `../recipes/layout.md` §5 |
| 主内容 + 辅助信息 | 支撑面板 | `../recipes/layout.md` §5 |
| 大量平级内容浏览 | 信息流 | `../recipes/layout.md` §5 |
| 概览 + 主操作 | 首页 / 仪表盘 | `decision-guide.md`、`principles.md` |
| 输入与提交 | 设置 / 表单 | `../recipes/text-fields.md`、`../recipes/selection.md` |
| 检索与筛选 | 搜索 | `../recipes/text-fields.md`、`../compose-patterns.md` §7 |
| 单任务引导 / 登录 | 认证 / 引导 | `principles.md`、`../recipes/buttons.md` |
| 数据为空 / 加载 / 失败 | 状态页 | `../recipes/feedback.md` |
| 图片 / 横向浏览 | 媒体 / 轮播 | `../recipes/carousel.md` |

> 找不到对应模式时：先按 `../recipes/layout.md` 的决策树确定关系，再组合官方组件；不要发明新组件或
> 新 token。完成后按 `../audit/checklist.md` 逐项验收。
