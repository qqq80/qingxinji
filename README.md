# 清心记

> 无广告 · 完全离线 · 数据只留在本机的自我记录与修心工具

## 界面预览

| | | |
|---|---|---|
| ![首页](docs/img/screen-home.png) | ![记录](docs/img/screen-record.png) | ![统计](docs/img/screen-stats.png) |
| ![冲动急救](docs/img/screen-sos.png) | ![凯格尔](docs/img/screen-kegel.png) | ![我的](docs/img/screen-me.png) |

首页一屏呈现连续持戒、清心值与高危时段提示，「记录今日」常用项置顶、其余折叠；记录页是月度三态日历，当日记录默认只显示常用项与已记录项，点进房事/自慰/遗精/欲望来袭可顺手选诱因；统计页提供按自然周（周一至周日）统计的周频率、月视图与年度回顾；冲动急救内置引导呼吸与个人预案；修心页含呼吸练习、百日计划与凯格尔训练。

**桌面小组件**（2×2 小卡 + 4×2 大卡，跟随系统深浅色，点「冲动急救」直达急救弹层）：

![桌面小组件](docs/img/widget-preview.png)

## 下载

| 形态 | 获取方式 |
|---|---|
| 安卓 APK | 打开 [Releases](https://github.com/qqq80/qingxinji/releases/latest)，下载最新的 `qingxinji-vX.Y.Z.apk` 安装（首次需允许「安装未知来源应用」） |
| 网页版 | 下载本仓库的 `app/src/main/assets/index.html` 双击打开；手机上用浏览器打开后「添加到主屏幕」，即可以全屏 App 方式使用 |

当前版本：**v1.5.9**（`versionCode 38`）· 要求 Android 8.0+（API 26）· 完整版本记录见 [CHANGELOG.md](CHANGELOG.md)

> **升级提示（v1.5.9）**：工程维护版：把连续天数、日评分、自然周 / 月 / 年度统计的口径抽成 `index.html` 内的纯函数区段，并新增 `scripts/test.mjs`（47 项回归断言，发版工作流自动运行）；页面行为与数据较 v1.5.8 无变化，仍不联网，直接覆盖安装即可。

> **升级提示（v1.5.8）**：文档与工程维护版：「数据与隐私」的权限说明修正为如实列出 `VIBRATE` / `RECEIVE_BOOT_COMPLETED` / `POST_NOTIFICATIONS` 三项及用途；发布检查新增 Android 权限白名单（出现任何其他权限即失败）；发布工作流的 GitHub Actions 升级到当前主版本。功能、数据结构与权限较 v1.5.7 无变化，仍不联网，直接覆盖安装即可。

> **升级提示（v1.5.7）**：修复记录页日历左右滑动（跟手拖动、方向切换动画、选中日期与下方记录同步、到当前月后越界回弹，滑动后不再误吞点击）；诱因支持新增、删除与恢复默认，首页记录今日 / 记录页单项弹层 / 冲动急救 / 事前预案四处可就地管理，并新增「我的 → 记录与目标 → 诱因管理」；删除标签、诱因、预案、删除签到、清空当天与清空全部记录后会在底部弹出带「撤销」的卡片提示，8 秒内可恢复。数据与权限不变，仍不联网，直接覆盖安装即可。

> **升级提示（v1.5.6）**：统计「周频率」改为自然周（周一至周日，横坐标标周一日期）；首页「记录今日」与记录页「当日记录」改为常用置顶 + 其余折叠，默认只显示 5 个核心项，可在「记录项配置」里自定义常用；「当时的诱因」只与房事 / 自慰 / 遗精 / 欲望来袭绑定，勾选后才出现，点进这几项可直接选诱因。数据结构、存储键与权限不变，仍不联网，直接覆盖安装即可。

> **升级提示（v1.5.5）**：「我的」新增「桌面小组件」入口，可直接预览两种卡片并点按钮由系统弹窗确认添加到桌面（无需再长按桌面找组件）；记录页日历新增左右滑动切换上下月。功能与数据结构向后兼容，仍不联网，直接覆盖安装即可。

> **升级提示（v1.5.4）**：小版本维护，功能、权限与数据结构较 v1.5.3 无变化，仍不联网；README 补充桌面小组件卡片示例。签名证书与历史版本一致（`DD:63:4B:F0:…:D1:AC`），可直接覆盖安装，无需卸载重装。

> **升级提示（v1.5.3）**：桌面小组件全新样式并对齐 App 界面风格（白底大圆角、清心绿点缀，跟随系统深浅色），并新增 4×2 大卡片：左侧连续持戒天数与清心值，右侧今日完成项目与目标进度条；原有 2×2 小卡片同步更新。已添加过小组件的会自动变更为新样式，长按桌面 → 小组件可再添加大卡片。数据结构与权限不变（仍不联网），直接覆盖安装即可。

> **升级提示（v1.5.2）**：统计页的统计项目选择不再调用系统原生下拉弹窗，改为与全应用一致的底部弹层（两列项目卡片，带图标与选中标记，支持键盘与焦点还原）；数据与存储键不变，直接覆盖安装即可。

> **升级提示（v1.5.1）**：本次修复统计页折叠分区标题被统一居中规则覆盖、与卡片内标题和说明左右错位的问题，折叠标题与图表说明统一左对齐；统计「月视图」由当月每日状态日历改为近 8 个月的月度聚合柱图（每根柱子代表该月记录所选项目的天数，当月统计至今天），与「周频率」的近 8 周口径对齐，数据与存储键不变，直接覆盖安装即可。原 v1.5.0 规范对齐说明保留在下方。

> **升级提示（v1.5.0）**：本次按《清心记设计规范 v1.4》与通用规范 v1.1 做无障碍与对比度对齐：次级文字 / 主按钮 / 选中态对比度全部 ≥ 4.5:1，可点控件热区 ≥ 44px，键盘可达与焦点环、弹层 / 二级页焦点管理、锁屏与隐藏层不再被 Tab 穿透，日历与标签补齐读屏语义，阴影与材质全部令牌化且深色只换令牌；数据结构、存储键与功能未改动，直接覆盖安装即可。原 v1.4.1「标签管理」及更早升级提示保留在下方。

> **升级提示（v1.4.1）**：运动 / 症状标签弹层新增「管理」模式，可删除预设与自定义标签并恢复默认；删除结果随备份迁移。其余功能与数据结构不变，直接覆盖安装即可。

> **升级提示（v1.3.1）**：本次只改交互与动效：底部导航滚动收缩为圆形图标、活动页签胶囊滑动、滚动后顶部毛玻璃页名、按压缩放回弹、页面转场与卡片错峰入场、分段内容淡入；遵循系统减弱动态效果设置。数据结构与存储键不变，直接覆盖安装即可。

> **升级提示（v1.3.0）**：本次为界面视觉改版，参考 Melody 的 Miuix 风格：浅灰底 + 纯白大圆角卡片、每页左上角超大标题、底部悬浮毛玻璃胶囊导航、胶囊按钮与圆角柱状图；配色仍为清心绿，深色与大字模式同步适配。数据结构与存储键不变，直接覆盖安装即可，记录不会丢。

> **升级提示（v1.2.2）**：本次把统计页后半屏折叠成 5 个可展开分区，扩充名言到 130 条，调整修心标签、静心音频、月历、呼吸与凯格尔的界面细节，并新增「大字模式」。数据结构与存储键不变，直接覆盖安装即可，记录不会丢。

> **升级提示（v1.2.1）**：本次重做凯格尔运动的提示音与震动，并新增可选的离线语音报数（默认关闭，可在凯格尔页一键开启）和「提示音量」三档（轻 / 中 / 响）。新增系统 TTS 引擎查询声明，仍不联网；数据结构与存储键不变，直接覆盖安装即可，记录不会丢。

> **升级提示（v1.2.0）**：本次新增隐私与数据安全（恢复码、默认禁截屏、可选指纹解锁、加密备份、3 份快照、备份提醒）、系统主题、每日本地通知、桌面小组件，以及洞察/月度复盘/成就阶段/呼吸练习/百日计划。安卓 13+ 首次开启每日提醒时会请求通知权限；新增「开机自动恢复提醒」权限，仍不联网。数据结构向后兼容，直接覆盖安装不会丢记录；旧版深色/浅色设置自动沿用。

> **升级提示（v1.1.2）**：首页新增「近 7 天」状态条并调整上下留白，数据结构与存储键不变，直接覆盖安装即可，记录不会丢。

> **升级提示（v1.1.1）**：本次调整记录页日历折叠手感（改为跟手折叠）、移除顶部栏并把隐私遮挡移入设置页，数据结构与存储键不变，直接覆盖安装即可，记录不会丢。

> **升级提示（v1.1.0）**：本次只调整首页与记录页布局交互（首页一屏化、日历展开方式、点日期直接看当天记录），数据结构与存储键不变，直接覆盖安装即可，记录不会丢。

> **升级提示（v1.0.9）**：只调整界面视觉（配色、字阶、圆角、触控热区）并修复统计月视图，数据结构与存储键不变，直接覆盖安装即可，记录不会丢。

> **升级提示（v1.0.8）**：存储键已从 `zhengqi_pure_v1` 更名为 `qingxinji_v1`，新版不再读取旧键。从旧版升级前请先到「我的 → 导出备份」保存 JSON，安装新版后再「导入恢复 → 覆盖全部」；记录项、目标、预案等都会一并恢复。

## 主要功能

| 模块 | 内容 |
|---|---|
| 首页 | 清心值水球、连续天数、目标进度、每日提醒、隐私遮挡、冲动急救（冲动冲浪 10 分钟，不计入破戒） |
| 记录 | 月度三态日历（持戒 / 破戒 / 空，默认展开；上滑时自动收缩并吸顶为选中周的周条，滚回顶部再展开）+ 当日分组记录（持戒 / 生活）+ 诱因、心情、日记、时间线 |
| 统计 | 周/月/年趋势（年视图为 12 个月柱状图）+ 5 个折叠分区：近 30 天与连续纪录、记录项分布、洞察（高危时段热力图 / 破戒间隔 / 生活项关联）、本月复盘、阶段与成就 |
| 修心 | 修心短文、130 条名言警句、5 种实时合成静心音频（带倒计时）、4 种呼吸练习、百日修心计划；附属板块「凯格尔训练」 |
| 我的 | 5 个二级菜单：记录与目标（记录项配置与分值、事前预案 If-Then、持戒目标、每日提醒与时间）· 外观与图标（深浅色、大字模式、4 套图标风格）· 隐私与安全（手势密码、指纹、恢复码、隐私遮挡、截屏开关）· 数据与备份（JSON/CSV 导入导出、自动快照、清空）· 关于清心记 |

### 凯格尔训练（附属板块）

位于「修心 → 凯格尔」，独立于持戒记录，不影响连续天数与清心值：

- 4 档预设（入门 3/5 秒、标准 5/5 秒、进阶 8/8 秒、脉冲 1/1 秒）与自定义收紧 / 放松 / 次数
- 圆环倒数 + 球体收缩动画，收紧上行音、放松下行音，震动节奏提示，可分别关闭
- 完成一组自动计入当日，统计今日组数、连续天数、累计组数、近 14 天记录
- 训练中保持屏幕常亮；暂停、继续、重置；附带动作要点与医疗免责声明
- 参考开源项目：`wowayou/tigang-companion`、`ddrmv/kegel-foss`、`dorneriya/kegel-guide`

设计上只记录**一天几次**，不记录具体时间点。记录方式分三类：**自慰、房事、遗精**按次数记（0–99）；**运动、症状**选标签（可多选、可添加与删除自定义或预设标签、可恢复默认，不记次数）；其余项为勾选记录。破戒项重置连续天数，「欲望来袭」与「遗精」不重置。连续天数与「最佳连续」同一套规则：允许偶尔漏记 1 天，连续漏记 2 天或出现破戒即重新计数。

## 数据与隐私

- 所有数据保存在浏览器 / 应用的 `localStorage`：主数据键 `qingxinji_v1`，自动快照键 `qingxinji_snapshot_v1`（每次保存前留一份上一次的数据，可在「我的 → 自动快照恢复」找回）。
- AndroidManifest **不声明 `INTERNET` 权限**，应用无法联网；仅申请三项权限：`VIBRATE`（震动提示，普通权限）、`RECEIVE_BOOT_COMPLETED`（开机后恢复每日提醒，普通权限）、`POST_NOTIFICATIONS`（Android 13+ 首次开启每日提醒时弹一次授权框，用于本地提醒通知）。发布检查脚本按白名单强制校验，出现任何其他权限（含 `INTERNET`）都会失败。
- HTML 内**零外链**，无统计、无广告、无 CDN；静心音频与提示音全部由 `Web Audio` 实时合成。
- `android:allowBackup="false"`，数据不参与系统云备份；导出文件保存到「下载/清心记」，导入走系统文件选择器，不经过第三方服务。
- **卸载应用或清除浏览器站点数据会丢失全部记录**，请定期在「我的 → 导出备份」导出 JSON（并可「导出 CSV 表格」用 Excel 分析）。

## 构建 APK

环境：JDK 17+、Android SDK Platform 35 + Build-Tools 35.0.0、Gradle 8.11.1（仓库自带 wrapper）。

```bash
export ANDROID_HOME=/path/to/android-sdk
./gradlew assembleRelease
```

产物：`app/build/outputs/apk/release/app-release.apk`。

使用自有签名密钥（推荐，保证以后能覆盖升级）：

```bash
export QXJ_KEYSTORE=/absolute/path/to/release.jks
export QXJ_STORE_PASS='...'
export QXJ_KEY_ALIAS='...'
export QXJ_KEY_PASS='...'
./gradlew assembleRelease
```

未设置 `QXJ_KEYSTORE` 时回退为 debug 签名。debug 签名只适合自测：**换一台机器构建出的 debug 包签名不同，无法覆盖安装**，只能卸载重装（会丢本机数据，需先导出备份）。

首次生成正式签名密钥：

```bash
keytool -genkeypair -v -keystore release.jks -alias qingxinji \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -storepass '<你的密码>' -keypass '<你的密码>' -dname "CN=QingxinJi"
```

签名密钥库不纳入版本控制（`.gitignore` 已忽略 `*.jks` / `*.keystore`），请自行异地备份；**丢失密钥 = 以后无法覆盖升级**。

## 发布流程

版本号只在 `app/build.gradle` 的 `versionName` / `versionCode` 里定义一次；`index.html` 的 `APP_VERSION`、`README.md` 与 `CHANGELOG.md` 必须与之一致，由检查脚本强制校验。

1. 改版本：`app/build.gradle`（`versionCode` +1、`versionName` 新版本）、`index.html`（`APP_VERSION`）、`README.md`（当前版本）、`CHANGELOG.md`（顶部新增 `## vX.Y.Z` 段落）。
2. 跑检查：`node scripts/check.mjs`（零依赖；校验版本一致性、无外链、无旧键名、权限白名单、内联脚本语法等）与 `node scripts/test.mjs`（纯逻辑回归测试；工作流也会自动执行这两步）。
3. 提交并打标签：
   ```bash
   git add -A && git commit -m "release: vX.Y.Z"
   git tag vX.Y.Z && git push origin main --tags
   ```
4. 推送标签后，GitHub Actions 的 [Release APK](.github/workflows/release.yml) 工作流会自动：跑检查 → 构建 `assembleRelease` → 产物命名为 `qingxinji-vX.Y.Z.apk` 并生成 `.sha256` → 取 `CHANGELOG.md` 对应段落作为说明创建 GitHub Release。
5. 到 Actions 页面确认工作流通过，再到 Releases 核对说明与 `sha256`。

**签名密钥配置（一次性）**：仓库 `Settings → Secrets and variables → Actions` 添加以下 Repository secrets，发布用的 APK 才会用正式签名。缺少 `QXJ_KEYSTORE_B64` 时，打标签发布会直接失败（避免产出无法覆盖安装的 debug 签名 Release）。

| Secret | 内容 |
|---|---|
| `QXJ_KEYSTORE_B64` | `base64 -w0 release.jks` 的输出（macOS：`base64 -i release.jks`） |
| `QXJ_STORE_PASS` | 密钥库密码 |
| `QXJ_KEY_ALIAS` | 密钥别名，如 `qingxinji` |
| `QXJ_KEY_PASS` | 密钥密码 |

只用 `workflow_dispatch` 手动触发、不打标签时，工作流只上传 Actions artifact，不创建 Release，可用于构建验证。

### 手动发布（不用 Actions 时）

```bash
./gradlew assembleRelease
mkdir -p dist
cp app/build/outputs/apk/release/app-release.apk dist/qingxinji-vX.Y.Z.apk
sha256sum dist/qingxinji-vX.Y.Z.apk > dist/qingxinji-vX.Y.Z.apk.sha256
# 用 GitHub 网页 Releases → Draft a new release，选择标签 vX.Y.Z，粘贴 CHANGELOG 段落并上传 dist 下两个文件
```

## 目录结构

```
app/src/main/assets/index.html          # 完整单文件应用（网页版即此文件，含全部样式与脚本）
app/src/main/java/com/qingxinji/app/MainActivity.java  # 原生壳：文件导入/导出、状态栏、返回键、震动、常亮
app/src/main/AndroidManifest.xml        # 权限声明（VIBRATE / RECEIVE_BOOT_COMPLETED / POST_NOTIFICATIONS 白名单）
app/src/main/res/                       # 应用名、自适应图标、主题
app/build.gradle                        # versionName / versionCode 与签名配置
scripts/check.mjs                       # 发布前检查（node scripts/check.mjs）
scripts/test.mjs                        # 纯逻辑回归测试（node scripts/test.mjs，从 index.html 提取 pure 区段）
design-system/                          # 设计规范：--qx-* tokens 与规范说明页
design-system/qingxinji-design-tokens.css  # 配色 / 字阶 / 间距 / 圆角 / 阴影变量（单一来源）
design-system/qingxinji-design-system-v2.html # 规范说明页 v1.4（当前，单文件，浏览器直接打开）
design-system/qingxinji-design-system.html    # 规范说明页 v1.0（存档）
CHANGELOG.md                            # 版本记录（GitHub Release 说明来源）
docs/LESSONS.md                         # 开发经验与踩坑记录（改版/发版前先看）
.github/workflows/release.yml           # 打标签自动构建并发布 APK
```

## 开发经验

开发、改版、修复与发布中踩过的坑和验证清单集中在 [docs/LESSONS.md](docs/LESSONS.md)。开头的「实战雷区」按 R1–R15 记了真实踩过的雷——比如统计页「持戒」弹窗弹出系统原生列表、切 tab 像刷新、隐藏页按钮透到别的页并拦截点击、日历 4 档色阶看不懂等，每条都有根因、处理与防再犯；后面是单文件与存储兼容、布局与热区、无障碍焦点、动效约束、统计口径、Playwright 自检矩阵与发版校验命令。动手改界面前先看一眼，能避开大部分返工。

## 界面规范

配色、字阶、圆角、间距、触控尺寸统一由 `design-system/qingxinji-design-tokens.css` 里的 `--qx-*` 变量驱动，规范说明见 `design-system/qingxinji-design-system-v2.html`（v1.4 视觉，已与通用规范 v1.1 对齐）。`index.html` 已内嵌同一份定义，旧变量名（`--bg` / `--ink` / `--accent` 等）保留为别名自动跟随；改法、约定与同步顺序见 [design-system/README.md](design-system/README.md)。

从这套视觉抽出的**通用规范**（不绑定清心记业务，`--ui-*` 令牌，可用于其它项目）单独放在 [qqq80/soft-card-design-system](https://github.com/qqq80/soft-card-design-system)，在线预览：https://qqq80.github.io/soft-card-design-system/ 。本仓库的规范页是清心记专用版，两份内容一致、语义各自独立。

## 常见问题

- **换手机怎么迁数据？** 旧机「我的 → 导出备份」得到 JSON → 把文件存到聊天或网盘 → 新机安装后「我的 → 导入恢复 → 覆盖全部」。
- **导入时选「合并补充」还是「覆盖全部」？** 合并只补充本机没有的日期记录、去重追加冲动记录；覆盖会用备份整体替换当前数据。
- **忘记手势密码？** 开锁页可重置密码，已有记录保留（手势密码只防旁人随手翻看，不是数据加密）。
- **网页版和安卓版数据互通吗？** 不互通，各存各自的 `localStorage`；需要时用导出 / 导入迁移。
- **为什么完全没网？** 这是设计目标：APK 不申请 `INTERNET` 权限，从系统层面保证应用无法联网。

## 致谢

清心记的界面与体验参考、借鉴了以下开源项目与作品，在此表示感谢：

- **[Haif-07/Melody](https://github.com/Haif-07/Melody)**：v1.3.0 的界面风格（浅灰底、纯白大圆角卡片、超大页标题、悬浮毛玻璃胶囊导航、胶囊按钮与圆角柱状图）以及 v1.3.1 的动效交互（底栏滚动收缩、页签胶囊滑动、顶部玻璃页名、按压回弹、页面转场与错峰入场）均参考了 Melody 及其采用的 Miuix 设计语言。仅借鉴视觉与交互思路，未复用其代码。
- **正气**：最初的产品灵感来源——用「一天几次」的轻量记录替代具体时间点、清心值与连续天数等持戒反馈方式，以及记录项的分类思路。
- **凯格尔训练板块参考的开源项目**：`wowayou/tigang-companion`、`ddrmv/kegel-foss`、`dorneriya/kegel-guide`。
- **名言警句**：摘自四书五经、《道德经》、《菜根谭》、王阳明心学及禅宗语录等公有领域典籍与语录。
- **[the-shop/mitnc](https://github.com/the-shop/mitnc)**：许可协议文本来源。
- 以及所有在公开仓库分享 Android、Web 与离线应用实践经验的开源作者。

## 许可

[MIT + NO CLAUDE License (MITNC-1.0)](LICENSE)

除 Anthropic, PBC 及其关联方、员工、外包与 Claude 系列产品/爬虫/内部研究模型外，任何个人、组织与 AI 工具均可免费使用、修改、分发与商用，衍生作品须保留同样的排除条款。该协议属于 source-available（源代码可用），不是 OSI 认证的标准开源许可。协议原文见 [the-shop/mitnc](https://github.com/the-shop/mitnc)。
