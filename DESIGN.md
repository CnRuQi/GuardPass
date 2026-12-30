# DESIGN.md — GuardPass Miuix 设计系统契约

## 1. 模式与范围
- Work Type: Brownfield Redesign（Miuix 底座整体重建） | Surface Mode: `Operate`（密码检索与安全操作）+ `Read`（设置/同步说明）
- 底座: `top.yukonga.miuix.kmp:miuix-android:0.7.2` + Compose BOM `2025.11.00`；保留 `AppRoute`、Room、AES-GCM、BiometricHelper、WebDAV、SecureClipboard 业务契约
- 根导航 4 项 Miuix `NavigationBar`：密码库 / 收藏 / 分类 / 设置（保留文本标签，`AppNavigationTest` 依赖 `useUnmergedTree` 唯一节点，故 Vault 大标题用「密码保险库」、胶囊用「收藏夹」避让重名）；`Search`、`Editor` 为二级页用 `SmallTopAppBar` + 返回

## 2. 视觉母题、配色与深度策略
- Visual Motif: **Vault Slate（冷钢卡匣）** — 冷静、克制、可信赖的安全工具感；浅色冷瓷灰画布 + 纯白分组卡，深色石墨蓝灰底 + 亮蓝高对比主色（非纯黑）
- Palette Strategy: Committed（安全蓝为主锚，分类色仅作小面积图标辅助；密码强度必须「颜色 + 文字标签」双编码）
- Depth Strategy: 表面明度递进（画布 `surface` → 卡匣 `surfaceContainer` → 输入内嵌 `secondaryContainer`），不靠大面积毛玻璃与投影堆叠

## 3. 构图原型与区块节奏
- 密码库/收藏：大标题 `TopAppBar`（右侧搜索、添加 IconButton）→ 紧凑安全概览 `Card`（总条数/当前筛选/本地加密说明，仅用真实 state 字段）→ 分类横向筛选胶囊行（`LazyRow` + `Card`/`Surface` 选中态）→ 密码卡匣列表（`LazyColumn` + `Card`，条目内：分类图标徽标 + 标题/用户名 + 一键复制与收藏 48dp 热区按钮）
- 搜索页：`SmallTopAppBar`（内嵌 `InputField` 或返回 + `TextField`）→ 即时结果列表 / 无结果 Empty（给「清除搜索」动作）/ 错误 Error（可恢复）
- 分类页：分组 `Card` 列表（`BasicComponent`/`SuperArrow`，名称 + 条目计数 + 编辑/删除），顶部主按钮「新建分类」→ `SuperDialog` 输入
- 设置页：`SmallTopAppBar`/`TopAppBar` + 分组 `SmallTitle` 与 `Card`：外观（主题模式 `SuperDropdown` 或 `SuperSpinner`：跟随系统/浅色/深色，SharedPreferences 持久化并真实驱动 `MiuixTheme`）、WebDAV 配置（`TextField` 组）、连接测试与同步（状态内联卡 + 进度）、加密导入/导出（密码二次确认 `SuperDialog`）
- 编辑器 `EntryEditorScreen`：类型分段选择（`TabRow` 或 `TabRowWithContour`）→ 基础信息 `Card`（标题/用户名）→ 凭据 `Card`（密码 `TextField` + `PasswordVisualTransformation` + `trailingIcon` 显隐切换 + 强度 `LinearProgressIndicator` 与文字）→ 归属与备注 `Card`（分类选择、URL、多行备注）→ 底部保存/删除安全隔离；提交中禁用防重，未提交不禁用，校验失败 `FocusRequester` 聚焦首错字段

## 4. 字体栈与光学层级
- 字体族：`FontFamily.Default`（系统中文字体），中文仅 `FontWeight.Normal`(400) 与 `FontWeight.SemiBold`(600)/`FontWeight.Bold`(700)，禁 200/500 中文主字重与 800、禁斜体
- 覆写 `defaultTextStyles`：`title1` 32sp/600、`title2` 24sp/600、`title3` 20sp/600、`title4` 18sp/600、`headline1` 17sp/600、`subtitle` 14sp/600、`body1` 16sp/400、`body2` 14sp/400、`main` 16sp/400、`paragraph` 16sp/400、`footnote1` 13sp/400、`footnote2` 11sp/400
- 统计数字/密码长度用 `.copy(fontFeatureSettings = "tnum")`；触控热区一律 `>=48.dp`，图标按钮必须有 `contentDescription`

