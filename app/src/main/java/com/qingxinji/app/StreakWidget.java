package com.qingxinji.app;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.widget.RemoteViews;

/** 桌面小组件（小卡 2×2）：连续天数、清心值、今日记录状态，一键打开或直接进入冲动急救。 */
public class StreakWidget extends AppWidgetProvider {

    /** 按已保存偏好刷新全部两种尺寸的小组件（固定到桌面后调用）。 */
    static void refreshAll(Context c) {
        refresh(c);
        StreakWidgetLarge.refresh(c);
    }

    /** 更新偏好并刷新全部两种尺寸的小组件。 */
    static void updateAll(Context c, int days, int score, boolean recorded, String items, int goal) {
        ReminderScheduler.prefs(c).edit()
                .putInt("widget_days", Math.max(0, days))
                .putInt("widget_score", Math.max(0, score))
                .putBoolean("widget_recorded", recorded)
                .putString("widget_items", items == null ? "" : items)
                .putInt("widget_goal", Math.max(1, goal))
                .apply();
        refresh(c);
        StreakWidgetLarge.refresh(c);
    }

    static void bindOpen(Context c, RemoteViews rv, int rootId, int req) {
        int f = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        Intent open = new Intent(c, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        rv.setOnClickPendingIntent(rootId, PendingIntent.getActivity(c, req, open, f));
    }

    static void bindSos(Context c, RemoteViews rv, int sosId, int req) {
        int f = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        Intent sos = new Intent(c, MainActivity.class);
        sos.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        sos.putExtra("qx_action", "sos");
        rv.setOnClickPendingIntent(sosId, PendingIntent.getActivity(c, req, sos, f));
    }

    static void refresh(Context c) {
        AppWidgetManager mgr = AppWidgetManager.getInstance(c);
        if (mgr == null) return;
        int[] ids = mgr.getAppWidgetIds(new ComponentName(c, StreakWidget.class));
        if (ids == null || ids.length == 0) return;
        SharedPreferences sp = ReminderScheduler.prefs(c);
        RemoteViews rv = build(c, sp.getInt("widget_days", 0), sp.getInt("widget_score", 0),
                sp.getBoolean("widget_recorded", false));
        for (int id : ids) mgr.updateAppWidget(id, rv);
    }

    static void update(Context c, int days, int score, int recorded) {
        updateAll(c, days, score, recorded == 1, "", 30);
    }

    private static RemoteViews build(Context c, int days, int score, boolean recorded) {
        RemoteViews rv = new RemoteViews(c.getPackageName(), R.layout.widget_streak);
        rv.setTextViewText(R.id.w_days, String.valueOf(days));
        rv.setTextViewText(R.id.w_sub, "清心值 " + score + " · " + (recorded ? "今日已记录" : "今日未记录"));
        bindOpen(c, rv, R.id.w_root, 2001);
        bindSos(c, rv, R.id.w_sos, 2002);
        return rv;
    }

    @Override
    public void onUpdate(Context c, AppWidgetManager mgr, int[] ids) {
        SharedPreferences sp = ReminderScheduler.prefs(c);
        RemoteViews rv = build(c, sp.getInt("widget_days", 0), sp.getInt("widget_score", 0),
                sp.getBoolean("widget_recorded", false));
        for (int id : ids) mgr.updateAppWidget(id, rv);
    }
}
