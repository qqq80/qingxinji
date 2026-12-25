# 清心记

无广告、完全离线、数据只留在本机的自我记录与修心工具。

- **网页版**：直接用浏览器打开 `app/src/main/assets/index.html`，零外链、零依赖，也可「添加到主屏幕」当 App 用。
- **安卓版**：原生 WebView 壳打包，不申请网络权限，安装即用。

## 主要功能

| 模块 | 内容 |
|---|---|
| 首页 | 清心值水球、连续天数、目标进度、每日提醒、隐私遮挡、冲动急救 |
| 记录 | 月度热力日历（默认展开；上滑时自动收缩并吸顶为选中周的周条，滚回顶部再展开）+ 当日分组记录（持戒 / 生活）+ 诱因、心情、日记、时间线 |
| 统计 | 周/月/年趋势、连续纪录演变曲线、项目分布、高危时段热力图、Top 诱因 |
| 修心 | 修心短文、名言、实时合成白噪音与定时停止；附属板块「凯格尔训练」 |
| 我的 | 目标、提醒、自定义记录项与分值、事前预案 If-Then、4 套图标风格、深浅色、手势密码、JSON/CSV 导入导出、自动快照 |

### 凯格尔训练（附属板块）

位于「修心 → 凯格尔」，独立于持戒记录，不影响连续天数与清心值：

- 4 档预设（入门 3/5 秒、标准 5/5 秒、进阶 8/8 秒、脉冲 1/1 秒）与自定义收紧 / 放松 / 次数
- 圆环倒数 + 球体收缩动画，收紧上行音、放松下行音，震动节奏提示，可分别关闭
- 完成一组自动计入当日，统计今日组数、连续天数、累计组数、近 14 天记录
- 训练中保持屏幕常亮；暂停、继续、重置；附带动作要点与医疗免责声明
- 参考开源项目：`wowayou/tigang-companion`、`ddrmv/kegel-foss`、`dorneriya/kegel-guide`

设计上只记录**一天几次**，不记录具体时间点。记录方式分三类：**自慰、房事、遗精**按次数记（0–99）；**运动、症状**选标签（可多选、可添加自定义标签，不记次数）；其余项为勾选记录。破戒项重置连续天数，「欲望来袭」与「遗精」不重置。所有数据保存在浏览器/应用的 `localStorage`（键名 `zhengqi_pure_v1`，兼容旧版备份导入）。

## 隐私

- AndroidManifest **不声明 `INTERNET` 权限**，应用无法联网；仅申请 `VIBRATE` 普通权限用于凯格尔训练的震动提示（不弹授权框）。
- HTML 内**零外链**，无统计、无广告、无 CDN。
- `android:allowBackup="false"`，数据不参与系统云备份。
- 导出文件默认保存到「下载/清心记」，导入通过系统文件选择器，不经过第三方服务。

## 编译 APK

环境：JDK 17+、Android SDK Platform 35 + Build-Tools 35.0.0、Gradle 8.11.1。

```bash
export ANDROID_HOME=/path/to/android-sdk
./gradlew assembleRelease
```

产物：`app/build/outputs/apk/release/app-release.apk`（配置签名密钥时为正式签名包，否则为 debug 签名包）。

使用自有签名密钥：

```bash
export QXJ_KEYSTORE=/absolute/path/to/release.jks
export QXJ_STORE_PASS='...'
export QXJ_KEY_ALIAS='...'
export QXJ_KEY_PASS='...'
./gradlew assembleRelease
```

签名密钥库不纳入版本控制，请自行保管；更换签名密钥会导致无法覆盖安装旧版本。

## 目录结构

```
app/src/main/assets/index.html       # 完整单文件应用（网页版即此文件）
app/src/main/java/.../MainActivity.java  # 原生壳：文件导入、导出、状态栏、返回键
app/src/main/AndroidManifest.xml
app/src/main/res/                    # 应用名、自适应图标、主题
```

## 许可

[MIT + NO CLAUDE License (MITNC-1.0)](LICENSE)

除 Anthropic, PBC 及其关联方、员工、外包与 Claude 系列产品/爬虫/内部研究模型外，任何个人、组织与 AI 工具均可免费使用、修改、分发与商用，衍生作品须保留同样的排除条款。该协议属于 source-available（源代码可用），不是 OSI 认证的标准开源许可。协议原文见 [the-shop/mitnc](https://github.com/the-shop/mitnc)。
