# M3E 设计原则与表现力指南

> 用途：设计新界面或评审现有界面时，先在这里建立判断标准；再用 `decision-guide.md` 落到
> token / 组件，最后用 `../audit/checklist.md` 逐条审计。
> 来源：`../expressive-design-tactics.md`（7 大表现力战术，官方
> [Start building with Material 3 Expressive](https://m3.material.io/blog/building-with-m3-expressive)，
> 2025-05）、`../design-research.md`（HCT / 可读性 / 动效 / 无障碍研究）、`SKILL.md` 的 8 条设计原则、
> `../m3e/design-system.md`。数值与 API 以 `../design-tokens.md` 和 `../recipes/INDEX.md` 为准。

## 怎么用

| 场景 | 顺序 |
| --- | --- |
| 新页面 | 本文件定层级与手段 → `decision-guide.md` 选 token / 组件 → `../audit/checklist.md` 验收 |
| 改版 | `../audit/workflow.md` 先找出问题条目 → 回本文件确认设计意图 → 按 `decision-guide.md` 修复 |
| 设计评审 | 每个结论写清「原则 → 界面证据 → checklist ID」三段，不凭主观喜好下结论 |

底线：只使用已有角色、组件和 token 值，不发明颜色、尺寸或 API（数据优先级见 `../recipes/INDEX.md`）。

## 一、8 条设计原则（速查）

| # | 原则 | 含义 | 落地手段 | 反模式 | 深入 |
| --- | --- | --- | --- | --- | --- |
| 1 | **色彩即层级** | 用颜色角色而不是装饰表达重要度与分组 | `primary` / `secondary` / `tertiary` 角色分工；`surfaceContainer*` 分层；`*Fixed` 用于跨明暗不变的元素 | 所有容器同色；用随机色块做强调；只靠颜色区分状态 | `../design-tokens.md` §1、`decision-guide.md` §2 |
| 2 | **形状多样** | 形状是沟通工具，混搭制造张力或统一感 | 8 档 `Shapes`；35 个 `MaterialShapes` 预设；`PolygonShape` / 形变 | 全界面单一圆角；用形状变化表示不存在的状态 | `../recipes/shapes.md`、`decision-guide.md` §4 |
| 3 | **弹簧动效** | 用物理而非时间曲线表达运动 | `MotionScheme.expressive()` / `.standard()`；spatial 与 effects 分开 | 手写缓动 / 写死时长；所有动画都弹跳；忽略减少动效设置 | `../m3e/motion-physics.md`、`decision-guide.md` §5 |
| 4 | **可变字体排版** | 用字重、字号、颜色、间距建立编辑式层级 | 15 基础样式 + 15 `*Emphasized` 槽位；可变字体轴 | 随处加粗；用字体大小硬撑层级；200% 字号下截断 | `../design-tokens.md` §2、`decision-guide.md` §3 |
| 5 | **容器分组** | 相关内容放进容器，减少认知负担 | 按重要度选 `surfaceContainerLowest…Highest`；用间距与节奏代替描边 | 信息不分组；每块都套卡片；用分隔线代替留白 | `decision-guide.md` §2、`../recipes/layout.md` |
| 6 | **自适应组件** | 内容随屏幕窗口重排，而不是拉伸 | 5 档断点；canonical 布局；`ShortNavigationBar` / `WideNavigationRail` | 用 `screenWidthDp` 手算断点；大屏把卡片拉宽；双导航 | `../recipes/layout.md`、`../layout-checklist.md` |
| 7 | **高光时刻** | 1–2 个令人愉悦的交互瞬间连接情绪 | 组合形状 + 色彩 + 排版 + 动效 + 容器 | 每个交互都做特效；高光与主任务无关 | `../expressive-design-tactics.md` §7 |
| 8 | **图标** | 图标承担识别与节奏，不制造噪音 | 优先 Material Symbols；显式声明 `material-icons-core` | 使用扩展图标集（体积膨胀）；缺 `contentDescription` | `../recipes/icons.md` |

## 二、7 大表现力战术

来源：`../expressive-design-tactics.md`（官方 7 大战术，按「做法 → 注意 → 审计点」提炼）。

### 1. 形状多样（Use a Variety of Shapes）

- **做法**：混搭圆角与直角、经典形状与抽象形状，用对比制造视觉张力或统一感；在需要突出某个元素时
  打破周围形状风格。
- **注意**：小尺寸形状会让关键操作显得不重要。
- **审计点**：形状是否承担了真实语义（选中、展开、状态变化）？是否只是随机变化？
  → `../audit/checklist.md` `SHAPE-*`

### 2. 丰富而细腻的色彩（Apply Rich and Nuanced Colors）

- **做法**：用 `surfaceContainer*` 分层建立视觉层级；用 `primary` / `secondary` / `tertiary` 对比
  区分主次操作；`*Fixed` 角色用于明暗主题下必须保持一致的品牌元素或插画。
- **注意**：没有对比，元素会糊在一起；对比过强则层级混乱。
- **审计点**：主操作是否由颜色层级自然引导？容器配对是否正确？容器是否与 `on*` 配对？
  → `../audit/checklist.md` `COL-*`

### 3. 用排版引导注意力（Guide Attention with Typography）

- **做法**：用强调样式、更大字号、更重字重、颜色与间距制造编辑式层级；在内容块之间使用完整的
  字阶而不是只有「大 / 小」两档。
- **注意**：可变字体与 `*Emphasized` 槽位是 M3E（1.5.0 线）能力，1.4.0 只有 15 个基础样式。
- **审计点**：是否只用了少数几个字号？是否用字号而不是层级承担导航？大字模式下是否截断？
  → `../audit/checklist.md` `TYPE-*`

### 4. 用容器强调内容（Contain Content for Emphasis）

- **做法**：用尺寸、间距、节奏、相似性分组；用 surface container 区分组；把最重要的内容放在
  最大留白与最亮的表面映射上。
- **注意**：未分组的信息会混在一起；不要每块内容都套卡片，层级会被抹平。
- **审计点**：同一层级是否使用同一容器角色？是否出现「卡片里套卡片」？
  → `../audit/checklist.md` `COL-*`

### 5. 自然流畅的动效（Add Fluid and Natural Motion）

- **做法**：主题层选择 `MotionScheme.expressive()` 或 `.standard()`；自定义动画取
  `MaterialTheme.motionScheme` 的 spatial / effects spec；用形状形变与表面反馈表达状态变化。
- **注意**：effects（颜色 / 透明度）不应过冲；尊重系统「移除动画」。
- **审计点**：是否存在手写 `tween` / `spring` 绕过 `MotionScheme`？是否处理减少动效？
  → `../audit/checklist.md` `MOTION-*`

### 6. 利用组件灵活性（Leverage Component Flexibility）

- **做法**：按窗口宽度换组件与布局，而不是缩放同一套组件；导航从 compact 的短底栏到宽屏的
  宽导航轨；大屏应「重组」而不是「拉伸」。
- **注意**：`ModalNavigationDrawer` 等基线组件在 M3E 中已淘汰。
- **审计点**：断点判断是否正确？各断点组件是否按规范替换？
  → `../audit/checklist.md` `LAYOUT-*`、`COMP-*`

### 7. 组合战术创造高光时刻（Combine Tactics to Create Hero Moments）

- **做法**：把形状、色彩、排版、动效、容器组合成一个「聚焦机制」，放在产品最关键的一两次交互上
  （例如完成目标、支付成功）。
- **注意**：**每个产品最多 1–2 个**，保持短促但令人愉悦；过多会分散注意力。
- **审计点**：高光时刻是否绑定关键产品动作？是否超过 1–2 个？
  → `../audit/checklist.md` `MOTION-*`、`CONTENT-*`

## 三、从需求到界面的设计流程

1. **定焦点**：写出这一屏唯一的主动作或主信息。说不出来就先别选组件。
2. **排层级**：用容器分组 + surface 角色排出 2–3 层；确定哪一层使用 `primary` / `tertiary` 强调。
3. **选组件**：按 `../components-catalog.md` 和 `../recipes/INDEX.md` 选 ✅ 变体，避开淘汰组件
   （见 `SKILL.md` 的淘汰表）。
4. **定排版**：从字阶选出一个标题层级、一个正文层级、一个标签层级，必要时加 `*Emphasized`。
5. **加动效**：先由主题提供 `MotionScheme`；只对关键状态变化补充自定义 motion spec。
6. **验边界**：按 `../layout-checklist.md` 过断点；检查 200% 字号、RTL、减少动效、深色模式。
7. **做审计**：按 `../audit/workflow.md` 逐屏过 `../audit/checklist.md`，记录条目 ID 与证据。

## 四、评审时先问的四个问题

1. **第一眼落在哪里？** 是否与这一屏的主任务一致？（容器的亮度、大小、颜色、排版是否共同指向它）
2. **最重要的操作是否容易找到？** 主操作与次操作是否有清晰的颜色 / 尺寸 / 位置层级？
3. **去掉颜色和动效后层级还在吗？** 灰度查看截图，层级应仍然成立（无障碍与低端设备兜底）。
4. **边界条件下还成立吗？** 跨 600 / 840 / 1200 / 1600dp 断点、200% 字号、RTL、减少动效、
   深色主题与动态取色回退。

> 任一问题答「否」时，回到 `../audit/checklist.md` 找对应条目并给出证据（`file:line` 或
> Preview / 截图描述），不要只写主观评价。

## 五、常见反模式

| 反模式 | 问题 | 对应原则 |
| --- | --- | --- |
| 纯 M3 观感（仍用 `SegmentedButton`、`BottomAppBar`、基线 `NavigationBar` 等） | 未采用 M3E 当前推荐 | 6 |
| 全屏单一圆角、所有卡片同色 | 无层级、无张力 | 1、2、4 |
| 到处加粗 / 到处用主色 | 强调失去意义 | 1、3 |
| 大屏只把卡片拉宽 | 没有重组内容 | 6 |
| 手写 `tween` / 固定时长替代 `MotionScheme` | 与系统动效不一致，可能无法中断 | 3、5 |
| 硬编码颜色值 / 15dp、22dp 等魔法数字 | 破坏主题与 8dp 网格 | 1、5 |
| 每屏都有多个「高光」动画 | 注意力被分散 | 7 |
| 忽略大字号、RTL、减少动效 | 无障碍不达标 | 4、6 |

具体判定标准、严重级别与验证方式见 `../audit/checklist.md`。

## 来源

- `../expressive-design-tactics.md` — 7 大表现力战术（m3.material.io 官方博客，2025-05）
- `../design-research.md` — HCT 色彩科学、可读性、动效模式、无障碍基础
- `../m3e/design-system.md` / `../m3e/color-typography-shape.md` / `../m3e/motion-physics.md` — M3E 精要笔记
- `../design-tokens.md`、`../recipes/` — 数值与实现规格的唯一权威来源
- 知识基线：`../version-baseline.md`（2026-12-08）
