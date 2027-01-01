package com.qingxinji.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class ReminderReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        boolean hot = intent != null && intent.getBooleanExtra("qx_hot", false);
        ReminderScheduler.showNotification(context, hot);
        ReminderScheduler.rescheduleFromPrefs(context);
    }
}
