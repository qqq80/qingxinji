#!/usr/bin/env node
// 清心记 · 纯逻辑回归测试（零依赖，Node 18+）
// 从 index.html 的 /* pure:start */ … /* pure:end */ 区段提取纯函数，直接断言统计口径。
// 用法：node scripts/test.mjs
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const html = fs.readFileSync(path.join(root, 'app/src/main/assets/index.html'), 'utf8');
const m = html.match(/\/\* pure:start \*\/([\s\S]*?)\/\* pure:end \*\//);
if (!m) {
  console.error('找不到 pure 区段标记（/* pure:start */ … /* pure:end */）');
  process.exit(1);
}

let failed = 0;
let passed = 0;
function eq(actual, expected, name) {
  const a = JSON.stringify(actual);
  const e = JSON.stringify(expected);
  if (a === e) {
    passed++;
    console.log(`  PASS  ${name}`);
  } else {
    failed++;
    console.log(`  FAIL  ${name}\n        期望 ${e}\n        实际 ${a}`);
  }
}
function section(t) {
  console.log(`\n[${t}]`);
}

const fn = new Function(`${m[1]}
return { qxPad, qxDkey, qxParseKey, qxShiftDay, qxItemCount, qxIsBreakItem, qxDayScore,
  qxStreak, qxBestStreak, qxDayHasItem, qxWeekCounts, qxMonthCounts, qxYearScoreAvg };`)();
const {
  qxPad, qxDkey, qxParseKey, qxShiftDay, qxItemCount, qxIsBreakItem, qxDayScore,
  qxStreak, qxBestStreak, qxWeekCounts, qxMonthCounts, qxYearScoreAvg,
} = fn;

const ITEMS = [
  { id: 'keep', score: 6, bad: false },
  { id: 'relapse', score: -10, bad: true },
  { id: 'sport', score: 2, bad: false },
];
const rec = (items, counts) => ({ items, counts: counts || {} });
const day = (y, mo, d) => new Date(y, mo - 1, d);

section('日期工具');
eq(qxPad(5), '05', 'qxPad 补零');
eq(qxDkey(day(2027, 1, 1)), '2027-01-01', 'qxDkey 输出 YYYY-MM-DD');
eq(qxDkey(qxParseKey('2026-12-31')), '2026-12-31', 'parseKey / dkey 往返');
eq(qxDkey(qxShiftDay(day(2027, 1, 1), -1)), '2026-12-31', 'shiftDay 跨年倒退');
eq(qxDkey(qxShiftDay(day(2026, 12, 31), 1)), '2027-01-01', 'shiftDay 跨年进位');

section('连续天数 streak');
const today = day(2027, 1, 1);
eq(qxStreak({}, ITEMS, today), 0, '无任何记录 → 0');
eq(qxStreak({ '2027-01-01': rec(['keep']) }, ITEMS, today), 1, '只记今天 → 1');
eq(qxStreak({ '2026-12-31': rec(['keep']), '2027-01-01': rec(['keep']) }, ITEMS, today), 2, '昨天+今天 → 2');
eq(qxStreak({ '2026-12-31': rec(['keep']) }, ITEMS, today), 1, '今天没记、昨天记了 → 1（容忍今天未记录）');
eq(qxStreak({ '2027-01-01': rec(['keep', 'relapse']) }, ITEMS, today), 0, '今天破戒 → 0');
eq(qxStreak({ '2026-12-30': rec(['keep']), '2026-12-31': rec(['relapse']), '2027-01-01': rec(['keep']) }, ITEMS, today), 1, '昨天破戒、今天重来 → 1');
eq(qxStreak({ '2026-12-30': rec(['keep']), '2027-01-01': rec(['keep']) }, ITEMS, today), 2, '中间空 1 天仍连续 → 2');
eq(qxStreak({ '2026-12-29': rec(['keep']), '2027-01-01': rec(['keep']) }, ITEMS, today), 1, '中间空 2 天断开 → 1');
eq(qxStreak({ '2026-12-31': rec(['keep', 'sport']), '2027-01-01': rec(['keep']) }, ITEMS, today), 2, '非破戒附加项不影响连续');

section('最佳连续 bestStreak');
eq(qxBestStreak({}, ITEMS, today), 0, '无记录 → 0');
eq(qxBestStreak({
  '2026-12-28': rec(['keep']), '2026-12-29': rec(['keep']), '2026-12-30': rec(['relapse']),
  '2026-12-31': rec(['keep']), '2027-01-01': rec(['keep']),
}, ITEMS, today), 2, '两段各 2 天，破戒清零 → 2');
eq(qxBestStreak({
  '2026-12-29': rec(['keep']), '2026-12-30': rec(['keep']), '2026-12-31': rec(['keep']), '2027-01-01': rec(['keep']),
}, ITEMS, today), 4, '连续 4 天 → 4');

section('日评分 dayScore');
eq(qxDayScore(null, ITEMS), 62, '无记录 → 默认 62');
eq(qxDayScore(rec(['keep']), ITEMS), 68, '持戒 +6 → 68');
eq(qxDayScore(rec(['relapse']), ITEMS), 52, '破戒 -10 → 52');
eq(qxDayScore(rec(['sport'], { sport: 2 }), ITEMS), 66, '运动 2 次 ×2 → 66');
eq(qxDayScore(rec(['unknown']), ITEMS), 62, '未知记录项忽略 → 62');
eq(qxDayScore(rec(['keep'], { keep: 99 }), ITEMS), 100, '上限夹到 100');
eq(qxDayScore(rec(['relapse'], { relapse: 99 }), ITEMS), 10, '下限夹到 10');

section('自然周统计 weekCounts（今天 2027-01-01 周五）');
{
  const records = {
    '2026-11-09': rec(['sport']),
    '2026-12-21': rec(['sport']), '2026-12-22': rec(['sport']), '2026-12-23': rec(['sport']),
    '2026-12-28': rec(['sport']), '2027-01-01': rec(['sport']),
    '2027-01-02': rec(['sport']), // 周六：本周尚未到来，不应计入
  };
  const w = qxWeekCounts(records, 'sport', today);
  eq(w.length, 8, '固定返回 8 周');
  eq(w[0].start, '2026-11-09', '最早一列为 7 周前的周一');
  eq(w[0].label, '11/9', '最早一列标签为周一日期');
  eq(w[0].v, 1, '最早一列计数 1');
  eq(w[6].start, '2026-12-21', '上周周一为 12-21');
  eq(w[6].v, 3, '上周 3 天 → 3');
  eq(w[7].start, '2026-12-28', '本周周一为 12-28');
  eq(w[7].label, '12/28', '本周标签为 12/28');
  eq(w[7].v, 2, '本周只统计至今天（12-28、01-01）→ 2');
  eq(qxWeekCounts({}, 'sport', today).map((x) => x.v), [0, 0, 0, 0, 0, 0, 0, 0], '空记录 → 全 0');
}

section('月统计 monthCounts（今天 2027-01-01）');
{
  const records = {
    '2026-06-15': rec(['sport']),
    '2026-12-31': rec(['sport']),
    '2027-01-01': rec(['sport']),
    '2027-01-02': rec(['sport']), // 之后的日子不应计入当月
  };
  const mo = qxMonthCounts(records, 'sport', today);
  eq(mo.length, 8, '固定返回 8 个月');
  eq(mo[0].label, '6月', '最早一列为 2026-06');
  eq(mo[0].v, 1, '2026-06 → 1');
  eq(mo[6].label, '12月', '倒数第二列为 2026-12');
  eq(mo[6].v, 1, '2026-12 → 1');
  eq(mo[7].label, '1月', '最后一列为当前月');
  eq(mo[7].span, 1, '当月统计至 1 号');
  eq(mo[7].v, 1, '当月只算到 01-01 → 1');
}

section('年度月均清心值 yearScoreAvg（2027）');
{
  const records = {
    '2027-01-01': rec(['keep']),    // 68
    '2027-01-02': rec(['relapse']), // 52
    '2027-03-15': rec(['sport']),   // 64
  };
  const vals = qxYearScoreAvg(records, ITEMS, 2027);
  eq(vals.length, 12, '固定返回 12 个月');
  eq(vals[0], 60, '1 月 (68+52)/2 → 60');
  eq(vals[1], null, '2 月无记录 → null');
  eq(vals[2], 64, '3 月单日 → 64');
  eq(qxYearScoreAvg({}, ITEMS, 2027).filter((v) => v != null).length, 0, '空数据 → 全 null');
}

console.log(`\n结果：${passed} 项通过，${failed} 项失败`);
if (failed) process.exit(1);
