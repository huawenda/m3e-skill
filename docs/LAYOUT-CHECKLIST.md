# Layout 检查清单

> 用途：写 Compose 布局时逐条对照，写完一屏过一遍。
> 规则依据：`skills/m3e/references/recipes/layout.md`（数值来自官方快照 `2026-12-08_15-50-10`，
> 版本基线 material3 1.5.0 / material3.adaptive 1.3.0）。

## 怎么用

| 场景 | 从哪开始 |
| --- | --- |
| 新页面 | 1 结构 → 2 度量 → 3 响应 → 4 模板 → 5 实现 |
| 改现有页面 | 直接跑 5 实现检查表，出问题回到对应层 |
| 评审 / 自查 | 5 + 6 |

验证手段只有三个，都别再靠"看起来对"：

- **拖窗口**：Resizable AVD 或桌面模拟器，跨 600 / 840 / 1200 / 1600
- **量尺寸**：Layout Inspector 看实际 padding 与宽高
- **并排比**：`@Preview(widthDp = 412 / 700 / 1000 / 1300 / 1700)`

---

## 1. 结构层（bars / rails / panes）

| 项 | 规则 |
| --- | --- |
| Panes | **所有内容必须在 pane 里**；1–3 个；至少一个 flexible |
| Bars | 只放 app bar / navigation bar，可跨单 pane 或全宽 |
| Rails | pane 外围空间，放 nav rail、toolbar、FAB、chat 输入 |
| Safety region | 系统 UI 区，不放主内容 |
| 分组 | 默认隐式（同底色 + 邻近）；需要边界时才用描边 / 分隔线 |

- [ ] 没有内容裸放在窗口上
- [ ] pane 数量在 1–3 之间，多栏时至少一个 flexible
- [ ] 固定栏宽度是 360 / 412（不是魔法数字）
- [ ] drag handle 的触控目标 ≥ 48dp

## 2. 度量层（栅格 / 间距 / 标尺）

| 项 | 规则 |
| --- | --- |
| 顺序 | 先列 → 再 bars / rails → 最后 panes |
| 列 | 断点变大先加列，不是拉宽同一列 |
| 边距 | compact **16dp**；medium 及以上 **24dp** |
| 列间距 | 8dp 系，16dp 起 |
| pane 间距 | **恒 24dp**，不随断点改 |
| 刻度 | `space100 = 8dp`；只允许 2/4/6/8/10/16/24/32/48… |
| 优先级 | padding > gap > margin；margin 只用于布局层 |
| 行宽 | 正文 40–60 字符 |
| 标尺 | bar & safety / title / content / margin 四类，靠统一常量 + insets |

- [ ] 左右边距对称，且是 16 或 24
- [ ] 每列等宽（`GridCells.Fixed`），列间距相等
- [ ] 多栏页面的栅格对齐的是 **pane 内边缘**，不是窗口边缘
- [ ] 所有模块共用同一个边距常量，没有各写各的
- [ ] 没有给栅格画描边 / 背景来"展示栅格"
- [ ] 没有 15dp、22dp 这类非刻度值
- [ ] 组件内部没有用 `margin` 顶间距

## 3. 响应层（断点 / 策略）

| 断点 | 宽度 | 推荐 pane | 导航 | 边距 |
| --- | --- | --- | --- | --- |
| Compact | < 600 | 1 | bar / modal rail | 16 |
| Medium | 600–839 | 1 | rail 或 bar | 24 |
| Expanded | 840–1199 | 2 | rail | 24 |
| Large | 1200–1599 | 2 | rail | 24 |
| Extra-large | ≥1600 | 2（可 3） | expanded rail | 24 |

- [ ] 断点用 `currentWindowAdaptiveInfoV2()`，没有用 `screenWidthDp` 自己算
- [ ] pane 数与断点表一致；medium 双栏只用于低密度内容，且各 50%
- [ ] 跨档五问有明确答案：reveal / divide / resize / reposition / swap
- [ ] pane 级策略明确：show & hide / levitate / reflow
- [ ] 组件级策略没有和 pane 级混为一谈
- [ ] swap 的组件功能等价（没有 button 换 chip）
- [ ] 大屏是"多露内容 / 加栏"，不是"把卡片拉宽"

## 4. 内容模板（canonical）

| 关系 | 模板 | 窄屏 | 宽屏 |
| --- | --- | --- | --- |
| 列表 → 详情 | list-detail | 单栏，详情有返回 | 双栏，选中态只在列表 |
| 主 + 辅 | supporting pane | 辅在下方 / bottom sheet | 辅在侧边，固定 360dp |
| 平级、无限浏览 | feed | 单列占满 | 多列，列数随断点增加 |

- [ ] 先判断关系，再决定分栏（没有把父子关系做成 supporting）
- [ ] list-detail：无选中时详情栏有占位，不是空白
- [ ] list-detail：双 → 单切换后回到之前那个视图，保持一致
- [ ] 详情之间切换保存了已读 / 滚动位置

## 5. 实现检查表（代码层）

- [ ] 多栏用 `ListDetailPaneScaffold` / `SupportingPaneScaffold`，不是手写 `Column` / `Row`
- [ ] 导航用 `NavigationSuiteScaffold` 或按断点显式选组件，没有双导航
- [ ] 自定义 Composable 都接受 `modifier`
- [ ] 组件不持有业务状态
- [ ] 文案没有硬编码在库组件里
- [ ] 密度没有默认开启，触控目标 ≥ 48dp
- [ ] 200% 字号下不截断、不遮挡关键操作
- [ ] RTL 用 `start` / `end`，方向图标用 `AutoMirrored`
- [ ] Layout Inspector 的实际数值与本文表格一致
- [ ] `./gradlew assembleDebug testDebugUnitTest lintDebug` 全绿

## 6. 高频错误

1. medium 开双栏放高密度内容。
2. 两个 pane 都设 fixed，布局装不满。
3. 把"空间变大"做成"卡片拉宽"。
4. supporting pane 用了 persistent 拖拽记忆。
5. 自己写 `if (width < 840.dp) Column else Row`。
6. 把 side sheet 当通用第三栏（只有 extra-large 允许，且 Compose 无 `SideSheet` API）。
7. 组件内部用 `margin` 顶间距。
8. 间距随手写 15 / 22dp。
9. 多栏页面的栅格按窗口对齐，忽略了 rail 和 pane 内边缘。
10. 用 `GridCells.Adaptive` 做表单类布局，列数随宽度乱跳。

## 附：数值速查

| 项 | 值 |
| --- | --- |
| 断点 | 600 / 840 / 1200 / 1600 |
| 页面边距 | 16（compact）/ 24（其余） |
| pane 间距 | 24 |
| fixed pane | 360（expanded）/ 412（large、extra-large） |
| side sheet 上限 | 400 |
| 间距基准 | `space100 = 8dp` |
| 正文行宽 | 40–60 字符 |
| 触控目标 | ≥ 48×48dp |
| 密度步长 | 4dp / 档，字号不变 |
