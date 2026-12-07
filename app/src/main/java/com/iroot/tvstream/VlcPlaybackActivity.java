package com.iroot.tvstream;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import org.videolan.libvlc.LibVLC;
import org.videolan.libvlc.Media;
import org.videolan.libvlc.MediaPlayer;
import org.videolan.libvlc.util.VLCVideoLayout;

import java.util.ArrayList;

public final class VlcPlaybackActivity extends Activity {
    public static final String EXTRA_URL = "vlc_url";
    public static final String EXTRA_TITLE = "vlc_title";

    private static final int BG = Color.rgb(7, 5, 17);
    private static final int PANEL = Color.rgb(24, 17, 43);
    private static final int TILE = Color.rgb(44, 32, 68);
    private static final int PURPLE = Color.rgb(151, 92, 255);
    private static final int MINT = Color.rgb(69, 220, 179);

    private LibVLC libVLC;
    private MediaPlayer mediaPlayer;
    private VLCVideoLayout videoLayout;
    private FrameLayout rootContainer;
    private FrameLayout prayerOverlay;
    private LinearLayout controls;
    private LinearLayout buttonsRow;
    private Button playPauseButton;
    private SeekBar seekBar;
    private TextView timeLabel;
    private TextView statusLabel;
    private boolean controlsVisible;
    private boolean prayerOverlayVisible;
    private boolean prayerReceiverRegistered;
    private boolean pauseWasPlayingForAdhan;
    private boolean consumedCenterUp;
    private long pendingSeekMs = -1L;
    private String mediaUrl = "";
    private String mediaTitle = "";
    private String currentPrayerName = "الصلاة";

