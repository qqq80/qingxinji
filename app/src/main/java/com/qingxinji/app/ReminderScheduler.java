package com.qingxinji.app;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;

import java.util.Calendar;

/**
 * 每日本地提醒（AlarmManager + NotificationManager），不依赖网络与第三方库。
 * 支持两条：每日固定提醒 + 可选的「高危时段」第二次提醒。
 */
final class ReminderScheduler {

    static final String CHANNEL_ID = "qx_daily";
    static final String PREFS = "qx_prefs";
    private static final int REQ_DAILY = 1001;
    private static final int REQ_HOT = 1002;
    private static final String TEXT_HOT = "这个时段容易起念，先停下来做 3 次深呼吸；点开可做 10 分钟冲动冲浪";

    private ReminderScheduler() {
    }

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static void ensureChannel(Context c) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null || nm.getNotificationChannel(CHANNEL_ID) != null) return;
        NotificationChannel ch = new NotificationChannel(CHANNEL_ID, "每日提醒", NotificationManager.IMPORTANCE_DEFAULT);
        ch.setDescription("每日打卡与高危时段提醒（本地生成，不联网）");
        ch.enableVibration(true);
        ch.setShowBadge(true);
        nm.createNotificationChannel(ch);
    }

    static boolean canNotify(Context c) {
        if (Build.VERSION.SDK_INT >= 33) {
            return c.checkSelfPermission("android.permission.POST_NOTIFICATIONS") == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }

    private static PendingIntent alarmIntent(Context c, int flags, int reqCode, boolean hot) {
        Intent i = new Intent(c, ReminderReceiver.class);
        if (hot) i.putExtra("qx_hot", true);
        int f = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) f |= PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(c, reqCode, i, f | flags);
    }

    private static void setDailyAlarm(Context c, int hour, int minute, int reqCode, boolean hot) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        if (cal.getTimeInMillis() <= System.currentTimeMillis()) {
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }
        try {
            am.setInexactRepeating(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), AlarmManager.INTERVAL_DAY
                    , alarmIntent(c, 0, reqCode, hot));
        } catch (Exception ignored) {
        }
    }

    static void schedule(Context c, int hour, int minute, String text) {
        prefs(c).edit()
                .putBoolean("reminder_enabled", true)
                .putInt("reminder_hour", hour)
                .putInt("reminder_minute", minute)
                .putString("reminder_text", text == null ? "" : text)
                .apply();
        setDailyAlarm(c, hour, minute, REQ_DAILY, false);
    }

    /** 高危时段的第二次提醒（可选） */
    static void scheduleHot(Context c, int hour, int minute) {
        prefs(c).edit()
                .putBoolean("hot_enabled", true)
                .putInt("hot_hour", hour)
                .putInt("hot_minute", minute)
                .apply();
        setDailyAlarm(c, hour, minute, REQ_HOT, true);
    }

    static void cancelHot(Context c) {
        prefs(c).edit().putBoolean("hot_enabled", false).apply();
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        try {
            am.cancel(alarmIntent(c, 0, REQ_HOT, true));
        } catch (Exception ignored) {
        }
    }

    static void cancel(Context c) {
        prefs(c).edit().putBoolean("reminder_enabled", false).putBoolean("hot_enabled", false).apply();
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        try {
            am.cancel(alarmIntent(c, 0, REQ_DAILY, false));
            am.cancel(alarmIntent(c, 0, REQ_HOT, true));
        } catch (Exception ignored) {
        }
    }

    static void rescheduleFromPrefs(Context c) {
        SharedPreferences sp = prefs(c);
        if (sp.getBoolean("reminder_enabled", false)) {
            schedule(c, sp.getInt("reminder_hour", 20), sp.getInt("reminder_minute", 0),
                    sp.getString("reminder_text", ""));
        }
        if (sp.getBoolean("hot_enabled", false)) {
            scheduleHot(c, sp.getInt("hot_hour", 21), sp.getInt("hot_minute", 0));
        }
    }

    static void showNotification(Context c, boolean hot) {
        if (hot) {
            if (!prefs(c).getBoolean("hot_enabled", false)) return;
        } else if (!prefs(c).getBoolean("reminder_enabled", true)) {
            return;
        }
        if (!canNotify(c)) return;
        ensureChannel(c);
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        String text = hot ? TEXT_HOT : prefs(c).getString("reminder_text", "");
        if (text == null || text.isEmpty()) text = "今天还没记录，花 3 秒打个卡吧";

        int pf = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) pf |= PendingIntent.FLAG_IMMUTABLE;

        Intent open = new Intent(c, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent piOpen = PendingIntent.getActivity(c, 1002, open, pf);

        Intent sos = new Intent(c, MainActivity.class);
        sos.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        sos.putExtra("qx_action", "sos");
        PendingIntent piSos = PendingIntent.getActivity(c, 1003, sos, pf);

        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            b = new Notification.Builder(c, CHANNEL_ID);
        } else {
            b = new Notification.Builder(c);
        }
        b.setSmallIcon(R.drawable.ic_stat_notify)
                .setContentTitle("清心记")
                .setContentText(text)
                .setStyle(new Notification.BigTextStyle().bigText(text))
                .setAutoCancel(true)
                .setContentIntent(piOpen)
                .addAction(0, "冲动急救", piSos);
        try {
            nm.notify(hot ? 4002 : 4001, b.build());
        } catch (Exception ignored) {
        }
    }

    static void showNotification(Context c) {
        showNotification(c, false);
    }
}
