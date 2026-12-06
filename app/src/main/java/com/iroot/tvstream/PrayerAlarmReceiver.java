package com.iroot.tvstream;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.os.Build;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class PrayerAlarmReceiver extends android.content.BroadcastReceiver {
    static final String ACTION_PRAYER = "com.iroot.tvstream.PRAYER_ALERT";
    static final String ACTION_REFRESH = "com.iroot.tvstream.PRAYER_REFRESH";
    static final String ACTION_ADHAN_STARTED = "com.iroot.tvstream.ADHAN_STARTED";
    static final String ACTION_ADHAN_FINISHED = "com.iroot.tvstream.ADHAN_FINISHED";
    static final String ACTION_STOP_ADHAN = "com.iroot.tvstream.STOP_ADHAN";
    static final String NASSER_AZAN_URL = "https://archive.org/download/quran_qtami/azan.MP3";
    static final String SYSTEM_ALARM_AUDIO = "__system_alarm__";
    static final String CHANNEL_SOUND = "prayer_alert_sound";
    static final String CHANNEL_SILENT = "prayer_alert_silent";
    private static final int NOTIFICATION_ID = 5160;

    @Override public void onReceive(Context context, Intent intent) {
        String action = intent == null ? "" : intent.getAction();
        if (ACTION_REFRESH.equals(action) || Intent.ACTION_BOOT_COMPLETED.equals(action)
                || "android.intent.action.TIME_SET".equals(action) || Intent.ACTION_TIMEZONE_CHANGED.equals(action)
                || Intent.ACTION_DATE_CHANGED.equals(action)) {
            refreshTimes(context);
            return;
        }
        if (!ACTION_PRAYER.equals(action)) return;
        android.content.SharedPreferences prefs = context.getSharedPreferences("iroottv", Context.MODE_PRIVATE);
        if (!prefs.getBoolean("prayer_alerts_enabled", false)) return;
        int index = intent.getIntExtra("prayer_index", -1);
        if (index < 0 || index >= PrayerTimesClient.ARABIC.length) return;
        String prayer = PrayerTimesClient.ARABIC[index];
        String audioUri = prefs.getString("prayer_audio_uri", NASSER_AZAN_URL);
        if (SYSTEM_ALARM_AUDIO.equals(audioUri)) {
            android.net.Uri systemTone = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            audioUri = systemTone == null ? NASSER_AZAN_URL : systemTone.toString();
        }
        if (audioUri.isEmpty()) audioUri = NASSER_AZAN_URL;
        if (!audioUri.isEmpty()) {
            Intent service = new Intent(context, PrayerAudioService.class)
                    .putExtra("prayer_name", prayer)
                    .putExtra("audio_uri", audioUri);
            try {
                if (Build.VERSION.SDK_INT >= 26) context.startForegroundService(service);
                else context.startService(service);
            } catch (RuntimeException error) {
                showNotification(context, prayer, false);
            }
            context.sendBroadcast(new Intent(ACTION_ADHAN_STARTED).setPackage(context.getPackageName())
                    .putExtra("prayer_name", prayer));
        } else showNotification(context, prayer, true);
    }

    private void refreshTimes(Context context) {
        android.content.SharedPreferences prefs = context.getSharedPreferences("iroottv", Context.MODE_PRIVATE);
        if (!prefs.getBoolean("prayer_alerts_enabled", false)) return;
        String city = prefs.getString("prayer_city", "");
        String country = prefs.getString("prayer_country", "");
        int method = prefs.getInt("prayer_method", 5);
        if (city.isEmpty() || country.isEmpty()) return;
        final PendingResult pending = goAsync();
        ExecutorService worker = Executors.newSingleThreadExecutor();
        worker.execute(() -> {
            try {
                PrayerTimesClient.Times times = PrayerTimesClient.fetch(city, country, method);
                PrayerScheduler.schedule(context, times);
                prefs.edit().putString("prayer_timezone", times.timezone)
                        .putString("prayer_date", times.date)
                        .putString("prayer_fajr", times.values[0]).putString("prayer_dhuhr", times.values[1])
                        .putString("prayer_asr", times.values[2]).putString("prayer_maghrib", times.values[3])
                        .putString("prayer_isha", times.values[4]).apply();
            } catch (Exception ignored) {
                PrayerScheduler.scheduleRefresh(context, prefs.getString("prayer_timezone", "Africa/Cairo"));
            } finally { pending.finish(); worker.shutdown(); }
        });
    }

    static Notification buildNotification(Context context, String prayer, boolean withSound) {
        String channelId = withSound ? CHANNEL_SOUND : CHANNEL_SILENT;
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26 && manager != null && manager.getNotificationChannel(channelId) == null) {
            NotificationChannel channel = new NotificationChannel(channelId,
                    withSound ? "تنبيهات الصلاة" : "تشغيل الأذان", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("تنبيه عند دخول وقت الصلاة المحدد");
            if (withSound) channel.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),
                    new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build());
            else channel.setSound(null, null);
            manager.createNotificationChannel(channel);
        }
        Intent open = new Intent(context, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent content = PendingIntent.getActivity(context, 700, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(context, channelId) : new Notification.Builder(context);
        builder.setSmallIcon(R.drawable.notification_icon)
                .setContentTitle("حان الآن وقت صلاة " + prayer)
                .setContentText("i-root tv • مواقيت الصلاة حسب المدينة المحددة")
                .setCategory(Notification.CATEGORY_ALARM).setAutoCancel(true).setContentIntent(content)
                .setOngoing(!withSound);
        if (Build.VERSION.SDK_INT < 26 && withSound) builder.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM));
        return builder.build();
    }

    static void showNotification(Context context, String prayer, boolean withSound) {
        if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return;
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) manager.notify(NOTIFICATION_ID, buildNotification(context, prayer, withSound));
    }
}
