# 开发经验与踩坑记录

> 记录清心记在开发、改版、修复与发布中踩过的坑、根因、做法与验证方式，避免同类问题重复发生。
> 用户可见的改动写入 [CHANGELOG.md](../CHANGELOG.md)；视觉与令牌规范见 [design-system/README.md](../design-system/README.md)；跨项目的通用规范见 [soft-card-design-system](https://github.com/qqq80/soft-card-design-system)。

维护约定：

- 修完一个值得记录的问题，补一条到对应分类，写清「现象 → 根因 → 做法 → 验证」。
- 只记录经过验证的结论；涉及版本号的写明版本，方便回查。
- 只对清心记成立的写在这里；跨项目通用的经验同时同步到通用规范仓库。

---

## 1. 单文件应用与数据

- **唯一的源文件是 `app/src/main/assets/index.html`**。`/workspace/清心记.html` 只是发布副本：改完源文件、跑完自检后再复制，不要直接改副本。
- 应用必须保持**完全离线**：不引外链资源、不请求网络、APK 不声明 `INTERNET` 权限。`scripts/check.mjs` 会检查 `<link>`、`@import`、外链脚本和除项目地址外的一切 `http(s)`。
- 页面恰好有 **2 段内联 `<script>`**：头部主题脚本（在渲染前恢复深/浅色与大字模式，避免闪白）和主逻辑，自检脚本对此有断言；不要合并或新增第三段。
- 状态存在 `localStorage`：主键 `qingxinji_v1`、快照键 `qingxinji_snapshot_v1`，键名不可改。新增字段必须在 `load()` / `norm*` 里做缺省与类型收敛，兼容旧数据与异常导入，**不做破坏性迁移**。
- 存储结构没有 schema 版本锁死之前，读旧备份、旧快照都可能缺字段；所有渲染入口都要能接受空 `records`、空 `items`（回退到 `DEFAULT_ITEMS`）。
- 测试注入数据时，主逻辑的 `state` 在闭包内，`page.evaluate("state")` 拿不到。正确做法是用 `add_init_script` 在页面加载前写入 `localStorage.setItem('qingxinji_v1', JSON.stringify({records:{...}}))`，再 `reload` 或 `goto`。记录结构为 `{"YYYY-MM-DD": {"items": ["keep", ...], "ts": 1}}`，`items` 缺省会回退默认项。

## 2. 布局与样式

- **批量热区规则会覆盖组件原有布局（v1.5.1 踩坑）**：为了满足 44px 热区，末尾统一给一串按钮加了 `display:inline-flex; align-items:center; justify-content:center`，结果把 `.fold-head` 的 `display:flex; justify-content:space-between` 覆盖掉，折叠标题和箭头全部居中、与卡内标题左右错位。
  - 教训：扩热区优先用 `min-height`、`padding`、透明伪元素或覆盖层，**不要批量改已有布局组件的 `display` / `justify-content`**。
  - 这类问题对比度脚本和热区脚本都发现不了，必须看截图或量坐标（如 `getComputedStyle(head).display/justifyContent`、子元素 left 是否等于 padding）。
- 字阶一律走 `--qx-fs-*`，不写死 px；唯一例外是底栏标签 11px（已登记在 `design-system/README.md`）。写死 px 会让大字模式漏放大；替换时注意同值可能已被映射到不同档位（如 12.5→`--qx-fs-sm`、14→`--qx-fs-body`），不要按原 px 猜锚点。
- **深色只换令牌**：所有组件颜色/阴影/材质引用 `--qx-*`，`[data-theme="dark"]` 只出现在令牌定义处，不再写 `[data-theme="dark"] .xxx` 的组件级覆盖，否则维护两份必然漂移。新增阴影或材质先加令牌（浅/深各一份）再引用。
- 对比度下限：正文 4.5:1，大字/图形/焦点环 3:1。
  - 浅色次级文字 `--qx-ink-3` 用 `#647069`；旧的 `#67736C` 在浅绿/日历空格上不达标。
  - 主按钮底色、选中态文字与浅绿底上的文字用 `--qx-accent-strong`（`#187654`，白底与白字 5.59:1、浅绿底 4.91:1），不要直接拿 `--accent` 铺底或当小字色。
  - **不要用 `opacity` 弱化文字**（锁定成就、未来日期、页脚说明等）：低透明度会把对比度拉到不合格，改用弱化底色 + `--qx-ink-3` 或图标弱化。
- 原生控件风格割裂：统计项目选择曾用 `<select>`，在 WebView 里弹出系统原生列表，与圆角卡片风格完全不搭（v1.5.2）。解决方式是胶囊触发按钮 + 自定义底部弹层（两列项目卡片、图标、对勾选中态）。以后新增选择器尽量不用原生 `select` 弹窗；选择弹层记得打开时聚焦**当前已选项**，否则聚焦第一项会再出现一个焦点环，看起来像「同时选中两项」。
- 标签删除按钮曾经嵌在标签按钮内部（`<button><span role="button">×</span></button>`），属于交互元素嵌套，焦点/事件都易出问题；已改为并列按钮（外层 `.tag-wrap`），删除热区用 `::before` 透明层扩到 44px。
- 320px 是窄屏底线：日历在 390px 下靠 `gap:3px` 才能让每格保持约 44px 宽；320px 下再用媒体查询收窄卡片内边距，并给星期条用伪元素补命中宽度。任何新控件都要在 320 宽度复测热区与横向溢出。

## 3. 无障碍与键盘

- **隐藏层防 Tab 穿透**：锁屏 `#lock` 初始必须 `visibility:hidden`，显示时给 `#app` 加 `inert` 并让焦点落到数字键盘；关闭后恢复 `inert=false`、`visibility` 和 `aria-hidden`。隐藏的底部弹层 `#sheet` 初始 `inert`，打开时移除并给 `#app` 加 `inert`，关闭时反过来。只靠 `transform` 移出屏幕或 `opacity:0` 挡不住 Tab。
- 底部弹层统一走 `openSheet()` / `closeSheet()`：设置 `role="dialog" aria-modal="true"`、记录触发元素、打开后焦点移入、Tab 在弹层内循环、Escape 关闭并还原焦点。外层 `#app` / `main` 要 `inert`，否则键盘仍能走到背景。
- 二级页（设置子页）打开时把顶栏/主区/底栏 `inert` 并聚焦返回按钮，关闭时还原；和弹层一样要考虑「锁屏打开时二级页不可被从背景聚焦」。
- 开关用原生 `<button role="switch" aria-checked>` 并同步状态：自绘 `<div>` 开关没有键盘语义；更新 UI 时要同步 `aria-checked`，否则读屏状态和视觉不一致。
- 可点行若是 `div`/`li`，至少加 `role="button"`、`tabindex="0"`、Enter/Space 触发，并纳入统一的 `:focus-visible` 焦点环（`--qx-focus`，对比度 ≥ 3:1）。
- 分段控件用 `role="tablist"` + `role="tab"` + `aria-selected`；日历格子/近 7 天格子的 `aria-label` 要带状态（持戒 / 破戒 / 未记录 / 未到）；Toast 用 `role="status" aria-live="polite"`；底栏 tab 用 `aria-current="page"`。
- 不要禁用页面缩放（移除 `maximum-scale=1,user-scalable=no`）。输入框统一保留 `:focus-visible` 焦点环，不再写 `outline:none` 或只留低对比度阴影。
- 弹层打开时 `openSheet` 默认把焦点放到第一个可聚焦元素；对选择类弹层要用延时（约 60ms，晚于内部 rAF）把焦点移到 `.on` 选中项，并确认弹层仍处于打开状态。

## 4. 动效与显示稳定

- 页面转场 0.32s `cubic-bezier(.22,1,.36,1)`、位移 24px；入场错峰最多 5 项、每档 45ms；不增加更多错峰项。
- 不做装饰性无限循环动画：急救呼吸圈只在弹层打开时播 3 个周期，凯格尔空闲球不常驻呼吸；音频播放中的 `.eq` 是播放状态反馈，作为唯一功能性例外登记在 `design-system/README.md`。
- 所有动效在 `prefers-reduced-motion: reduce` 下关闭（过渡与动画降到近 0）；自测时用 Playwright 模拟该媒体特性确认。
- 弹层/遮罩/锁屏的 `visibility` 过渡要和 `transform` 时长匹配（如 `.sheet` 0.46s 出、关闭后 `visibility 0s linear .46s`），否则要么关闭瞬间消失、要么隐藏后仍可点。
- 底栏不使用 `backdrop-filter`（用 94% 不透明纯色），避免 Android WebView 长时间停留时的渲染异常；记录页隐藏顶部页名胶囊，避免日历吸顶时两层吸顶重叠。

## 5. 产品语义与统计口径

- 日历只保留三态：持戒 / 破戒 / 空（`heatLevel` 返回 `1 / -1 / 0`），1–4 档频次热力只用于洞察热力图等；不要混用到日历格。
- **统计视图粒度必须自洽**：周频率 = 近 8 周（每根柱 = 该周记录所选项目的天数）；月视图 = 近 8 个月（每根柱 = 该月记录所选项目的天数，当月统计到今天并按已过天数折算柱高）。年视图保留「当年 12 个月平均清心值」，作为年度内的月度趋势。
- 图表文案里的「次数 / 天数」必须和实现一致：周图实现是按天计数（每天最多计一次），所以说明写「记录天数」，不要写「次数」。涉及计数的改动先看 `itemCount()` 与 `weekChart()`。
- 统计页折叠分区标题必须左对齐，折叠头、卡内小节标题、图表说明同一左边界；`aria-expanded` 随展开状态同步。此前用居中样式做卡片标题导致「有的居中有的靠左」，已统一靠左（v1.5.1）。
- 记录页月历仍承担「点日期补记」，统计月视图改为月聚合后不要误删记录页的补记入口。

## 6. 历史问题备忘（防回归）

- **记录页日历折叠抖动/卡死**：旧实现用 320ms 滚动时间锁阻止连续触发，快速回顶时锁死；同时浏览器滚动锚定在内容变矮时把 `scrollTop` 顶回 0。现在已移除时间锁并关闭滚动锚定，改以滚动位置 + 下拉手势 + 「月历」按钮触发，不要重新加回时间锁。
- **月历/统计图坐标**：历史上月视图把整月 31 天画在同一个坐标，只露出一个数字；年视图月份标签交错贴住。写 SVG 图表时坐标必须按星期/等分宽度显式算好，先测空数据、单条数据、满数据、跨年、当月未结束五种情况。
- **未来日期**：月历/统计日历里未来的日期不可记录、不可点进保存；当月统计只算到今天。
- **标签删除**：删除结果随备份迁移；标签弹层分「使用 / 管理」模式，管理模式的删除按钮用独立按钮 + 透明命中层，不嵌套。

## 7. 验证与发布

### 每次改动的验证清单

1. `node scripts/check.mjs`（版本/存储键/离线/脚本语法/发布配置等）必须全过。
2. Playwright 审计（临时脚本不入库）：
   - 视口 390 / 320 / 1280；主题浅 / 深；大字模式开 / 关；覆盖五个页面、二级页、底部弹层。
   - 对比度：取 `getComputedStyle` 的前景/背景色（含 `color-mix` 解析后的 rgb），按 4.5:1 / 3:1 判定。
   - 热区：量可交互元素的 `getBoundingClientRect()`；对视觉小件检查 `::before/::after` 或命中层是否补足 44×44。
   - 溢出：以 `document.documentElement.scrollWidth <= clientWidth` 为准；装饰性 SVG 越界可能被误报，需确认不产生文档横向滚动。
   - 键盘：Tab 顺序、锁屏/弹层/二级页焦点限制与还原、Escape 关闭、Enter/Space 开关与行。
   - 减弱动态：模拟 `prefers-reduced-motion: reduce` 后确认过渡/动画接近 0。
   - 语义：`role`、`aria-selected`、`aria-current`、`aria-checked`、日历状态标签。
3. **看截图**：自动审计覆盖不了对齐/居中/间距这类视觉问题（折叠标题居中就是漏网项），分辨率 390×2 截图逐页看，折叠区展开后再看一次，明暗各看一次。
4. 有数据变化时，用注入样例数据的方式核对图表数值与高度，别只看空状态。

### 发布（每次发版）

1. 版本号四处联动：`app/build.gradle` 的 `versionCode` +1、`versionName`；`index.html` 的 `APP_VERSION`；`README.md` 当前版本与「升级提示」（保留旧提示在下方）；`CHANGELOG.md` 顶部新增 `## vX.Y.Z`（发布工作流会按该标题取 Release 说明）。
2. `cp app/src/main/assets/index.html /workspace/清心记.html` 后再跑 `node scripts/check.mjs`。
3. `git add -A && git commit && git tag -a vX.Y.Z -m "vX.Y.Z"`；推送 `main` 与标签（推送凭据从本地环境/会话中取，用完 `unset`，**不要把 token 写进仓库、脚本或提交信息**）。如遇推送鉴权失败，用 `https://<github-username>:<token>@github.com/...` 配合 `git -c credential.helper=` 推送，不要用 `x-access-token` 形式。
4. 等 Actions 的 Release 工作流成功（只认 `v*` 标签）；下载 Release 的 APK 到 `/workspace/清心记-vX.Y.Z.apk`。
5. 交付前校验：
   ```bash
   apksigner verify --print-certs 清心记-vX.Y.Z.apk
   aapt2 dump badging 清心记-vX.Y.Z.apk | grep -E "^package:|application-label:"
   unzip -p 清心记-vX.Y.Z.apk assets/index.html | sha256sum
   sha256sum 清心记.html
   ```
   内嵌 `assets/index.html` 与网页版哈希一致、versionCode/versionName 正确、签名证书不变才算完成。
6. 最后用文件交付工具把 `/workspace/清心记.html` 与 APK 一起呈现。
