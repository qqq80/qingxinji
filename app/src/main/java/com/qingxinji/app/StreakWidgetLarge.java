package com.qingxinji.app;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.RemoteViews;

/** 桌面小组件（大卡 4×2）：左侧连续天数与清心值，右侧今日完成项目与目标进度条。 */
public class StreakWidgetLarge extends AppWidgetProvider {

    static void refresh(Context c) {
        AppWidgetManager mgr = AppWidgetManager.getInstance(c);
        if (mgr == null) return;
        int[] ids = mgr.getAppWidgetIds(new ComponentName(c, StreakWidgetLarge.class));
        if (ids == null || ids.length == 0) return;
        SharedPreferences sp = ReminderScheduler.prefs(c);
        RemoteViews rv = build(c, sp.getInt("widget_days", 0), sp.getInt("widget_score", 0),
                sp.getBoolean("widget_recorded", false), sp.getString("widget_items", ""),
                sp.getInt("widget_goal", 30));
        for (int id : ids) mgr.updateAppWidget(id, rv);
    }

    private static RemoteViews build(Context c, int days, int score, boolean recorded,
                                     String items, int goal) {
        RemoteViews rv = new RemoteViews(c.getPackageName(), R.layout.widget_large);
        rv.setTextViewText(R.id.w2_days, String.valueOf(days));
        rv.setTextViewText(R.id.w2_sub, "清心值 " + score + " · " + (recorded ? "今日已记录" : "今日未记录"));

        String list = (items == null) ? "" : items.trim();
        rv.setTextViewText(R.id.w2_items, recorded && !list.isEmpty() ? list : "今日未记录");

        int g = Math.max(1, goal);
        int pct = Math.min(100, Math.round(days * 100f / g));
        rv.setProgressBar(R.id.w2_bar, g, Math.min(days, g), false);
        rv.setTextViewText(R.id.w2_goal, "目标 " + g + " 天 · " + pct + "%");

        StreakWidget.bindOpen(c, rv, R.id.w2_root, 2011);
        StreakWidget.bindSos(c, rv, R.id.w2_sos, 2012);
        return rv;
    }

    @Override
    public void onUpdate(Context c, AppWidgetManager mgr, int[] ids) {
        SharedPreferences sp = ReminderScheduler.prefs(c);
        RemoteViews rv = build(c, sp.getInt("widget_days", 0), sp.getInt("widget_score", 0),
                sp.getBoolean("widget_recorded", false), sp.getString("widget_items", ""),
                sp.getInt("widget_goal", 30));
        for (int id : ids) mgr.updateAppWidget(id, rv);
    }
}
