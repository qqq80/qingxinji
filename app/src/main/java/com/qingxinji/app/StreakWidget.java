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

/** 桌面小组件：连续天数、清心值、今日记录状态，一键打开或直接进入冲动急救。 */
public class StreakWidget extends AppWidgetProvider {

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
        ReminderScheduler.prefs(c).edit()
                .putInt("widget_days", days)
                .putInt("widget_score", score)
                .putBoolean("widget_recorded", recorded == 1)
                .apply();
        refresh(c);
    }

    private static RemoteViews build(Context c, int days, int score, boolean recorded) {
        RemoteViews rv = new RemoteViews(c.getPackageName(), R.layout.widget_streak);
        rv.setTextViewText(R.id.w_days, String.valueOf(days));
        rv.setTextViewText(R.id.w_sub, "清心值 " + score + " · " + (recorded ? "今日已记录" : "今日未记录"));

        int pf = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) pf |= PendingIntent.FLAG_IMMUTABLE;

        Intent open = new Intent(c, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        rv.setOnClickPendingIntent(R.id.w_root, PendingIntent.getActivity(c, 2001, open, pf));

        Intent sos = new Intent(c, MainActivity.class);
        sos.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        sos.putExtra("qx_action", "sos");
        rv.setOnClickPendingIntent(R.id.w_sos, PendingIntent.getActivity(c, 2002, sos, pf));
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
