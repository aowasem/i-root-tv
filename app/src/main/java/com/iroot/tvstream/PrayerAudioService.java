package com.iroot.tvstream;

import android.app.Service;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.IBinder;

public final class PrayerAudioService extends Service {
    private MediaPlayer mediaPlayer;
    private String activePrayer = "الصلاة";
    private static final int FOREGROUND_ID = 5161;

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && PrayerAlarmReceiver.ACTION_STOP_ADHAN.equals(intent.getAction())) {
            releasePlayer();
            announceFinished(activePrayer);
            stopSelf(startId);
            return START_NOT_STICKY;
        }
        String name = intent == null ? "الصلاة" : intent.getStringExtra("prayer_name");
        String source = intent == null ? "" : intent.getStringExtra("audio_uri");
        final String prayerName = name == null ? "الصلاة" : name;
        activePrayer = prayerName;
        releasePlayer();
        startForeground(FOREGROUND_ID, PrayerAlarmReceiver.buildNotification(this, prayerName, false));
        try {
            mediaPlayer = new MediaPlayer();
            mediaPlayer.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());
            mediaPlayer.setDataSource(this, Uri.parse(source));
            mediaPlayer.setOnCompletionListener(mp -> {
                announceFinished(prayerName);
                stopSelf(startId);
            });
            mediaPlayer.setOnErrorListener((mp, what, extra) -> {
                PrayerAlarmReceiver.showNotification(this, prayerName, true);
                announceFinished(prayerName);
                stopSelf(startId); return true;
            });
            mediaPlayer.setOnPreparedListener(MediaPlayer::start);
            mediaPlayer.prepareAsync();
        } catch (Exception error) {
            PrayerAlarmReceiver.showNotification(this, prayerName, true);
            announceFinished(prayerName);
            stopSelf(startId);
        }
        return START_NOT_STICKY;
    }

    @Override public void onDestroy() {
        releasePlayer();
        if (Build.VERSION.SDK_INT >= 24) stopForeground(STOP_FOREGROUND_REMOVE);
        else stopForeground(true);
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }

    private void announceFinished(String prayer) {
        sendBroadcast(new Intent(PrayerAlarmReceiver.ACTION_ADHAN_FINISHED)
                .setPackage(getPackageName()).putExtra("prayer_name", prayer));
    }

    private void releasePlayer() {
        if (mediaPlayer == null) return;
        try { if (mediaPlayer.isPlaying()) mediaPlayer.stop(); } catch (IllegalStateException ignored) { }
        mediaPlayer.release();
        mediaPlayer = null;
    }
}
