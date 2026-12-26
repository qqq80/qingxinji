# 清心记 · 设计规范

界面视觉的单一来源：配色、字体层级、圆角、间距、触控尺寸。

> 本目录是**清心记专用版**（`--qx-*` 令牌、含业务语义，如清心值 / 持戒三态）。从同一套视觉抽出的**通用版**（`--ui-*` 令牌、不绑定业务、可直接复用到其它项目）在 [qqq80/soft-card-design-system](https://github.com/qqq80/soft-card-design-system)，在线预览 https://qqq80.github.io/soft-card-design-system/ 。

| 文件 | 作用 |
|---|---|
| `qingxinji-design-tokens.css` | 变量定义（`:root` 浅色 + `[data-theme="dark"]` 深色），118 条 `--qx-*` |
| `qingxinji-design-system.html` | 规范说明页 v1.0（旧版视觉，保留存档） |
| `qingxinji-design-system-v2.html` | **当前规范页 v1.4**：Miuix / Melody 风格改版后并对齐通用规范 v1.1 的完整规范——色彩、字阶、间距 / 圆角 / 阴影、布局导航、组件活样例、动效时长与曲线、深浅色 / 大字 / 无障碍底线、Do & Don't（单文件，浏览器直接打开，支持深浅色切换与色块复制 HEX） |

## 与 `index.html` 的关系

`app/src/main/assets/index.html` 的 `<style>` 开头内嵌了同一份 token 定义（数值与本目录 css 逐项一致），并把旧变量名（`--bg`、`--card`、`--ink`、`--accent`、`--warn`、`--hm0…`）保留为别名指向 `--qx-*`：

- 改颜色 / 字阶 → 只改 `--qx-*` 一处，浅色与深色一起生效；
- 旧规则里的 `var(--accent)` 等仍可用，不必全量重写；
- 文字与按钮用 `accent-strong` / `on-accent`（保证对比度），`accent` / `accent-2` 只留给图形与装饰。

## 约定

- 颜色写十六进制；文字与底色对比度 ≥ 4.5:1（大字 ≥ 3:1）；
- 字号只用 10 级（34 / 28 / 24 / 17 / 16 / 15 / 13 / 12），下限 12px；
- 圆角只用 10 / 14 / 20 / 999 四档，仅勾选框、图例色块、印章等 ≤6px 微件例外；
- 可点区域不小于 44px 高（视觉尺寸可更小，用透明热区补，相邻热区不重叠）；
- 间距走 4px 网格；高密度行内微距保持原值，避免破坏信息密度。

## 项目例外（已登记）

- 底栏标签唯一使用 11px 字号（其余文字 ≥ 12px），未选中字重 600。
- 底栏为 94% 不透明纯色（不用 `backdrop-filter`），换取 Android WebView 长时间停留时的渲染稳定。
- 顶栏页名胶囊在记录页不显示：记录页上滑时日历跟手折叠吸顶，避免两层吸顶重叠。
- 音频播放中的 `.eq` 三点指示为功能性无限循环（播放状态反馈），不属于装饰动画；其余元素不做常驻无限循环，急救呼吸圈仅在弹层打开时播放 3 个周期。
- 开关视觉 46×28（凯格尔小开关 34×19），用透明伪元素把命中区扩到 44 高；日历日期与首页星期在 320px 窄屏下同样靠透明命中层补足 44。

## 改规范的顺序

1. 先改 `qingxinji-design-tokens.css`；
2. 同步到 `index.html` 的 `:root` / `[data-theme="dark"]` 以及 `qingxinji-design-system.html` 里内嵌的同一段值（三处逐项一致）；
3. 跑 `node scripts/check.mjs`，通过后再提交 / 发版。
