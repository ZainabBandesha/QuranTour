package com.example.qurantour.utils;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.example.qurantour.ReminderActivity;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            if (ProgressManager.isNotificationsEnabled(context)) {
                int hour = ProgressManager.getReminderHour(context);
                int minute = ProgressManager.getReminderMinute(context);
                // Reschedule the alarm
                ReminderActivity.scheduleNotification(context, hour, minute);
            }
        }
    }
}