## 5. 语义 Token 映射（Light / Dark，经 WCAG 对比度实测）
| Semantic / Miuix Role | Light | Dark | 用途与实测对比 |
| :--- | :--- | :--- | :--- |
| `surface` / `background` | `#F2F5FA` | `#12161F` | 页面画布（Scaffold / TopAppBar `color`） |
| `surfaceContainer` / `surfaceVariant` | `#FFFFFF` | `#1B2230` | Card 卡匣底色（Miuix Card 默认取 `surfaceContainer`） |
| `secondaryContainer` / `surfaceContainerHigh` | `#E8EEF9` | `#253046` | TextField 默认底色 / 内嵌填充 |
| `onSecondaryContainer` | `#233044` | `#D6E0F0` | 输入标签与次容器文字（11.4:1 / 9.9:1） |
| `primary` / `onPrimary` | `#1B63D9` / `#FFFFFF` | `#6EA8FF` / `#0B1526` | 主按钮/选中态（5.5:1 / 7.6:1） |
| `primaryContainer` / `onPrimaryContainer` | `#DCE8FF` / `#123B7A` | `#1E355E` / `#A9CBFF` | 选中胶囊/徽标容器（8.8:1 / 7.3:1） |
| `tertiaryContainer` / `onTertiaryContainer` | 同 `primaryContainer` | 同 `primaryContainer` | 强调容器安全别名 |
| `onBackground` / `onSurface` / `onSurfaceContainer` | `#141B26` | `#ECF1F8` | 主文字（>13:1） |
| `onBackgroundVariant` / `onSurfaceVariantSummary` / `onSurfaceVariantActions` / `onSurfaceContainerVariant` / `onSurfaceContainerHigh` | `#4A5568` | `#A3AEC2` | 摘要/次级文字（>=6.8:1，覆盖 Miuix 低对比默认灰） |
| `outline` | `#738198` | `#6E7E99` | 交互描边（>=3.8:1） |
| `dividerLine` | `#DDE3EE` | `#2A3548` | 分组内非交互分隔线 |
| `error` / `errorContainer` / `onErrorContainer` | `#D92D20` / `#FDF0EF` / `#8F1D14` | `#FF8A80` / `#3B1518` / `#FFD2CC` | 错误与危险动作（>=4.8:1） |
| 扩展 `LocalGuardPassColors.success` / `warning` | `#16794C` / `#8A5A00` | `#5CD694` / `#E8B45A` | 强度强/中、同步成功提示（配文字，不单色表意） |

## 6. 组件解剖、五态与默认否决（Plan Self-Test）
- 五态：Vault（Loading 进度条 / 空库引导新建 / 筛选无结果清空筛选 / `error` 与 `actionError` 可关闭重试 / Ideal）；Settings（未配置 / 连接中 Loading / 连接失败 Error / 成功 Ideal / 部分同步提示）
- `SuperDialog`（删除条目、删除分类、覆盖恢复确认）与 `SuperBottomSheet` 必须处于 Miuix `Scaffold` 弹窗宿主内；若内层嵌套 `Scaffold` 则内层设 `popupHost = {}`
- 动效：使用 Miuix `Card` `PressFeedbackType.Sink` 与原生开关/按钮反馈；搜索输入与复制密码零开启动画；禁 `scale(0)`；`@Preview` 提供浅色与深色双预览
- Plan Self-Test：与「小日常」晨绿纸感母题完全不同色域与结构（冷钢蓝 + 安全卡匣密度 vs 暖纸绿 + 进度环与月历）；否决 Glass 毛玻璃堆叠、Material3 NavigationBar/AlertDialog 残留、仅长按/仅悬停才显示复制与编辑、纯色表示密码强度
