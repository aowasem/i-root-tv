package com.iroot.tvstream;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.media3.common.MediaItem;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

import org.w3c.dom.NamedNodeMap;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private static final int BG = Color.rgb(16, 20, 27);
    private static final int PANEL = Color.rgb(26, 33, 43);
    private static final int ACCENT = Color.rgb(82, 214, 181);
    private final List<Channel> channels = new ArrayList<>();
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private android.content.SharedPreferences prefs;
    private ExoPlayer player;
    private PlayerView playerView;
    private LinearLayout channelRows;
    private TextView status;
    private TextView nowPlaying;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        prefs = getSharedPreferences("iptv", MODE_PRIVATE);
        player = new ExoPlayer.Builder(this).build();
        makeScreen();
        String saved = prefs.getString("playlist", "");
        if (!saved.isEmpty()) loadPlaylist(saved);
        else showEmptyState();
    }

    private void makeScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(26), dp(18), dp(26), dp(16));
        root.setBackgroundColor(BG);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = text("مشغل التلفزيون", 26, Color.WHITE, true);
        header.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
        Button add = button("إضافة قائمة");
        add.setOnClickListener(v -> askPlaylistUrl());
        header.addView(add);
        root.addView(header);

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams bodyParams = new LinearLayout.LayoutParams(-1, 0, 1);
        bodyParams.topMargin = dp(14);
        root.addView(body, bodyParams);

        LinearLayout listPanel = new LinearLayout(this);
        listPanel.setOrientation(LinearLayout.VERTICAL);
        listPanel.setPadding(dp(12), dp(12), dp(12), dp(12));
        listPanel.setBackground(round(PANEL, 18));
        body.addView(listPanel, new LinearLayout.LayoutParams(dp(330), -1));
        TextView listTitle = text("القنوات", 20, Color.WHITE, true);
        listPanel.addView(listTitle);
        status = text("أضف رابط قائمة M3U لعرض القنوات", 14, 0xFFB9C2CE, false);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(-1, -2);
        statusParams.topMargin = dp(8);
        listPanel.addView(status, statusParams);
        ScrollView scroll = new ScrollView(this);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(-1, 0, 1);
        scrollParams.topMargin = dp(8);
        listPanel.addView(scroll, scrollParams);
        channelRows = new LinearLayout(this);
        channelRows.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(channelRows);

        LinearLayout videoPanel = new LinearLayout(this);
        videoPanel.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams videoParams = new LinearLayout.LayoutParams(0, -1, 1);
        videoParams.leftMargin = dp(16);
        body.addView(videoPanel, videoParams);
        playerView = new PlayerView(this);
        playerView.setPlayer(player);
        playerView.setUseController(true);
        playerView.setBackgroundColor(Color.BLACK);
        videoPanel.addView(playerView, new LinearLayout.LayoutParams(-1, 0, 1));
        nowPlaying = text("اختر قناة لبدء المشاهدة", 16, 0xFFB9C2CE, false);
        LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(-1, dp(38));
        np.topMargin = dp(8);
        videoPanel.addView(nowPlaying, np);

        setContentView(root);
        add.requestFocus();
        player.addListener(new Player.Listener() {
            @Override public void onPlayerError(PlaybackException error) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this,
                        "تعذر تشغيل القناة. تحقق من الرابط أو صيغة البث.", Toast.LENGTH_LONG).show());
            }
        });
    }

    private void showEmptyState() {
        status.setText("أضف رابط قائمة M3U لعرض القنوات");
    }

    private void askPlaylistUrl() {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setText(prefs.getString("playlist", ""));
        input.setHint("https://example.com/list.m3u");
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        input.setSelectAllOnFocus(true);
        new AlertDialog.Builder(this)
                .setTitle("رابط قائمة M3U / M3U8")
                .setMessage("أدخل رابط قائمة تملك حق استخدامها")
                .setView(input)
                .setNegativeButton("إلغاء", null)
                .setNeutralButton("مسح القائمة", (d, w) -> {
                    prefs.edit().remove("playlist").apply();
                    channels.clear(); renderChannels();
                    player.stop(); nowPlaying.setText("اختر قناة لبدء المشاهدة");
                    showEmptyState();
                })
                .setPositiveButton("تحميل", (d, w) -> {
                    String url = input.getText().toString().trim();
                    if (!url.startsWith("https://") && !url.startsWith("http://")) {
                        Toast.makeText(this, "أدخل رابطاً يبدأ بـ http أو https", Toast.LENGTH_LONG).show();
                        return;
                    }
                    prefs.edit().putString("playlist", url).apply();
                    loadPlaylist(url);
                }).show();
    }

    private void loadPlaylist(String address) {
        status.setText("جارٍ تحميل القائمة…");
        io.execute(() -> {
            List<Channel> parsed;
            try {
                HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(20000);
                connection.setRequestProperty("User-Agent", "TVStreamPlayer/0.1 AndroidTV");
                connection.connect();
                int code = connection.getResponseCode();
                if (code < 200 || code >= 300) throw new IllegalStateException("HTTP " + code);
                try (InputStream in = connection.getInputStream()) {
                    parsed = parseM3u(in);
                } finally { connection.disconnect(); }
                if (parsed.isEmpty()) throw new IllegalStateException("لا توجد قنوات في القائمة");
                List<Channel> result = parsed;
                runOnUiThread(() -> {
                    channels.clear(); channels.addAll(result); renderChannels();
                    status.setText(channels.size() + " قناة");
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    status.setText("تعذر تحميل القائمة");
                    Toast.makeText(this, "فشل تحميل القائمة. راجع الرابط واتصال التلفزيون.", Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private List<Channel> parseM3u(InputStream input) throws Exception {
        List<Channel> out = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            String line;
            String name = null;
            String group = "عام";
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("#EXTINF:")) {
                    int comma = line.lastIndexOf(',');
                    name = comma >= 0 ? line.substring(comma + 1).trim() : "قناة";
                    group = "عام";
                    int groupAt = line.indexOf("group-title=\"");
                    if (groupAt >= 0) {
                        int start = groupAt + 13, end = line.indexOf('"', start);
                        if (end > start) group = line.substring(start, end);
                    }
                } else if (!line.isEmpty() && !line.startsWith("#") && name != null) {
                    if (line.startsWith("http://") || line.startsWith("https://")) out.add(new Channel(name, group, line));
                    name = null;
                }
            }
        }
        return out;
    }

    private void renderChannels() {
        channelRows.removeAllViews();
        for (Channel c : channels) {
            TextView row = text(c.name, 16, Color.WHITE, false);
            row.setSingleLine(true);
            row.setEllipsize(android.text.TextUtils.TruncateAt.END);
            row.setPadding(dp(12), dp(11), dp(12), dp(11));
            row.setFocusable(true);
            row.setBackground(round(PANEL, 12));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
            params.topMargin = dp(5);
            channelRows.addView(row, params);
            row.setOnClickListener(v -> play(c));
            row.setOnFocusChangeListener((v, focused) -> {
                row.setBackground(round(focused ? 0xFF254B46 : PANEL, 12));
                row.setTextColor(focused ? ACCENT : Color.WHITE);
            });
        }
        if (!channels.isEmpty() && channelRows.getChildCount() > 0) channelRows.getChildAt(0).requestFocus();
    }

    private void play(Channel c) {
        nowPlaying.setText(c.group + "  •  " + c.name);
        player.setMediaItem(MediaItem.fromUri(c.url));
        player.prepare();
        player.play();
        playerView.requestFocus();
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setGravity(Gravity.CENTER_VERTICAL);
        return t;
    }

    private Button button(String label) {
        Button b = new Button(this);
        b.setText(label); b.setTextColor(BG); b.setTextSize(15);
        b.setAllCaps(false); b.setBackground(round(ACCENT, 12));
        b.setPadding(dp(16), 0, dp(16), 0);
        b.setFocusable(true);
        return b;
    }

    private GradientDrawable round(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(radius));
        return d;
    }

    private int dp(float value) { return (int) (value * getResources().getDisplayMetrics().density + 0.5f); }

    @Override public boolean dispatchKeyEvent(KeyEvent event) {
        if (event.getAction() == KeyEvent.ACTION_DOWN && event.getKeyCode() == KeyEvent.KEYCODE_BACK
                && player != null && player.isPlaying()) {
            player.pause();
        }
        return super.dispatchKeyEvent(event);
    }

    @Override protected void onDestroy() {
        if (player != null) player.release();
        io.shutdownNow();
        super.onDestroy();
    }

    private static class Channel {
        final String name, group, url;
        Channel(String name, String group, String url) { this.name = name; this.group = group; this.url = url; }
    }
}
