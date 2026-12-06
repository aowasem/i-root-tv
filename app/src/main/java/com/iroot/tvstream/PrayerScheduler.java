package com.iroot.tvstream;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.util.Calendar;
import java.util.TimeZone;

final class PrayerScheduler {
    static void schedule(Context context, PrayerTimesClient.Times times) {
        AlarmManager alarms = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarms == null) return;
        long now = System.currentTimeMillis();
        for (int i = 0; i < times.millis.length; i++) {
            Intent intent = new Intent(context, PrayerAlarmReceiver.class)
                    .setAction(PrayerAlarmReceiver.ACTION_PRAYER)
                    .putExtra("prayer_index", i)
                    .putExtra("prayer_time", times.values[i]);
            PendingIntent pending = PendingIntent.getBroadcast(context, 100 + i, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            if (times.millis[i] <= now) { alarms.cancel(pending); continue; }
            setAlarm(alarms, times.millis[i], pending);
        }
        scheduleRefresh(context, times.timezone);
    }

    static void scheduleRefresh(Context context, String timezone) {
        AlarmManager alarms = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarms == null) return;
        TimeZone zone = TimeZone.getTimeZone(timezone);
        Calendar next = Calendar.getInstance(zone);
        next.add(Calendar.DAY_OF_YEAR, 1);
        next.set(Calendar.HOUR_OF_DAY, 0); next.set(Calendar.MINUTE, 5);
        next.set(Calendar.SECOND, 0); next.set(Calendar.MILLISECOND, 0);
        Intent intent = new Intent(context, PrayerAlarmReceiver.class).setAction(PrayerAlarmReceiver.ACTION_REFRESH);
        PendingIntent pending = PendingIntent.getBroadcast(context, 199, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        setAlarm(alarms, next.getTimeInMillis(), pending);
    }

    static void scheduleImmediateRefresh(Context context) {
        Intent intent = new Intent(context, PrayerAlarmReceiver.class).setAction(PrayerAlarmReceiver.ACTION_REFRESH);
        PendingIntent pending = PendingIntent.getBroadcast(context, 199, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager alarms = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarms != null) alarms.set(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + 1000, pending);
    }

    static void cancel(Context context) {
        AlarmManager alarms = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarms == null) return;
        for (int i = 0; i < PrayerTimesClient.KEYS.length; i++) {
            Intent intent = new Intent(context, PrayerAlarmReceiver.class).setAction(PrayerAlarmReceiver.ACTION_PRAYER);
            PendingIntent pending = PendingIntent.getBroadcast(context, 100 + i, intent,
                    PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);
            if (pending != null) { alarms.cancel(pending); pending.cancel(); }
        }
        Intent refresh = new Intent(context, PrayerAlarmReceiver.class).setAction(PrayerAlarmReceiver.ACTION_REFRESH);
        PendingIntent pending = PendingIntent.getBroadcast(context, 199, refresh,
                PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);
        if (pending != null) { alarms.cancel(pending); pending.cancel(); }
    }

    private static void setAlarm(AlarmManager alarms, long time, PendingIntent pending) {
        if (Build.VERSION.SDK_INT >= 31 && !alarms.canScheduleExactAlarms()) {
            alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pending);
        } else {
            alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pending);
        }
    }

    private PrayerScheduler() { }
}
