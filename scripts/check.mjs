#!/usr/bin/env node
// 清心记 · 发布前检查（零依赖，Node 18+）
// 用法：node scripts/check.mjs
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const read = (rel) => fs.readFileSync(path.join(root, rel), 'utf8');
const exists = (rel) => fs.existsSync(path.join(root, rel));

let failed = 0;
let passed = 0;
function ok(cond, name, detail) {
  if (cond) {
    passed++;
    console.log(`  PASS  ${name}`);
  } else {
    failed++;
    console.log(`  FAIL  ${name}${detail ? `\n        ${detail}` : ''}`);
  }
}
function section(title) {
  console.log(`\n[${title}]`);
}

const html = read('app/src/main/assets/index.html');
const manifest = read('app/src/main/AndroidManifest.xml');
const gradle = read('app/build.gradle');
const rootGradle = read('build.gradle');
const mainJava = read('app/src/main/java/com/qingxinji/app/MainActivity.java');
const readme = read('README.md');
const changelog = read('CHANGELOG.md');
const workflow = exists('.github/workflows/release.yml') ? read('.github/workflows/release.yml') : '';

section('版本一致性');
const verName = (gradle.match(/versionName\s+'([^']+)'/) || [])[1];
const verCode = Number((gradle.match(/versionCode\s+(\d+)/) || [])[1]);
const appVer = (html.match(/var APP_VERSION='([^']+)'/) || [])[1];
ok(!!verName, 'app/build.gradle 有 versionName', `解析结果：${verName}`);
ok(Number.isInteger(verCode) && verCode > 0, 'app/build.gradle 有正整数 versionCode', `解析结果：${verCode}`);
ok(appVer === verName, 'index.html 的 APP_VERSION 与 versionName 一致', `APP_VERSION=${appVer} versionName=${verName}`);
ok(readme.includes(`v${verName}`), `README.md 提到当前版本 v${verName}`);
ok(new RegExp(`^## v${verName.replace(/\./g, '\\.')}\\s*$`, 'm').test(changelog), `CHANGELOG.md 有 ## v${verName} 段落`);
const firstChange = (changelog.match(/^## (v[0-9.]+)/m) || [])[1];
ok(firstChange === `v${verName}`, 'CHANGELOG.md 顶部版本即当前版本', `顶部为 ${firstChange}`);

section('存储键与旧兼容');
ok(html.includes("var KEY='qingxinji_v1'"), "主存储键为 'qingxinji_v1'");
ok(html.includes("SNAP_KEY='qingxinji_snapshot_v1'"), "快照键为 'qingxinji_snapshot_v1'");
ok(html.includes("localStorage.getItem('qingxinji_v1')"), '头部内联主题脚本读取新键（避免深色闪烁）');
ok(!/zhengqi_pure/.test(html), 'index.html 中无 zhengqi_pure 旧键残留');

section('离线与隐私');
// 「关于」里的项目开源地址是唯一允许的外链，其余位置不得出现 http(s)
const htmlNoProjLink = html.replace(
  /<a\b[^>]*href="https:\/\/github\.com\/qqq80\/qingxinji"[^>]*>[^<]*<\/a>/g, ''
);
ok(/\bhttps:\/\/github\.com\/qqq80\/qingxinji\b/.test(html), 'index.html「关于」包含项目开源地址');
ok(!/\bhttps?:\/\//i.test(htmlNoProjLink), 'index.html 除项目地址外无任何 http(s) 外链');
ok(!/<script[^>]+\bsrc\s*=/i.test(html), 'index.html 无外部脚本');
ok(!/<link\b/i.test(html), 'index.html 无 <link> 外链资源');
ok(!/@import/i.test(html), 'index.html 无 CSS @import');
ok(!/android\.permission\.INTERNET/.test(manifest), 'AndroidManifest 不声明 INTERNET 权限');
ok(/android\.permission\.VIBRATE/.test(manifest), 'AndroidManifest 声明 VIBRATE 权限');
const perms = [...manifest.matchAll(/uses-permission[^>]*android:name="android\.permission\.([A-Z0-9_.]+)"/g)].map((m) => m[1]);
const ALLOWED_PERMS = ['VIBRATE', 'RECEIVE_BOOT_COMPLETED', 'POST_NOTIFICATIONS'];
const permsOk = perms.length === ALLOWED_PERMS.length && ALLOWED_PERMS.every((p) => perms.includes(p));
ok(permsOk, 'AndroidManifest 权限符合白名单（仅 VIBRATE / RECEIVE_BOOT_COMPLETED / POST_NOTIFICATIONS）', `实际：${perms.join(', ') || '无'}`);
ok(/android:allowBackup="false"/.test(manifest), 'AndroidManifest 关闭 allowBackup');

section('应用与原生壳');
ok(gradle.includes("namespace 'com.qingxinji.app'"), 'namespace 为 com.qingxinji.app');
ok(gradle.includes("applicationId 'com.qingxinji.app'"), 'applicationId 为 com.qingxinji.app');
ok(mainJava.startsWith('package com.qingxinji.app;'), 'MainActivity 包名与 applicationId 一致');
ok(html.includes('window.closeSheet=closeSheet'), 'index.html 将 closeSheet 暴露给原生壳返回键');
ok(mainJava.includes("closeSheet"), 'MainActivity 返回键调用了 closeSheet');
const scripts = [...html.matchAll(/<script>([\s\S]*?)<\/script>/g)].map((m) => m[1]);
ok(scripts.length === 2, 'index.html 恰有 2 段内联脚本（头部主题 + 主逻辑）', `实际 ${scripts.length} 段`);
let syntaxError = '';
for (const code of scripts) {
  try {
    new Function(code);
  } catch (e) {
    syntaxError += `${e.message}; `;
  }
}
ok(!syntaxError, '内联脚本语法可编译', syntaxError);
ok(html.trimEnd().endsWith('</html>'), 'index.html 以 </html> 结束');

section('文档与发布');
ok(exists('CHANGELOG.md'), '存在 CHANGELOG.md');
ok(exists('scripts/check.mjs'), '存在 scripts/check.mjs');
ok(exists('scripts/test.mjs'), '存在 scripts/test.mjs');
ok(/\/\* pure:start \*\/[\s\S]*?\/\* pure:end \*\//.test(html), 'index.html 保留纯函数区段标记（pure:start / pure:end）');
ok(exists('docs/PITFALLS.md'), '存在开发经验文档 docs/PITFALLS.md');
ok(workflow.includes('assembleRelease'), '发布工作流执行 assembleRelease');
ok(workflow.includes('QXJ_KEYSTORE_B64'), '发布工作流读取签名密钥 secret QXJ_KEYSTORE_B64');
ok(workflow.includes('CHANGELOG.md'), '发布工作流从 CHANGELOG.md 取 Release 说明');
ok(workflow.includes("startsWith(github.ref, 'refs/tags/v')"), '发布工作流仅在 v* 标签时创建 Release');
ok(rootGradle.includes('com.android.application'), '根 build.gradle 声明 Android Gradle 插件');

console.log(`\n结果：${passed} 项通过，${failed} 项失败`);
if (failed) process.exit(1);