    private final BroadcastReceiver prayerReceiver = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            if (intent == null) return;
            if (PrayerAlarmReceiver.ACTION_ADHAN_STARTED.equals(intent.getAction())) {
                currentPrayerName = intent.getStringExtra("prayer_name");
                if (currentPrayerName == null || currentPrayerName.trim().isEmpty()) currentPrayerName = "الصلاة";
                pauseWasPlayingForAdhan = mediaPlayer != null && mediaPlayer.isPlaying();
                if (pauseWasPlayingForAdhan) mediaPlayer.pause();
                showPrayerOverlay();
            } else if (PrayerAlarmReceiver.ACTION_ADHAN_FINISHED.equals(intent.getAction())) {
                hidePrayerOverlay();
                pauseWasPlayingForAdhan = false;
            }
        }
    };
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable hideControlsTask = this::hideControls;
    private final Runnable updateProgressTask = new Runnable() {
        @Override public void run() {
            if (!controlsVisible || mediaPlayer == null) return;
            updateProgress();
            handler.postDelayed(this, 500);
        }
    };

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        mediaUrl = getIntent().getStringExtra(EXTRA_URL);
        mediaTitle = getIntent().getStringExtra(EXTRA_TITLE);
        if (mediaUrl == null || mediaUrl.isEmpty()) {
            finish();
            return;
        }
        buildScreen();
        statusLabel.setText("جارٍ الاتصال بالبث…");
        try {
            ArrayList<String> options = new ArrayList<>();
            options.add("--network-caching=3500");
            options.add("--live-caching=3500");
            options.add("--no-video-title-show");
            libVLC = new LibVLC(this, options);
            mediaPlayer = new MediaPlayer(libVLC);
            mediaPlayer.setEventListener(this::onVlcEvent);
            mediaPlayer.attachViews(videoLayout, null, false, false);

            Media media = new Media(libVLC, Uri.parse(mediaUrl));
            media.setHWDecoderEnabled(true, false);
            media.addOption(":network-caching=3500");
            media.addOption(":live-caching=3500");
            mediaPlayer.setMedia(media);
            media.release();
            mediaPlayer.play();
            videoLayout.requestFocus();
        } catch (Exception | LinkageError error) {
            statusLabel.setText("تعذر تشغيل مشغل VLC على هذا الجهاز");
            new AlertDialog.Builder(this)
                    .setTitle("تعذر فتح مشغل VLC")
                    .setMessage("قد لا يكون الجهاز متوافقًا مع مكتبة VLC المضمنة. يمكنك الرجوع للمشغل الأساسي.")
                    .setPositiveButton("رجوع", (dialog, which) -> finish())
                    .setOnCancelListener(dialog -> finish())
                    .show();
        }
    }

    private void buildScreen() {
        FrameLayout root = new FrameLayout(this);
        rootContainer = root;
        root.setBackgroundColor(Color.BLACK);

        videoLayout = new VLCVideoLayout(this);
        videoLayout.setBackgroundColor(Color.BLACK);
        videoLayout.setFocusable(true);
        videoLayout.setFocusableInTouchMode(true);
        videoLayout.setOnTouchListener((view, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) showControls(true);
            return true;
        });
        root.addView(videoLayout, new FrameLayout.LayoutParams(-1, -1));

        statusLabel = new TextView(this);
        statusLabel.setTextColor(Color.WHITE);
        statusLabel.setTextSize(15);
        statusLabel.setGravity(Gravity.CENTER);
        statusLabel.setPadding(dp(18), dp(8), dp(18), dp(8));
        statusLabel.setBackground(roundRect(0xCC171126, 14));
        FrameLayout.LayoutParams statusParams = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        statusParams.topMargin = dp(24);
        root.addView(statusLabel, statusParams);

        controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.VERTICAL);
        controls.setGravity(Gravity.CENTER);
        controls.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        controls.setPadding(dp(14), dp(8), dp(14), dp(8));
        controls.setBackground(roundRect(0xEE100B1E, 18));
        controls.setVisibility(View.GONE);

        TextView titleLabel = new TextView(this);
        titleLabel.setText(mediaTitle == null || mediaTitle.isEmpty() ? "VLC • i-root tv" : mediaTitle + "  •  VLC");
        titleLabel.setTextColor(Color.WHITE);
        titleLabel.setTextSize(14);
        titleLabel.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
        titleLabel.setGravity(Gravity.CENTER);
        titleLabel.setSingleLine(true);
        titleLabel.setEllipsize(android.text.TextUtils.TruncateAt.END);
        controls.addView(titleLabel, new LinearLayout.LayoutParams(-1, dp(24)));

        LinearLayout progressRow = new LinearLayout(this);
        progressRow.setGravity(Gravity.CENTER_VERTICAL);
        timeLabel = new TextView(this);
        timeLabel.setText("00:00 / --:--");
        timeLabel.setTextColor(Color.WHITE);
        timeLabel.setTextSize(13);
        timeLabel.setGravity(Gravity.CENTER);
        progressRow.addView(timeLabel, new LinearLayout.LayoutParams(dp(120), dp(34)));

        seekBar = new SeekBar(this);
        seekBar.setId(View.generateViewId());
        seekBar.setMax(1000);
        seekBar.setContentDescription("شريط التقدم");
        if (android.os.Build.VERSION.SDK_INT >= 21) {
            seekBar.setProgressTintList(ColorStateList.valueOf(PURPLE));
            seekBar.setThumbTintList(ColorStateList.valueOf(Color.WHITE));
            seekBar.setProgressBackgroundTintList(ColorStateList.valueOf(0xFF655A75));
        }
        progressRow.addView(seekBar, new LinearLayout.LayoutParams(0, dp(40), 1));
        controls.addView(progressRow, new LinearLayout.LayoutParams(-1, dp(42)));

        buttonsRow = new LinearLayout(this);
        buttonsRow.setGravity(Gravity.CENTER);
        buttonsRow.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        controls.addView(buttonsRow, new LinearLayout.LayoutParams(-1, dp(60)));

        Button back10 = addButton("−10 ث", "تأخير 10 ثوانٍ");
        playPauseButton = addButton("⏸", "تشغيل أو إيقاف مؤقت");
        Button forward10 = addButton("+10 ث", "تقديم 10 ثوانٍ");
        back10.setOnClickListener(v -> seekBy(-10_000));
        playPauseButton.setOnClickListener(v -> togglePlayback());
        forward10.setOnClickListener(v -> seekBy(10_000));
        back10.setNextFocusRightId(playPauseButton.getId());
        playPauseButton.setNextFocusLeftId(back10.getId());
        playPauseButton.setNextFocusRightId(forward10.getId());
        forward10.setNextFocusLeftId(playPauseButton.getId());

        seekBar.setNextFocusDownId(playPauseButton.getId());
        back10.setNextFocusUpId(seekBar.getId());
        playPauseButton.setNextFocusUpId(seekBar.getId());
        forward10.setNextFocusUpId(seekBar.getId());

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                if (fromUser && mediaPlayer != null) {
                    long duration = mediaPlayer.getLength();
                    if (duration > 0 && duration != Long.MIN_VALUE)
                        timeLabel.setText(format(duration * progress / bar.getMax()) + " / " + format(duration));
                }
            }
            @Override public void onStartTrackingTouch(SeekBar bar) {
                pendingSeekMs = -1L;
                handler.removeCallbacks(updateProgressTask);
            }
            @Override public void onStopTrackingTouch(SeekBar bar) {
                seekToProgress(bar.getProgress());
                showControls(false);
            }
        });

        FrameLayout.LayoutParams controlsParams = new FrameLayout.LayoutParams(
                Math.min(getResources().getDisplayMetrics().widthPixels - dp(32), dp(980)),
                dp(152), Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        controlsParams.bottomMargin = dp(28);
        root.addView(controls, controlsParams);
        setContentView(root);
        videoLayout.requestFocus();
    }

    private Button addButton(String label, String description) {
        Button button = new Button(this);
        button.setId(View.generateViewId());
        button.setText(label);
        button.setContentDescription(description);
        button.setTextSize(16);
        button.setAllCaps(false);
        button.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
        button.setTextColor(Color.WHITE);
        button.setFocusable(true);
        button.setFocusableInTouchMode(true);
        button.setBackground(roundRect(TILE, 12));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(52), 1);
        params.setMargins(dp(5), 0, dp(5), 0);
        buttonsRow.addView(button, params);
        button.setOnFocusChangeListener((v, focused) -> {
            button.setBackground(focused ? outlined(TILE, Color.WHITE, 2) : roundRect(TILE, 12));
            button.setElevation(focused ? dp(8) : dp(2));
        });
        return button;
    }

    private void onVlcEvent(MediaPlayer.Event event) {
        runOnUiThread(() -> {
            if (event.type == MediaPlayer.Event.Buffering) {
                statusLabel.setText("جارٍ تحميل البث…");
                statusLabel.setVisibility(View.VISIBLE);
            } else if (event.type == MediaPlayer.Event.Playing) {
                statusLabel.setVisibility(View.GONE);
                updatePlayPauseLabel();
            } else if (event.type == MediaPlayer.Event.Paused) {
                statusLabel.setVisibility(View.GONE);
                updatePlayPauseLabel();
            } else if (event.type == MediaPlayer.Event.EncounteredError) {
                statusLabel.setText("تعذر تشغيل هذا البث بصيغة VLC");
                statusLabel.setVisibility(View.VISIBLE);
                Toast.makeText(this, "تعذر تشغيل المادة باستخدام VLC.", Toast.LENGTH_LONG).show();
            } else if (event.type == MediaPlayer.Event.EndReached) {
                statusLabel.setText("انتهى العرض");
                statusLabel.setVisibility(View.VISIBLE);
            } else if (event.type == MediaPlayer.Event.Stopped) {
                updatePlayPauseLabel();
            }
        });
    }

    private void togglePlayback() {
        if (mediaPlayer == null) return;
        if (mediaPlayer.isPlaying()) mediaPlayer.pause();
        else mediaPlayer.play();
        updatePlayPauseLabel();
        showControls(false);
    }

    private void updatePlayPauseLabel() {
        if (playPauseButton == null || mediaPlayer == null) return;
        boolean playing = mediaPlayer.isPlaying();
        playPauseButton.setText(playing ? "⏸" : "▶");
        playPauseButton.setContentDescription(playing ? "إيقاف مؤقت" : "تشغيل");
    }

    private void seekBy(long delta) {
        if (mediaPlayer == null) return;
        long duration = mediaPlayer.getLength();
        long current = mediaPlayer.getTime();
        if (duration > 0 && duration != Long.MIN_VALUE && current >= 0) {
            mediaPlayer.setTime(Math.max(0L, Math.min(duration, current + delta)));
            showControls(false);
        }
    }

    private void seekToProgress(int progress) {
        if (mediaPlayer == null) return;
        long duration = mediaPlayer.getLength();
        if (duration > 0 && duration != Long.MIN_VALUE)
            mediaPlayer.setTime(duration * progress / seekBar.getMax());
    }

    private void updateProgress() {
        if (mediaPlayer == null || seekBar == null || timeLabel == null) return;
        long length = mediaPlayer.getLength();
        long position = Math.max(0L, mediaPlayer.getTime());
        boolean seekable = length > 0 && length != Long.MIN_VALUE;
        seekBar.setEnabled(seekable);
        if (!seekable) {
            timeLabel.setText("بث مباشر");
            seekBar.setProgress(0);
            return;
        }
        if (!seekBar.isPressed()) seekBar.setProgress((int) Math.min(1000L, position * 1000L / length));
        timeLabel.setText(format(position) + " / " + format(length));
    }

    private void showControls(boolean focusPlay) {
        if (controls == null) return;
        controlsVisible = true;
        controls.setVisibility(View.VISIBLE);
        updateProgress();
        updatePlayPauseLabel();
        if (focusPlay) controls.post(() -> {
            if (controlsVisible && playPauseButton != null) playPauseButton.requestFocus();
        });
        statusLabel.setVisibility(View.GONE);
        handler.removeCallbacks(updateProgressTask);
        handler.post(updateProgressTask);
        scheduleHide();
    }

    private void hideControls() {
        handler.removeCallbacks(hideControlsTask);
        handler.removeCallbacks(updateProgressTask);
        controlsVisible = false;
        if (controls != null) controls.setVisibility(View.GONE);
        if (videoLayout != null) videoLayout.requestFocus();
    }

    private void scheduleHide() {
        handler.removeCallbacks(hideControlsTask);
        if (controlsVisible) handler.postDelayed(hideControlsTask, 5000);
    }

    @Override public boolean dispatchKeyEvent(KeyEvent event) {
        int key = event.getKeyCode();
        if (prayerOverlayVisible) {
            boolean center = key == KeyEvent.KEYCODE_DPAD_CENTER || key == KeyEvent.KEYCODE_ENTER
                    || key == KeyEvent.KEYCODE_NUMPAD_ENTER;
            if (center && event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0)
                showStopAdhanConfirmation();
            return true;
        }
        boolean center = key == KeyEvent.KEYCODE_DPAD_CENTER || key == KeyEvent.KEYCODE_ENTER
                || key == KeyEvent.KEYCODE_NUMPAD_ENTER;
        if (event.getAction() == KeyEvent.ACTION_DOWN) {
            if (key == KeyEvent.KEYCODE_BACK || key == KeyEvent.KEYCODE_ESCAPE) {
                showExitConfirmation();
                return true;
            }
            if (controlsVisible && seekBar != null && seekBar.hasFocus()
                    && (key == KeyEvent.KEYCODE_DPAD_LEFT || key == KeyEvent.KEYCODE_DPAD_RIGHT)
                    && mediaPlayer != null) {
                long duration = mediaPlayer.getLength();
                if (duration > 0 && duration != Long.MIN_VALUE) {
                    long base = pendingSeekMs >= 0 ? pendingSeekMs : Math.max(0L, mediaPlayer.getTime());
                    long step = Math.max(10_000L, duration / 20L);
                    long delta = key == KeyEvent.KEYCODE_DPAD_RIGHT ? step : -step;
                    pendingSeekMs = Math.max(0L, Math.min(duration, base + delta));
                    seekBar.setProgress((int) Math.min(1000L, pendingSeekMs * 1000L / duration));
                    timeLabel.setText(format(pendingSeekMs) + " / " + format(duration));
                    scheduleHide();
                    return true;
                }
            }
            if (center && event.getRepeatCount() == 0) {
                if (!controlsVisible || buttonsRow == null || !buttonsRow.hasFocus()) {
                    consumedCenterUp = true;
                    showControls(true);
                    return true;
                }
                scheduleHide();
            } else if (controlsVisible && (key == KeyEvent.KEYCODE_DPAD_LEFT || key == KeyEvent.KEYCODE_DPAD_RIGHT
                    || key == KeyEvent.KEYCODE_DPAD_UP || key == KeyEvent.KEYCODE_DPAD_DOWN)) {
                scheduleHide();
            }
        } else if (event.getAction() == KeyEvent.ACTION_UP
                && (key == KeyEvent.KEYCODE_DPAD_LEFT || key == KeyEvent.KEYCODE_DPAD_RIGHT)
                && pendingSeekMs >= 0) {
            long target = pendingSeekMs;
            pendingSeekMs = -1L;
            if (mediaPlayer != null) mediaPlayer.setTime(target);
            updateProgress();
            scheduleHide();
            return true;
        } else if (event.getAction() == KeyEvent.ACTION_UP && center) {
            if (consumedCenterUp) {
                consumedCenterUp = false;
                return true;
            }
            if (controlsVisible && buttonsRow != null && buttonsRow.hasFocus()) {
                View focused = getCurrentFocus();
                if (focused != null) focused.performClick();
                return true;
            }
            if (videoLayout != null && videoLayout.hasFocus()) {
                consumedCenterUp = true;
                showControls(true);
                return true;
            }
        }
        return super.dispatchKeyEvent(event);
    }

    private void showPrayerOverlay() {
        if (prayerOverlayVisible || rootContainer == null) return;
        prayerOverlayVisible = true;
        hideControls();
        prayerOverlay = new FrameLayout(this);
        prayerOverlay.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF120A25, 0xFF06040D, 0xFF291249}));
        prayerOverlay.setFocusable(true);
        prayerOverlay.setClickable(true);
        prayerOverlay.setOnClickListener(v -> showStopAdhanConfirmation());

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER);
        content.setPadding(dp(32), dp(24), dp(32), dp(24));
        TextView mosque = new TextView(this);
        mosque.setText("🕌");
        mosque.setTextSize(64);
        mosque.setGravity(Gravity.CENTER);
        content.addView(mosque, new LinearLayout.LayoutParams(-1, dp(100)));
        TextView title = new TextView(this);
        title.setText("حان الآن وقت صلاة " + currentPrayerName);
        title.setTextColor(Color.WHITE);
        title.setTextSize(30);
        title.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        content.addView(title, new LinearLayout.LayoutParams(-1, dp(70)));
        TextView message = new TextView(this);
        message.setText("تم إيقاف المشاهدة مؤقتًا أثناء الأذان");
        message.setTextColor(0xFFD7D0E5);
        message.setTextSize(18);
        message.setGravity(Gravity.CENTER);
        content.addView(message, new LinearLayout.LayoutParams(-1, dp(50)));
        TextView hint = new TextView(this);
        hint.setText("اضغط زر المنتصف إذا أردت إيقاف الأذان");
        hint.setTextColor(MINT);
        hint.setTextSize(15);
        hint.setGravity(Gravity.CENTER);
        content.addView(hint, new LinearLayout.LayoutParams(-1, dp(42)));
        prayerOverlay.addView(content, new FrameLayout.LayoutParams(-1, -1));
        rootContainer.addView(prayerOverlay, new FrameLayout.LayoutParams(-1, -1));
        prayerOverlay.requestFocus();
    }

    private void hidePrayerOverlay() {
        if (!prayerOverlayVisible) return;
        prayerOverlayVisible = false;
        if (prayerOverlay != null && prayerOverlay.getParent() instanceof ViewGroup)
            ((ViewGroup) prayerOverlay.getParent()).removeView(prayerOverlay);
        prayerOverlay = null;
        if (pauseWasPlayingForAdhan) showControls(true);
    }

    private void showStopAdhanConfirmation() {
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("إيقاف الأذان؟")
                .setMessage("هل تريد إيقاف أذان " + currentPrayerName + "؟")
                .setNegativeButton("لا", null)
                .setPositiveButton("نعم، إيقاف الأذان", (d, which) -> {
                    Intent stop = new Intent(this, PrayerAudioService.class)
                            .setAction(PrayerAlarmReceiver.ACTION_STOP_ADHAN);
                    try { startService(stop); }
                    catch (RuntimeException error) { hidePrayerOverlay(); }
                })
                .create();
        dialog.setOnShowListener(d -> {
            Button no = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
            if (no != null) no.requestFocus();
        });
        dialog.show();
    }

    private void registerPrayerReceiver() {
        if (prayerReceiverRegistered) return;
        IntentFilter filter = new IntentFilter();
        filter.addAction(PrayerAlarmReceiver.ACTION_ADHAN_STARTED);
        filter.addAction(PrayerAlarmReceiver.ACTION_ADHAN_FINISHED);
        if (Build.VERSION.SDK_INT >= 33)
            registerReceiver(prayerReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        else registerReceiver(prayerReceiver, filter);
        prayerReceiverRegistered = true;
    }

    private void showExitConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("العودة للمشغل الأساسي؟")
                .setMessage("سيتم إيقاف مشغل VLC والعودة إلى i-root tv.")
                .setNegativeButton("متابعة العرض", null)
                .setPositiveButton("رجوع", (dialog, which) -> finish())
                .show();
    }

    private String format(long ms) {
        long seconds = Math.max(0L, ms / 1000L);
        long hours = seconds / 3600L;
        long minutes = (seconds % 3600L) / 60L;
        long remainder = seconds % 60L;
        return hours > 0 ? String.format(java.util.Locale.ROOT, "%d:%02d:%02d", hours, minutes, remainder)
                : String.format(java.util.Locale.ROOT, "%02d:%02d", minutes, remainder);
    }

    private GradientDrawable roundRect(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    private GradientDrawable outlined(int color, int strokeColor, int stroke) {
        GradientDrawable drawable = roundRect(color, 12);
        drawable.setStroke(dp(stroke), strokeColor);
        return drawable;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void releasePlayer() {
        handler.removeCallbacks(hideControlsTask);
        handler.removeCallbacks(updateProgressTask);
        if (mediaPlayer != null) {
            try {
                mediaPlayer.stop();
                mediaPlayer.detachViews();
            } catch (RuntimeException ignored) { }
            mediaPlayer.release();
            mediaPlayer = null;
        }
        if (libVLC != null) {
            libVLC.release();
            libVLC = null;
        }
    }

    @Override protected void onStart() {
        super.onStart();
        registerPrayerReceiver();
    }

    @Override protected void onStop() {
        if (prayerReceiverRegistered) {
            unregisterReceiver(prayerReceiver);
            prayerReceiverRegistered = false;
        }
        releasePlayer();
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        super.onStop();
    }

    @Override protected void onDestroy() {
        releasePlayer();
        super.onDestroy();
    }
}
