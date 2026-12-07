package com.iroot.tvstream;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.provider.Settings;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.GridView;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import android.util.LruCache;

import androidx.media3.common.MediaItem;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.datasource.DefaultDataSource;
import androidx.media3.datasource.DefaultHttpDataSource;
import androidx.media3.datasource.HttpDataSource;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory;
import androidx.media3.exoplayer.upstream.DefaultLoadErrorHandlingPolicy;
import androidx.media3.ui.PlayerView;

import org.json.JSONObject;

import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Locale;
import java.security.MessageDigest;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@UnstableApi
public class MainActivity extends Activity {
    private static final int AUDIO_PICK_REQUEST = 511;
    private static final int IMAGE_PICK_REQUEST = 513;
    private static final int EXACT_ALARM_REQUEST = 512;
    private static final String CATEGORY_RECENT = "__recent__";
    private static final String CATEGORY_FAVORITES = "__favorites__";
    private static final String CATEGORY_DIVIDER = "__divider__";
    private static final String[] COUNTRY_AR = {"مصر", "السعودية", "الإمارات", "الكويت", "قطر", "البحرين", "عُمان", "اليمن", "العراق", "الأردن", "فلسطين", "لبنان", "سوريا", "المغرب", "الجزائر", "تونس", "ليبيا", "السودان", "موريتانيا", "الصومال", "جيبوتي", "جزر القمر"};
    private static final String[] COUNTRY_API = {"Egypt", "Saudi Arabia", "United Arab Emirates", "Kuwait", "Qatar", "Bahrain", "Oman", "Yemen", "Iraq", "Jordan", "Palestine", "Lebanon", "Syria", "Morocco", "Algeria", "Tunisia", "Libya", "Sudan", "Mauritania", "Somalia", "Djibouti", "Comoros"};
    private static final String[] CITY_DEFAULT = {"Cairo", "Riyadh", "Dubai", "Kuwait City", "Doha", "Manama", "Muscat", "Sana'a", "Baghdad", "Amman", "Ramallah", "Beirut", "Damascus", "Rabat", "Algiers", "Tunis", "Tripoli", "Khartoum", "Nouakchott", "Mogadishu", "Djibouti", "Moroni"};
    private static final int[] COUNTRY_METHOD = {5, 4, 16, 9, 10, 8, 8, 8, 3, 23, 3, 3, 3, 21, 19, 18, 3, 3, 3, 3, 8, 3};
    private static final String[] METHOD_LABELS = {"الهيئة المصرية العامة للمساحة", "أم القرى - مكة", "رابطة العالم الإسلامي", "الجمعية الإسلامية لأمريكا الشمالية", "منطقة الخليج", "الكويت", "قطر", "دبي (تجريبي)", "تونس", "الجزائر", "المغرب", "الأردن", "تركيا", "كراتشي", "إيران", "جعفري"};
    private static final int[] METHOD_IDS = {5, 4, 3, 2, 8, 9, 10, 16, 18, 19, 21, 23, 13, 1, 7, 0};
    private static final int BG = Color.rgb(8, 5, 20);
    private static final int PANEL = Color.rgb(21, 15, 39);
    private static final int TILE = Color.rgb(37, 27, 62);
    private static final int MINT = Color.rgb(190, 116, 255);
    private static final int BLUE = Color.rgb(105, 66, 214);
    private static final int AMBER = Color.rgb(159, 73, 222);
    private static final int PURPLE = Color.rgb(77, 39, 142);
    private static final int MUTED = Color.rgb(183, 174, 205);
    private static final String[][] MOSQUE_SCENES = {
            {"المسجد الحرام — مكة المكرمة", "Masjid al-Haram panorama.JPG", "Bluemangoa2z", "CC BY 3.0",
                    "https://commons.wikimedia.org/wiki/File:Masjid_al-Haram_panorama.JPG"},
            {"جامع السلطان أحمد — إسطنبول", "Sultan Ahmed Mosque - Istanbul.jpg", "neverbutterfly", "CC BY 2.0",
                    "https://commons.wikimedia.org/wiki/File:Sultan_Ahmed_Mosque_-_Istanbul.jpg"},
            {"المسجد الأقصى — القدس", "Al Aqsa Mosque.jpg", "Sustructu", "CC BY 3.0",
                    "https://commons.wikimedia.org/wiki/File:Al_Aqsa_Mosque.jpg"},
            {"الجامع الكبير — جِنيّة، مالي", "Great Mosque of Djenne.jpg", "Brittany Danisch", "CC BY 2.0",
                    "https://commons.wikimedia.org/wiki/File:Great_Mosque_of_Djenne.jpg"},
            {"الجامع الكبير — سامراء، العراق", "Great Mosque of Samarra.jpg", "Izzedine", "CC BY 3.0",
                    "https://commons.wikimedia.org/wiki/File:Great_Mosque_of_Samarra.jpg"}
    };
    private static final String[][] NATURE_SCENES = {
            {"هدوء الصحراء", "Desert dunes.jpg", "Wikigab", "ملكية عامة",
                    "https://commons.wikimedia.org/wiki/File:Desert_dunes.jpg"},
            {"غروب الجبال — سريلانكا", "Sunset over mountains.jpg", "Sachin Kaveesha Fernando", "CC BY-SA 4.0",
                    "https://commons.wikimedia.org/wiki/File:Sunset_over_mountains.jpg"},
            {"شلال بين الطبيعة", "Landscape waterfall.jpg", "Shail112", "CC BY-SA 4.0",
                    "https://commons.wikimedia.org/wiki/File:Landscape_waterfall.jpg"},
            {"غروب المحيط", "Sunset in the Ocean.jpg", "((brian))", "CC BY 2.0",
                    "https://commons.wikimedia.org/wiki/File:Sunset_in_the_Ocean.jpg"}
    };

    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final ExecutorService imageIo = Executors.newFixedThreadPool(3);
    private final List<MediaCatalog.Entry> visibleEntries = new ArrayList<>();
    private final List<MediaCatalog.Entry> allSectionEntries = new ArrayList<>();
    private final LruCache<String, Bitmap> posterCache = new LruCache<String, Bitmap>((int)Math.min(Runtime.getRuntime().maxMemory() / 8, 32 * 1024 * 1024)) {
        @Override protected int sizeOf(String key, Bitmap bitmap) { return Math.max(1, bitmap.getByteCount()); }
    };

    private CredentialVault vault;
    private android.content.SharedPreferences appPrefs;
    private ExoPlayer player;
    private PlayerView playerView;
    private FrameLayout playerScreen;
    private LinearLayout playerControls;
    private LinearLayout playerButtonsRow;
    private Button previousEpisodeButton;
    private Button playPauseButton;
    private Button nextEpisodeButton;
    private SeekBar playbackSeekBar;
    private TextView playbackTimeLabel;
    private final Handler playerUiHandler = new Handler(Looper.getMainLooper());
    private final Runnable hidePlayerControlsTask = this::hidePlayerControls;
    private final Runnable updatePlaybackProgressTask = new Runnable() {
        @Override public void run() {
            if (!playerControlsVisible || playbackSeekBar == null || player == null) return;
            updatePlaybackProgress();
            playerUiHandler.postDelayed(this, 500);
        }
    };
    private final List<MediaCatalog.Episode> activeEpisodes = new ArrayList<>();
    private String activeSeriesTitle = "";
    private int activeEpisodeIndex = -1;
    private MediaCatalog.Entry detailEntry;
    private MediaCatalog.Details detailData;
    private Button detailResumeButton;
    private Button detailSeasonButton;
    private Button detailEpisodesButton;
    private String selectedDetailSeason = "all";
    private ScrollView detailScroll;
    private LinearLayout detailPage;
    private LinearLayout detailEpisodeContainer;
    private TextView detailEpisodesHeading;
    private final Set<String> loadedEpisodeImages = new HashSet<>();
    private boolean playerControlsVisible;
    private boolean closeDialogShowing;
    private boolean adhanShowing;
    private boolean awaitingAdhanResume;
    private boolean adhanPromptShowing;
    private boolean adhanReceiverRegistered;
    private final Set<String> queuedAdhanImages = Collections.synchronizedSet(new HashSet<>());
    private int adhanSceneIndex;
    private int savedSystemUiVisibility;
    private String activePrayerName = "الصلاة";
    private FrameLayout adhanOverlay;
    private ImageView adhanImage;
    private TextView adhanPrayerLabel;
    private TextView adhanMosqueLabel;
    private TextView adhanPhotoCredit;
    private final Runnable nextAdhanSceneTask = this::showNextAdhanScene;
    private final BroadcastReceiver prayerUiReceiver = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            if (intent == null) return;
            if (PrayerAlarmReceiver.ACTION_ADHAN_STARTED.equals(intent.getAction())) {
                showPrayerAdhan(intent.getStringExtra("prayer_name"));
            } else if (PrayerAlarmReceiver.ACTION_ADHAN_FINISHED.equals(intent.getAction())) {
                hidePrayerAdhan();
            }
        }
    };
    private LinearLayout appRoot;
    private GridView posterGrid;
    private ListView categoryList;
    private CategoryAdapter categoryAdapter;
    private final List<String> categoryOptionIds = new ArrayList<>();
    private TextView resultSummary;
    private EditText searchInput;
    private PosterAdapter posterAdapter;
    private XtreamClient client;
    private MediaCatalog catalog;
    private String currentSection = MediaCatalog.LIVE;
    private String currentScreen = "login";
    private String selectedCategory = "all";
    private String searchQuery = "";
    private String currentTitle = "";
    private String currentUrl = "";
    private int transientPlaybackRetryCount;
    private long playbackStartedElapsedMs;
    private Runnable pendingPlaybackRetry;
    private String currentPlaybackPositionKey = "";
    private String currentLegacyPlaybackPositionKey = "";
    private long pendingResumePositionMs;
    private boolean resumePending;
    private boolean replacingPlaybackItem;
    private final Runnable savePlaybackPositionTask = new Runnable() {
        @Override public void run() {
            if (!"player".equals(currentScreen) || player == null || !player.isPlaying()) return;
            saveCurrentPlaybackPosition();
            playerUiHandler.postDelayed(this, 10_000L);
        }
    };
    private boolean consumedPlayerCenterUp;
    private long pendingDpadSeekMs = -1L;
    private String settingsReturnScreen = "home";
    private boolean connecting;
    private boolean wideLayout;
    private boolean editingAccount;
    private boolean initialPrayerSetup;
    private String prayerReturnScreen = "settings";
    private boolean exactAlarmSettingsOpened;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        vault = new CredentialVault(this);
        appPrefs = getSharedPreferences("iroottv", MODE_PRIVATE);
        if (!appPrefs.getBoolean("playback_resume_removed_v1", false)) {
            android.content.SharedPreferences.Editor cleanup = appPrefs.edit();
            for (String key : appPrefs.getAll().keySet()) {
                if (key.startsWith("playback_position_")) cleanup.remove(key);
            }
            cleanup.putBoolean("playback_resume_removed_v1", true).apply();
        }
        if (appPrefs.getBoolean("prayer_alerts_enabled", false)) preloadMosqueImages();
        wideLayout = getResources().getConfiguration().screenWidthDp >= 850;
        DefaultHttpDataSource.Factory httpDataSourceFactory = new DefaultHttpDataSource.Factory()
                .setAllowCrossProtocolRedirects(true)
                .setConnectTimeoutMs(15_000)
                .setReadTimeoutMs(30_000);
        DefaultDataSource.Factory dataSourceFactory = new DefaultDataSource.Factory(this, httpDataSourceFactory);
        DefaultMediaSourceFactory mediaSourceFactory = new DefaultMediaSourceFactory(dataSourceFactory)
                .setLoadErrorHandlingPolicy(new DefaultLoadErrorHandlingPolicy(8));
        player = new ExoPlayer.Builder(this).setMediaSourceFactory(mediaSourceFactory).build();
        playerView = new PlayerView(this);
        playerView.setPlayer(player);
        playerView.setUseController(false);
        playerView.setFocusable(true);
        playerView.setBackgroundColor(Color.BLACK);
        player.addListener(new Player.Listener() {
            @Override public void onIsPlayingChanged(boolean isPlaying) {
                if (isPlaying) {
                    playbackStartedElapsedMs = android.os.SystemClock.elapsedRealtime();
                    playerUiHandler.removeCallbacks(savePlaybackPositionTask);
                    if (!currentPlaybackPositionKey.isEmpty())
                        playerUiHandler.postDelayed(savePlaybackPositionTask, 10_000L);
                } else {
                    playerUiHandler.removeCallbacks(savePlaybackPositionTask);
                    saveCurrentPlaybackPosition();
                }
                updatePlayPauseButton();
            }
            @Override public void onPlaybackStateChanged(int playbackState) {
                if (playbackState == Player.STATE_READY) applyPendingResumePosition();
                else if (playbackState == Player.STATE_ENDED) clearSavedPlaybackPosition();
                updatePlayPauseButton();
            }
            @Override public void onPlayerError(PlaybackException error) {
                runOnUiThread(() -> handlePlaybackError(error));
            }
        });

        JSONObject saved = vault.load();
        if (saved != null) {
            showLoading("جارٍ تجهيز مكتبتك…");
            connect(saved.optString("server"), saved.optString("username"), saved.optString("password"), false, null, null);
        } else showLogin(null);
    }

    private void showLoading(String message) {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER);
        page.setBackgroundColor(BG);
        ImageView logo = logo(110);
        page.addView(logo, new LinearLayout.LayoutParams(dp(130), dp(130)));
        TextView title = text("i-root tv", 32, Color.WHITE, true);
        title.setGravity(Gravity.CENTER);
        page.addView(title, new LinearLayout.LayoutParams(-1, dp(50)));
        TextView msg = text(message, 16, MUTED, false);
        msg.setGravity(Gravity.CENTER);
        page.addView(msg, new LinearLayout.LayoutParams(-1, dp(42)));
        setContentView(page);
        currentScreen = "loading";
    }

    // LOGIN -----------------------------------------------------------------
    private void showLogin(JSONObject previous) {
        ViewGroup oldPlayerParent = (ViewGroup) playerView.getParent();
        if (oldPlayerParent != null) oldPlayerParent.removeView(playerView);
        currentScreen = "login";

        FrameLayout canvas = new FrameLayout(this);
        canvas.setBackgroundColor(BG);
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        canvas.addView(scroll, new FrameLayout.LayoutParams(-1, -1));
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER);
        page.setPadding(dp(24), dp(24), dp(24), dp(24));
        scroll.addView(page, new ScrollView.LayoutParams(-1, -1));

        LinearLayout brand = new LinearLayout(this);
        brand.setGravity(Gravity.CENTER);
        brand.setOrientation(LinearLayout.HORIZONTAL);
        ImageView mark = logo(72);
        brand.addView(mark, new LinearLayout.LayoutParams(dp(76), dp(76)));
        TextView wordmark = brandText(32);
        LinearLayout.LayoutParams wp = new LinearLayout.LayoutParams(-2, dp(70));
        wp.leftMargin = dp(10); brand.addView(wordmark, wp);
        page.addView(brand);
        TextView tagline = text("كل ما تحب… في مكان واحد", 15, MUTED, false);
        tagline.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-1, dp(36));
        tp.bottomMargin = dp(16); page.addView(tagline, tp);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(22), dp(22), dp(22), dp(22));
        card.setBackground(rounded(PANEL, 22));
        int maxWidth = wideLayout ? dp(590) : Math.min(dp(590), getResources().getDisplayMetrics().widthPixels - dp(32));
        page.addView(card, new LinearLayout.LayoutParams(maxWidth, -2));
        TextView heading = text(editingAccount ? "تعديل بيانات الحساب" : "إضافة اشتراك", 24, Color.WHITE, true);
        card.addView(heading);
        if (editingAccount) {
            Button back = actionButton("رجوع إلى الإعدادات", TILE);
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, dp(46));
            bp.topMargin = dp(8); card.addView(back, bp);
            back.setOnClickListener(v -> cancelAccountEdit());
        }
        TextView subtitle = text("استخدم بيانات الدخول التي أرسلها لك مزود الخدمة", 14, MUTED, false);
        LinearLayout.LayoutParams subp = new LinearLayout.LayoutParams(-1, dp(40));
        subp.bottomMargin = dp(8); card.addView(subtitle, subp);

        String oldServer = "http://2mtv.co:8080", oldUser = "", oldPass = "";
        JSONObject stored = previous != null ? previous : vault.load();
        if (stored != null) {
            oldServer = stored.optString("server", oldServer);
            oldUser = stored.optString("username", "");
            oldPass = stored.optString("password", "");
        }
        EditText server = field("رابط السيرفر", oldServer, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        EditText username = field("اسم المستخدم", oldUser, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
        EditText password = field("كلمة المرور", oldPass, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        server.setId(View.generateViewId()); username.setId(View.generateViewId());
        password.setId(View.generateViewId());
        server.setNextFocusDownId(username.getId()); server.setNextFocusForwardId(username.getId());
        username.setNextFocusUpId(server.getId()); username.setNextFocusDownId(password.getId());
        username.setNextFocusForwardId(password.getId());
        password.setNextFocusUpId(username.getId());
        card.addView(server); gap(card, 10); card.addView(username); gap(card, 10); card.addView(password);

        CheckBox showPassword = new CheckBox(this);
        showPassword.setId(View.generateViewId());
        showPassword.setText("إظهار كلمة المرور"); showPassword.setTextColor(MUTED);
        showPassword.setButtonTintList(ColorStateList.valueOf(MINT));
        LinearLayout.LayoutParams cbp = new LinearLayout.LayoutParams(-2, dp(48));
        cbp.topMargin = dp(3); card.addView(showPassword, cbp);
        password.setNextFocusDownId(showPassword.getId());
        showPassword.setOnFocusChangeListener((v, focused) -> showPassword.setBackground(focused ? outlined(PANEL, MINT, 2) : null));
        showPassword.setOnCheckedChangeListener((button, checked) -> {
            int cursor = password.getSelectionStart();
            password.setInputType(InputType.TYPE_CLASS_TEXT | (checked ? InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD : InputType.TYPE_TEXT_VARIATION_PASSWORD));
            password.setSelection(Math.max(0, Math.min(cursor, password.length())));
        });
        TextView status = text("بيانات الدخول تُحفظ مشفرة على هذا الجهاز", 12, MUTED, false);
        LinearLayout.LayoutParams stp = new LinearLayout.LayoutParams(-1, dp(34));
        stp.topMargin = dp(3); card.addView(status, stp);
        server.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.toString().trim().startsWith("http://")) {
                    status.setText("تنبيه: اتصال HTTP غير مشفر بين الجهاز والسيرفر؛ استخدم شبكة موثوقة.");
                    status.setTextColor(0xFFFFC46B);
                } else {
                    status.setText("بيانات الدخول تُحفظ مشفرة على هذا الجهاز");
                    status.setTextColor(MUTED);
                }
            }
            @Override public void afterTextChanged(Editable e) { }
        });
        String loginLabel = editingAccount ? "حفظ البيانات والاتصال" : "اتصال وتحميل المحتوى";
        Button login = actionButton(loginLabel, MINT);
        login.setId(View.generateViewId());
        card.addView(login, new LinearLayout.LayoutParams(-1, dp(56)));
        showPassword.setNextFocusDownId(login.getId());
        password.setNextFocusDownId(login.getId()); password.setNextFocusForwardId(login.getId());
        password.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE);
        username.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_NEXT);
        server.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_NEXT);
        server.setOnEditorActionListener((v, actionId, event) -> { username.requestFocus(); return true; });
        username.setOnEditorActionListener((v, actionId, event) -> { password.requestFocus(); return true; });
        password.setOnEditorActionListener((v, actionId, event) -> { login.performClick(); return true; });
        View.OnKeyListener downFocus = (v, keyCode, event) -> {
            if (event.getAction() == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
                View next = v.focusSearch(View.FOCUS_DOWN);
                if (next != null) { next.requestFocus(); return true; }
            }
            if (event.getAction() == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_DPAD_UP) {
                View next = v.focusSearch(View.FOCUS_UP);
                if (next != null) { next.requestFocus(); return true; }
            }
            return false;
        };
        server.setOnKeyListener(downFocus); username.setOnKeyListener(downFocus); password.setOnKeyListener(downFocus);
        login.setOnClickListener(v -> {
            String s = server.getText().toString().trim();
            String u = username.getText().toString().trim();
            String p = password.getText().toString();
            if (!(s.startsWith("http://") || s.startsWith("https://")) || u.isEmpty() || p.isEmpty()) {
                status.setText("أكمل رابط السيرفر واسم المستخدم وكلمة المرور");
                status.setTextColor(0xFFFF9C93); return;
            }
            connect(s, u, p, true, login, status);
        });
        setContentView(canvas);
        if (wideLayout) server.requestFocus(); else login.requestFocus();
    }

    private void connect(String server, String username, String password, boolean save, Button button, TextView status) {
        if (connecting) return;
        connecting = true;
        if (button != null) { button.setEnabled(false); button.setText("جارٍ الاتصال…"); }
        if (status != null) { status.setText("نتحقق من الحساب ونحمّل التصنيفات…"); status.setTextColor(MUTED); }
        io.execute(() -> {
            try {
                XtreamClient newClient = new XtreamClient(server, username, password, appPrefs.getString("live_format", "ts"));
                JSONObject account = newClient.authenticate();
                MediaCatalog newCatalog = newClient.loadCatalog();
                if (save) vault.save(server, username, password);
                runOnUiThread(() -> {
                    connecting = false; client = newClient; catalog = newCatalog;
                    if (save) editingAccount = false;
                    if (!appPrefs.getBoolean("prayer_setup_complete", false)) {
                        initialPrayerSetup = true;
                        showPrayerSettings(true);
                    } else {
                        if (appPrefs.getBoolean("prayer_alerts_enabled", false)) syncPrayerTimes(false);
                        showHome(account);
                    }
                });
            } catch (Exception error) {
                runOnUiThread(() -> {
                    connecting = false;
                    if (button != null) { button.setEnabled(true); button.setText(editingAccount ? "حفظ البيانات والاتصال" : "اتصال وتحميل المحتوى"); }
                    if (status != null) {
                        status.setText(error.getMessage() == null ? "تعذر الاتصال بالخادم" : error.getMessage());
                        status.setTextColor(0xFFFF9C93);
                    } else showLogin(vault.load());
                });
            }
        });
    }

    // HOME ------------------------------------------------------------------
    private void showHome(JSONObject account) {
        currentScreen = "home";
        ViewGroup parent = (ViewGroup) playerView.getParent();
        if (parent != null) parent.removeView(playerView);
        appRoot = new LinearLayout(this);
        appRoot.setOrientation(LinearLayout.VERTICAL);
        appRoot.setPadding(dp(34), dp(20), dp(34), dp(20));
        appRoot.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF1B0F3A, BG, 0xFF321053}));

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        ImageView mark = logo(58);
        top.addView(mark, new LinearLayout.LayoutParams(dp(62), dp(62)));
        TextView word = brandText(27);
        LinearLayout.LayoutParams wordp = new LinearLayout.LayoutParams(0, dp(58), 1);
        wordp.leftMargin = dp(8); top.addView(word, wordp);
        String accountName = "اشتراكك";
        JSONObject info = account == null ? null : account.optJSONObject("user_info");
        if (info != null) accountName = info.optString("username", accountName);
        TextView user = text("●  " + accountName, 14, MUTED, false);
        top.addView(user, new LinearLayout.LayoutParams(-2, dp(50)));
        Button settings = iconButton("⚙", "الإعدادات");
        settings.setId(View.generateViewId());
        LinearLayout.LayoutParams setp = new LinearLayout.LayoutParams(dp(62), dp(54));
        setp.leftMargin = dp(12); top.addView(settings, setp);
        settings.setOnClickListener(v -> showSettings());
        appRoot.addView(top);

        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams herop = new LinearLayout.LayoutParams(-1, 0, 1);
        herop.topMargin = dp(20); appRoot.addView(hero, herop);
        TextView welcome = text("مساء الخير", 15, MINT, true);
        hero.addView(welcome, new LinearLayout.LayoutParams(-1, dp(28)));
        TextView choose = text("ماذا تريد أن تشاهد؟", wideLayout ? 32 : 25, Color.WHITE, true);
        hero.addView(choose, new LinearLayout.LayoutParams(-1, dp(54)));

        LinearLayout tiles = new LinearLayout(this);
        tiles.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        tiles.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams tileRow = new LinearLayout.LayoutParams(-1, wideLayout ? dp(260) : dp(220));
        tileRow.topMargin = dp(12); hero.addView(tiles, tileRow);
        View seriesTile = addHomeTile(tiles, MediaCatalog.SERIES, "المسلسلات", "اكتشف الحلقات والمواسم", 0xFF8C4DE8, catalog.series.size());
        View movieTile = addHomeTile(tiles, MediaCatalog.MOVIE, "الأفلام", "اختَر فيلماً لليلتك", 0xFF6236B2, catalog.movies.size());
        View liveTile = addHomeTile(tiles, MediaCatalog.LIVE, "البث المباشر", "قنواتك في مكان واحد", 0xFFB66BEA, catalog.live.size());
        seriesTile.setNextFocusRightId(movieTile.getId()); movieTile.setNextFocusLeftId(seriesTile.getId());
        movieTile.setNextFocusRightId(liveTile.getId()); liveTile.setNextFocusLeftId(movieTile.getId());
        seriesTile.setNextFocusLeftId(seriesTile.getId()); liveTile.setNextFocusRightId(liveTile.getId());
        for (View tile : new View[]{seriesTile, movieTile, liveTile}) tile.setNextFocusUpId(settings.getId());

        LinearLayout bottom = new LinearLayout(this);
        bottom.setGravity(Gravity.CENTER_VERTICAL);
        TextView hint = text("استخدم الأسهم للتنقل واضغط OK للاختيار", 13, MUTED, false);
        bottom.addView(hint, new LinearLayout.LayoutParams(0, dp(38), 1));
        Button refresh = iconButton("⟳", "تحديث المكتبة");
        bottom.addView(refresh, new LinearLayout.LayoutParams(dp(58), dp(48)));
        refresh.setOnClickListener(v -> refreshCatalog());
        Button favorites = actionButton("المفضلة  ☆", TILE);
        favorites.setId(View.generateViewId());
        LinearLayout.LayoutParams favoriteParams = new LinearLayout.LayoutParams(-2, dp(48));
        favoriteParams.leftMargin = dp(10); bottom.addView(favorites, favoriteParams);
        favorites.setOnClickListener(v -> showContent("favorites"));
        for (View tile : new View[]{seriesTile, movieTile, liveTile}) tile.setNextFocusDownId(favorites.getId());
        appRoot.addView(bottom);
        setContentView(appRoot);
        View first = tiles.getChildAt(0);
        if (first != null) first.requestFocus();
    }

    private View addHomeTile(LinearLayout parent, String section, String title, String subtitle, int color, int count) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setPadding(dp(22), dp(18), dp(18), dp(16));
        card.setFocusable(true); card.setClickable(true);
        card.setId(View.generateViewId());
        card.setBackground(tileGradient(color, false));
        card.setElevation(dp(3));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -1, 1);
        params.setMargins(dp(8), dp(7), dp(8), dp(7));
        parent.addView(card, params);
        TileIcon icon = new TileIcon(this, section);
        LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(dp(74), dp(74));
        ip.gravity = Gravity.CENTER;
        ip.bottomMargin = dp(12); card.addView(icon, ip);
        TextView name = text(title, wideLayout ? 28 : 21, Color.WHITE, true);
        name.setGravity(Gravity.CENTER);
        card.addView(name, new LinearLayout.LayoutParams(-1, dp(48)));
        TextView sub = text(subtitle, 13, 0xFFE2E7EF, false);
        sub.setGravity(Gravity.CENTER);
        card.addView(sub, new LinearLayout.LayoutParams(-1, dp(30)));
        TextView number = text(count + " عنصر", 12, 0xFFD3DBE8, false);
        number.setGravity(Gravity.CENTER);
        card.addView(number, new LinearLayout.LayoutParams(-1, dp(24)));
        card.setOnClickListener(v -> showContent(section));
        setFocusAnimation(card, color);
        return card;
    }

    // CONTENT LIBRARY -------------------------------------------------------
    private void showContent(String section) {
        currentSection = section;
        currentScreen = "content";
        selectedCategory = "all";
        searchQuery = "";
        rebuildContent();
    }

    private void rebuildContent() {
        currentScreen = "content";
        appRoot = new LinearLayout(this);
        appRoot.setOrientation(LinearLayout.VERTICAL);
        appRoot.setPadding(dp(24), dp(16), dp(24), dp(16));
        appRoot.setBackgroundColor(BG);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        Button back = iconButton("‹", "الرئيسية");
        header.addView(back, new LinearLayout.LayoutParams(dp(58), dp(52)));
        back.setOnClickListener(v -> showHome(null));
        TextView title = text(sectionTitle(currentSection), 25, Color.WHITE, true);
        LinearLayout.LayoutParams titlep = new LinearLayout.LayoutParams(0, dp(52), 1);
        titlep.leftMargin = dp(12); header.addView(title, titlep);
        resultSummary = text("", 13, MUTED, false);
        header.addView(resultSummary, new LinearLayout.LayoutParams(-2, dp(52)));
        Button gear = iconButton("⚙", "الإعدادات");
        LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(dp(58), dp(52));
        gp.leftMargin = dp(8); header.addView(gear, gp);
        gear.setOnClickListener(v -> showSettings());
        appRoot.addView(header);

        searchInput = field("ابحث بالاسم", searchQuery, InputType.TYPE_CLASS_TEXT);
        searchInput.setId(View.generateViewId());
        LinearLayout.LayoutParams searchP = new LinearLayout.LayoutParams(-1, dp(48));
        searchP.setMargins(0, dp(8), 0, dp(10)); appRoot.addView(searchInput, searchP);

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams bodyp = new LinearLayout.LayoutParams(-1, 0, 1);
        appRoot.addView(body, bodyp);

        if (wideLayout) {
            categoryList = new ListView(this);
            categoryList.setId(View.generateViewId());
            categoryList.setDivider(new android.graphics.drawable.ColorDrawable(0xFF3A2A58));
            categoryList.setDividerHeight(dp(1)); categoryList.setSelector(categorySelector());
            categoryList.setFocusable(true); categoryList.setItemsCanFocus(false);
            categoryList.setBackground(rounded(PANEL, 18));
            LinearLayout.LayoutParams catp = new LinearLayout.LayoutParams(dp(148), -1);
            catp.rightMargin = dp(16); body.addView(categoryList, catp);
            posterGrid = makePosterGrid();
            posterGrid.setId(View.generateViewId());
            categoryList.setNextFocusRightId(posterGrid.getId());
            posterGrid.setNextFocusLeftId(categoryList.getId());
            categoryList.setNextFocusUpId(searchInput.getId());
            searchInput.setNextFocusDownId(categoryList.getId());
            body.addView(posterGrid, new LinearLayout.LayoutParams(0, -1, 1));
            configureCategoryList();
        } else {
            LinearLayout vertical = new LinearLayout(this);
            vertical.setOrientation(LinearLayout.VERTICAL);
            body.addView(vertical, new LinearLayout.LayoutParams(-1, -1));
            HorizontalScrollView hscroll = new HorizontalScrollView(this);
            hscroll.setHorizontalScrollBarEnabled(false);
            LinearLayout chips = new LinearLayout(this);
            chips.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
            chips.setPadding(0, dp(2), 0, dp(10));
            hscroll.addView(chips);
            vertical.addView(hscroll, new LinearLayout.LayoutParams(-1, dp(54)));
            addCategoryChips(chips);
            posterGrid = makePosterGrid();
            searchInput.setNextFocusDownId(chips.getChildAt(0).getId());
            for (int i = 0; i < chips.getChildCount(); i++) chips.getChildAt(i).setNextFocusDownId(posterGrid.getId());
            vertical.addView(posterGrid, new LinearLayout.LayoutParams(-1, 0, 1));
        }

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s.toString(); filterEntries();
            }
            @Override public void afterTextChanged(Editable e) { }
        });
        setContentView(appRoot);
        loadEntries();
        if (wideLayout) categoryList.requestFocus(); else posterGrid.requestFocus();
    }

    private GridView makePosterGrid() {
        GridView grid = new GridView(this);
        grid.setNumColumns(wideLayout ? 5 : 2);
        grid.setColumnWidth(dp(wideLayout ? 150 : 132));
        grid.setHorizontalSpacing(dp(12)); grid.setVerticalSpacing(dp(14));
        grid.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);
        grid.setSelector(android.R.color.transparent);
        grid.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        grid.setFocusable(true); grid.setFocusableInTouchMode(false);
        grid.setDescendantFocusability(ViewGroup.FOCUS_AFTER_DESCENDANTS);
        posterAdapter = new PosterAdapter(this);
        grid.setAdapter(posterAdapter);
        grid.setOnItemClickListener((parent, view, position, id) -> selectEntry(visibleEntries.get(position)));
        grid.setOnKeyListener((view, keyCode, event) -> {
            if (event.getAction() == KeyEvent.ACTION_UP && event.getRepeatCount() == 0
                    && (keyCode == KeyEvent.KEYCODE_DPAD_CENTER
                    || keyCode == KeyEvent.KEYCODE_ENTER
                    || keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER)) {
                int selected = focusedPosterPosition(grid);
                if (selected >= 0 && selected < visibleEntries.size()) {
                    selectEntry(visibleEntries.get(selected));
                    return true;
                }
            }
            return false;
        });
        grid.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (view != null) view.setSelected(true);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });
        return grid;
    }

    private void configureCategoryList() {
        List<String> names = new ArrayList<>();
        categoryOptionIds.clear();
        names.add("Recent"); categoryOptionIds.add(CATEGORY_RECENT);
        names.add("المفضلة"); categoryOptionIds.add(CATEGORY_FAVORITES);
        names.add(""); categoryOptionIds.add(CATEGORY_DIVIDER);
        names.add("كل التصنيفات");
        categoryOptionIds.add("all");
        for (MediaCatalog.Category c : categoriesForSection()) { names.add(c.name); categoryOptionIds.add(c.id); }
        categoryAdapter = new CategoryAdapter(this, names, categoryOptionIds);
        categoryList.setAdapter(categoryAdapter);
        categoryList.setOnItemClickListener((parent, view, position, id) -> {
            if (position < 0 || position >= categoryOptionIds.size()
                    || CATEGORY_DIVIDER.equals(categoryOptionIds.get(position))) return;
            selectedCategory = categoryOptionIds.get(position);
            filterEntries();
        });
        int selected = Math.max(0, categoryOptionIds.indexOf(selectedCategory));
        categoryList.setSelection(selected);
    }

    private void addCategoryChips(LinearLayout chips) {
        chips.addView(smallChip("Recent", CATEGORY_RECENT));
        chips.addView(smallChip("المفضلة", CATEGORY_FAVORITES));
        Button all = smallChip("الكل", "all"); chips.addView(all);
        for (MediaCatalog.Category c : categoriesForSection()) chips.addView(smallChip(c.name, c.id));
    }

    private Button smallChip(String label, String id) {
        Button b = actionButton(label, "all".equals(id) ? MINT : TILE);
        b.setId(View.generateViewId());
        b.setTextSize(13);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, dp(42));
        p.setMargins(0, 0, dp(8), 0); b.setLayoutParams(p);
        b.setOnClickListener(v -> { selectedCategory = id; filterEntries(); });
        return b;
    }

    private void loadEntries() {
        allSectionEntries.clear();
        if ("favorites".equals(currentSection)) {
            Set<String> favorites = appPrefs.getStringSet("favorites", new HashSet<>());
            addFavorites(catalog.live, favorites); addFavorites(catalog.movies, favorites); addFavorites(catalog.series, favorites);
        } else if (MediaCatalog.LIVE.equals(currentSection)) allSectionEntries.addAll(catalog.live);
        else if (MediaCatalog.MOVIE.equals(currentSection)) allSectionEntries.addAll(catalog.movies);
        else allSectionEntries.addAll(catalog.series);
        filterEntries();
    }

    private void addFavorites(List<MediaCatalog.Entry> source, Set<String> favorites) {
        for (MediaCatalog.Entry e : source) if (favorites.contains(favoriteKey(e))) allSectionEntries.add(e);
    }

    private void filterEntries() {
        if (catalog == null) return;
        visibleEntries.clear();
        String query = searchQuery == null ? "" : searchQuery.trim().toLowerCase();
        List<MediaCatalog.Entry> source = CATEGORY_RECENT.equals(selectedCategory)
                ? recentEntriesInCurrentSection() : allSectionEntries;
        for (MediaCatalog.Entry e : source) {
            if (CATEGORY_FAVORITES.equals(selectedCategory) && !isFavorite(e)) continue;
            if (!CATEGORY_RECENT.equals(selectedCategory) && !CATEGORY_FAVORITES.equals(selectedCategory)
                    && !"all".equals(selectedCategory) && !selectedCategory.equals(e.categoryId)) continue;
            if (!query.isEmpty() && !e.name.toLowerCase().contains(query)) continue;
            visibleEntries.add(e);
        }
        if (posterAdapter != null) {
            posterAdapter.notifyDataSetChanged();
            if (posterGrid != null) posterGrid.post(() -> {
                posterGrid.setSelection(0);
                posterGrid.smoothScrollToPosition(0);
            });
        }
        if (categoryAdapter != null) categoryAdapter.notifyDataSetChanged();
        if (resultSummary != null) resultSummary.setText(visibleEntries.size() + " عنصر");
    }

    private List<String> recentKeys() {
        String saved = appPrefs.getString("recent_items", "");
        List<String> result = new ArrayList<>();
        if (saved.isEmpty()) return result;
        for (String key : saved.split("\\n")) if (!key.trim().isEmpty() && !result.contains(key)) result.add(key);
        return result;
    }

    private List<MediaCatalog.Entry> recentEntriesInCurrentSection() {
        List<MediaCatalog.Entry> result = new ArrayList<>();
        for (String key : recentKeys()) {
            for (MediaCatalog.Entry entry : allSectionEntries) {
                if (favoriteKey(entry).equals(key)) { result.add(entry); break; }
            }
        }
        return result;
    }

    private void recordRecent(MediaCatalog.Entry entry) {
        String key = favoriteKey(entry);
        List<String> keys = recentKeys();
        keys.remove(key); keys.add(0, key);
        while (keys.size() > 40) keys.remove(keys.size() - 1);
        StringBuilder saved = new StringBuilder();
        for (String item : keys) { if (saved.length() > 0) saved.append('\n'); saved.append(item); }
        appPrefs.edit().putString("recent_items", saved.toString()).apply();
    }

    private List<MediaCatalog.Category> categoriesForSection() {
        if (catalog == null) return new ArrayList<>();
        if (MediaCatalog.LIVE.equals(currentSection)) return catalog.liveCategories;
        if (MediaCatalog.MOVIE.equals(currentSection)) return catalog.movieCategories;
        if (MediaCatalog.SERIES.equals(currentSection)) return catalog.seriesCategories;
        return new ArrayList<>();
    }

    private void selectEntry(MediaCatalog.Entry entry) {
        if (MediaCatalog.LIVE.equals(entry.kind)) {
            activeEpisodes.clear(); activeEpisodeIndex = -1; activeSeriesTitle = "";
                if (play(client.playbackUrl(entry), entry.name, "")) recordRecent(entry);
        } else loadMediaDetails(entry);
    }

    private void loadMediaDetails(MediaCatalog.Entry entry) {
        showLoading("جارٍ تحميل تفاصيل " + entry.name);
        io.execute(() -> {
            try {
                MediaCatalog.Details details = client.mediaDetails(entry);
                runOnUiThread(() -> {
                    detailEntry = entry;
                    detailData = details;
                    selectedDetailSeason = "all";
                    activeEpisodes.clear(); activeEpisodeIndex = -1; activeSeriesTitle = entry.name;
                    if (MediaCatalog.SERIES.equals(entry.kind)) {
                        activeEpisodes.addAll(details.episodes);
                        String savedEpisode = appPrefs.getString(lastEpisodeKey(entry), "");
                        for (int i = 0; i < activeEpisodes.size(); i++) {
                            if (activeEpisodes.get(i).id.equals(savedEpisode)) { activeEpisodeIndex = i; break; }
                        }
                    }
                    showMediaDetails(entry, details);
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (MediaCatalog.MOVIE.equals(entry.kind)) {
                        detailEntry = entry;
                        detailData = new MediaCatalog.Details();
                        selectedDetailSeason = "all";
                        showMediaDetails(entry, detailData);
                        toast("تعذر تحميل بعض معلومات الفيلم؛ يمكنك تشغيله من هنا");
                    } else {
                        rebuildContent(); toast("تعذر تحميل تفاصيل المسلسل والحلقات");
                    }
                });
            }
        });
    }

    private String lastEpisodeKey(MediaCatalog.Entry entry) { return "last_episode_" + entry.id; }

    private void showMediaDetails(MediaCatalog.Entry entry, MediaCatalog.Details details) {
        currentScreen = "details";
        appRoot = new LinearLayout(this);
        appRoot.setOrientation(LinearLayout.VERTICAL);
        appRoot.setPadding(0, 0, 0, 0);
        appRoot.setBackgroundColor(BG);
        detailScroll = new ScrollView(this);
        detailScroll.setFillViewport(true);
        detailScroll.setVerticalScrollBarEnabled(true);
        appRoot.addView(detailScroll, new LinearLayout.LayoutParams(-1, -1));
        detailPage = new LinearLayout(this);
        detailPage.setOrientation(LinearLayout.VERTICAL);
        detailPage.setPadding(dp(24), dp(12), dp(24), dp(18));
        detailScroll.addView(detailPage, new ScrollView.LayoutParams(-1, -2));
        detailScroll.setOnScrollChangeListener((View view, int x, int y, int oldX, int oldY) -> loadVisibleEpisodeImages(y));
        loadedEpisodeImages.clear();

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        Button back = iconButton("‹", "العودة للقائمة");
        header.addView(back, new LinearLayout.LayoutParams(dp(58), dp(48)));
        back.setOnClickListener(v -> rebuildContent());
        TextView heading = text(entry.name, wideLayout ? 23 : 19, Color.WHITE, true);
        heading.setMaxLines(1); heading.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams headingParams = new LinearLayout.LayoutParams(0, dp(48), 1);
        headingParams.leftMargin = dp(12); header.addView(heading, headingParams);
        detailPage.addView(header);

        LinearLayout summary = new LinearLayout(this);
        summary.setOrientation(LinearLayout.HORIZONTAL);
        summary.setGravity(Gravity.CENTER_VERTICAL);
        summary.setPadding(dp(10), dp(8), dp(10), dp(8));
        summary.setBackground(rounded(PANEL, 16));
        int posterWidth = wideLayout ? dp(126) : dp(96);
        int posterHeight = wideLayout ? dp(160) : dp(132);
        FrameLayout poster = new FrameLayout(this);
        poster.setBackground(tileGradient(posterColor(entry), true));
        ImageView artwork = new ImageView(this);
        artwork.setScaleType(ImageView.ScaleType.CENTER_CROP);
        poster.addView(artwork, new FrameLayout.LayoutParams(-1, -1));
        TextView placeholder = text(MediaCatalog.SERIES.equals(entry.kind) ? "▣" : "▶", 38, Color.WHITE, true);
        placeholder.setGravity(Gravity.CENTER);
        placeholder.setBackground(tileGradient(posterColor(entry), true));
        poster.addView(placeholder, new FrameLayout.LayoutParams(-1, -1));
        String artworkUrl = details.cover == null || details.cover.isEmpty() ? entry.icon : details.cover;
        if (appPrefs.getBoolean("previews", true) && artworkUrl != null && !artworkUrl.isEmpty())
            loadPoster(artwork, placeholder, artworkUrl);
        LinearLayout.LayoutParams posterParams = new LinearLayout.LayoutParams(posterWidth, posterHeight);
        posterParams.rightMargin = dp(14); summary.addView(poster, posterParams);

        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        info.setGravity(Gravity.CENTER_VERTICAL);
        summary.addView(info, new LinearLayout.LayoutParams(0, -1, 1));
        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView name = text(entry.name, wideLayout ? 20 : 16, Color.WHITE, true);
        name.setMaxLines(2); name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        titleRow.addView(name, new LinearLayout.LayoutParams(0, dp(46), 1));
        Button favorite = iconButton(isFavorite(entry) ? "★" : "☆", "إضافة إلى المفضلة");
        favorite.setTextColor(isFavorite(entry) ? MINT : Color.WHITE);
        favorite.setFocusableInTouchMode(false);
        titleRow.addView(favorite, new LinearLayout.LayoutParams(dp(52), dp(46)));
        favorite.setOnClickListener(v -> toggleFavorite(entry, favorite));
        info.addView(titleRow);
        String metadata = metadataLine(details);
        TextView meta = text(metadata, wideLayout ? 13 : 11, MUTED, false);
        meta.setMaxLines(wideLayout ? 2 : 1); meta.setEllipsize(android.text.TextUtils.TruncateAt.END);
        info.addView(meta, new LinearLayout.LayoutParams(-1, dp(30)));
        TextView plot = text(details.plot == null || details.plot.isEmpty() ? "لا تتوفر نبذة عن هذا العمل." : details.plot,
                wideLayout ? 13 : 11, 0xFFE3DDF0, false);
        plot.setGravity(Gravity.TOP | Gravity.RIGHT);
        plot.setMaxLines(wideLayout ? 3 : 2); plot.setEllipsize(android.text.TextUtils.TruncateAt.END);
        info.addView(plot, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout.LayoutParams summaryParams = new LinearLayout.LayoutParams(-1, wideLayout ? dp(184) : dp(150));
        summaryParams.topMargin = dp(8); detailPage.addView(summary, summaryParams);

        if (MediaCatalog.SERIES.equals(entry.kind)) {
            addSeriesActions(entry, details);
            detailEpisodesHeading = text("الحلقات  •  " + filteredDetailEpisodes().size() + " حلقة", 17, Color.WHITE, true);
            detailEpisodesHeading.setPadding(dp(8), dp(12), dp(8), dp(8));
            detailPage.addView(detailEpisodesHeading, new LinearLayout.LayoutParams(-1, dp(48)));
            detailEpisodeContainer = new LinearLayout(this);
            detailEpisodeContainer.setOrientation(LinearLayout.VERTICAL);
            detailEpisodeContainer.setPadding(dp(5), dp(5), dp(5), dp(5));
            detailEpisodeContainer.setBackground(rounded(PANEL, 14));
            detailPage.addView(detailEpisodeContainer, new LinearLayout.LayoutParams(-1, -2));
            renderDetailEpisodes();
            if (details.episodes.isEmpty()) toast("لا توجد حلقات متاحة لهذا المسلسل");
        } else {
            Button playMovie = actionButton("▶   تشغيل الفيلم", MINT);
            LinearLayout.LayoutParams playParams = new LinearLayout.LayoutParams(-1, dp(56));
            playParams.topMargin = dp(10); detailPage.addView(playMovie, playParams);
            playMovie.setOnClickListener(v -> { if (play(client.playbackUrl(entry), entry.name, "movie:" + entry.id)) recordRecent(entry); });
            playMovie.requestFocus();
        }
        setContentView(appRoot);
        if (MediaCatalog.SERIES.equals(entry.kind)) detailResumeButton.requestFocus();
    }

    private String metadataLine(MediaCatalog.Details details) {
        List<String> parts = new ArrayList<>();
        if (details.genre != null && !details.genre.isEmpty()) parts.add(details.genre);
        if (details.releaseDate != null && !details.releaseDate.isEmpty()) parts.add(details.releaseDate);
        if (details.rating != null && !details.rating.isEmpty()) parts.add("★ " + details.rating);
        if (details.director != null && !details.director.isEmpty()) parts.add("إخراج " + details.director);
        if (details.cast != null && !details.cast.isEmpty()) parts.add("بطولة " + details.cast);
        if (parts.isEmpty()) return detailEntry != null && MediaCatalog.SERIES.equals(detailEntry.kind) ? "مسلسل" : "فيلم";
        StringBuilder value = new StringBuilder();
        for (String part : parts) { if (value.length() > 0) value.append("  •  "); value.append(part); }
        return value.toString();
    }

    private void addSeriesActions(MediaCatalog.Entry entry, MediaCatalog.Details details) {
        LinearLayout actions = new LinearLayout(this);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        actions.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        actions.setPadding(0, dp(8), 0, dp(6));
        detailResumeButton = actionButton(resumeEpisodeLabel(), MINT);
        detailSeasonButton = actionButton(seasonLabel() + "  ▾", TILE);
        detailEpisodesButton = actionButton("الحلقات  (" + details.episodes.size() + ")", TILE);
        detailResumeButton.setId(View.generateViewId());
        detailSeasonButton.setId(View.generateViewId());
        detailEpisodesButton.setId(View.generateViewId());
        Button[] buttons = {detailResumeButton, detailSeasonButton, detailEpisodesButton};
        for (Button button : buttons) {
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(48), 1);
            p.setMargins(dp(4), 0, dp(4), 0); actions.addView(button, p);
        }
        detailPage.addView(actions, new LinearLayout.LayoutParams(-1, dp(62)));
        detailResumeButton.setOnClickListener(v -> {
            int index = activeEpisodeIndex >= 0 ? activeEpisodeIndex : 0;
            if (!activeEpisodes.isEmpty()) playEpisodeAt(index);
        });
        detailSeasonButton.setOnClickListener(v -> chooseSeason(detailSeasonButton));
        detailEpisodesButton.setOnClickListener(v -> {
            if (detailEpisodeContainer != null && detailEpisodeContainer.getChildCount() > 0) {
                View first = detailEpisodeContainer.getChildAt(0);
                detailScroll.smoothScrollTo(0, detailEpisodeContainer.getTop());
                first.requestFocus();
            }
        });
        detailResumeButton.setNextFocusDownId(detailSeasonButton.getId());
        detailSeasonButton.setNextFocusDownId(detailEpisodesButton.getId());
        detailEpisodesButton.setNextFocusUpId(detailSeasonButton.getId());
    }

    private String resumeEpisodeLabel() {
        if (activeEpisodeIndex >= 0 && activeEpisodeIndex < activeEpisodes.size()) {
            MediaCatalog.Episode episode = activeEpisodes.get(activeEpisodeIndex);
            return "▶ استكمال: " + episode.name;
        }
        return "▶ ابدأ الحلقة الأولى";
    }

    private String seasonLabel() { return "all".equals(selectedDetailSeason) ? "كل المواسم" : "الموسم " + selectedDetailSeason; }

    private List<MediaCatalog.Episode> filteredDetailEpisodes() {
        List<MediaCatalog.Episode> result = new ArrayList<>();
        if (detailData == null) return result;
        for (MediaCatalog.Episode episode : detailData.episodes)
            if ("all".equals(selectedDetailSeason) || selectedDetailSeason.equals(episode.season)) result.add(episode);
        return result;
    }

    private void chooseSeason(Button seasonButton) {
        if (detailData == null) return;
        List<String> seasons = new ArrayList<>();
        seasons.add("all");
        for (MediaCatalog.Episode episode : detailData.episodes)
            if (!seasons.contains(episode.season)) seasons.add(episode.season);
        Collections.sort(seasons, (a, b) -> {
            if ("all".equals(a)) return -1; if ("all".equals(b)) return 1;
            return Integer.compare(parseSeasonNumber(a), parseSeasonNumber(b));
        });
        String[] labels = new String[seasons.size()];
        for (int i = 0; i < seasons.size(); i++) labels[i] = "all".equals(seasons.get(i)) ? "كل المواسم" : "الموسم " + seasons.get(i);
        int checked = Math.max(0, seasons.indexOf(selectedDetailSeason));
        new AlertDialog.Builder(this).setTitle("اختيار الموسم")
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    selectedDetailSeason = seasons.get(which);
                    seasonButton.setText(seasonLabel() + "  ▾");
                    renderDetailEpisodes();
                    if (detailEpisodesHeading != null && detailScroll != null)
                        detailScroll.smoothScrollTo(0, detailEpisodesHeading.getTop());
                    dialog.dismiss();
                }).setNegativeButton("إلغاء", null).show();
    }

    private int parseSeasonNumber(String value) {
        try { return Integer.parseInt(value.replaceAll("[^0-9]", "")); }
        catch (Exception ignored) { return 0; }
    }

    private void playSelectedEpisode(MediaCatalog.Episode episode) {
        int index = activeEpisodes.indexOf(episode);
        if (index >= 0) playEpisodeAt(index);
    }

    private static final class EpisodeRowHolder {
        final MediaCatalog.Episode episode;
        final ImageView image;
        final TextView fallback;
        EpisodeRowHolder(MediaCatalog.Episode episode, ImageView image, TextView fallback) {
            this.episode = episode; this.image = image; this.fallback = fallback;
        }
    }

    private void renderDetailEpisodes() {
        if (detailEpisodeContainer == null || detailData == null) return;
        detailEpisodeContainer.removeAllViews();
        List<MediaCatalog.Episode> episodes = filteredDetailEpisodes();
        if (detailEpisodesHeading != null)
            detailEpisodesHeading.setText("الحلقات  •  " + episodes.size() + " حلقة");
        View previous = null;
        for (MediaCatalog.Episode episode : episodes) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(12), dp(8), dp(12), dp(8));
            row.setFocusable(true); row.setClickable(true);
            row.setId(View.generateViewId());
            row.setBackground(posterCardSelector());

            FrameLayout preview = new FrameLayout(this);
            preview.setBackground(tileGradient(posterColor(detailEntry), true));
            int previewWidth = wideLayout ? dp(136) : dp(98);
            int previewHeight = wideLayout ? dp(78) : dp(60);
            ImageView image = new ImageView(this);
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            preview.addView(image, new FrameLayout.LayoutParams(-1, -1));
            TextView fallback = text("▶", 24, Color.WHITE, true);
            fallback.setGravity(Gravity.CENTER);
            fallback.setBackground(tileGradient(posterColor(detailEntry), true));
            preview.addView(fallback, new FrameLayout.LayoutParams(-1, -1));
            LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(previewWidth, previewHeight);
            previewParams.leftMargin = dp(14); row.addView(preview, previewParams);

            LinearLayout labels = new LinearLayout(this);
            labels.setOrientation(LinearLayout.VERTICAL);
            TextView episodeNumber = text(String.format(Locale.ROOT, "S%02dE%02d", parseSeasonNumber(episode.season), episode.episodeNumber),
                    wideLayout ? 14 : 12, MINT, true);
            labels.addView(episodeNumber, new LinearLayout.LayoutParams(-1, dp(24)));
            TextView title = text(episode.name, wideLayout ? 17 : 14, Color.WHITE, true);
            title.setMaxLines(1); title.setEllipsize(android.text.TextUtils.TruncateAt.END);
            labels.addView(title, new LinearLayout.LayoutParams(-1, dp(30)));
            String duration = episode.duration == null || episode.duration.isEmpty() ? "المدة غير متاحة" : "المدة: " + episode.duration;
            TextView meta = text(duration, wideLayout ? 12 : 11, MUTED, false);
            labels.addView(meta, new LinearLayout.LayoutParams(-1, dp(22)));
            row.addView(labels, new LinearLayout.LayoutParams(0, -2, 1));
            TextView playIcon = text("▶", 22, MINT, true); playIcon.setGravity(Gravity.CENTER);
            row.addView(playIcon, new LinearLayout.LayoutParams(dp(44), dp(48)));
            row.setOnClickListener(v -> playSelectedEpisode(episode));
            row.setOnKeyListener((view, key, event) -> {
                if (event.getAction() == KeyEvent.ACTION_UP && event.getRepeatCount() == 0
                        && (key == KeyEvent.KEYCODE_DPAD_CENTER || key == KeyEvent.KEYCODE_ENTER
                        || key == KeyEvent.KEYCODE_NUMPAD_ENTER)) { view.performClick(); return true; }
                return false;
            });
            row.setOnFocusChangeListener((view, focused) -> {
                row.setBackground(focused ? outlined(TILE, Color.WHITE, 2) : rounded(TILE, 12));
                row.animate().scaleX(focused ? 1.012f : 1f).scaleY(focused ? 1.012f : 1f).setDuration(100).start();
            });
            if (previous == null) row.setNextFocusUpId(detailEpisodesButton.getId());
            else { row.setNextFocusUpId(previous.getId()); previous.setNextFocusDownId(row.getId()); }
            row.setNextFocusDownId(row.getId());
            row.setTag(new EpisodeRowHolder(episode, image, fallback));
            detailEpisodeContainer.addView(row, new LinearLayout.LayoutParams(-1, dp(98)));
            previous = row;
        }
        if (previous != null) {
            previous.setNextFocusDownId(previous.getId());
            detailEpisodesButton.setNextFocusDownId(detailEpisodeContainer.getChildAt(0).getId());
            detailSeasonButton.setNextFocusDownId(detailEpisodeContainer.getChildAt(0).getId());
            detailResumeButton.setNextFocusDownId(detailEpisodeContainer.getChildAt(0).getId());
        }
        detailEpisodeContainer.post(() -> loadVisibleEpisodeImages(detailScroll == null ? 0 : detailScroll.getScrollY()));
    }

    private void loadVisibleEpisodeImages(int scrollY) {
        if (detailScroll == null || detailEpisodeContainer == null || !appPrefs.getBoolean("previews", true)) return;
        int topVisible = scrollY - dp(160);
        int bottomVisible = scrollY + detailScroll.getHeight() + dp(280);
        for (int i = 0; i < detailEpisodeContainer.getChildCount(); i++) {
            View row = detailEpisodeContainer.getChildAt(i);
            int top = detailEpisodeContainer.getTop() + row.getTop();
            if (top + row.getHeight() < topVisible || top > bottomVisible) continue;
            Object tag = row.getTag();
            if (!(tag instanceof EpisodeRowHolder)) continue;
            EpisodeRowHolder holder = (EpisodeRowHolder) tag;
            if (holder.episode.icon == null || holder.episode.icon.isEmpty() || !loadedEpisodeImages.add(holder.episode.id)) continue;
            loadPoster(holder.image, holder.fallback, holder.episode.icon);
        }
    }

    // PRAYER TIMES ----------------------------------------------------------
    private TextView prayerTimesSummary;
    private TextView prayerAudioSummary;
    private TextView adhanImagesSummary;
    private boolean adhanSettingsWasInitial;

    private void showPrayerSettings(boolean initial) {
        if (!initial && !"prayerSettings".equals(currentScreen)) prayerReturnScreen = currentScreen;
        initialPrayerSetup = initial;
        currentScreen = "prayerSettings";
        appRoot = new LinearLayout(this);
        appRoot.setOrientation(LinearLayout.VERTICAL);
        appRoot.setPadding(dp(26), dp(16), dp(26), dp(16));
        appRoot.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF25104D, BG, 0xFF3B1454}));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        Button back = iconButton("‹", "رجوع");
        header.addView(back, new LinearLayout.LayoutParams(dp(58), dp(50)));
        back.setOnClickListener(v -> {
            if (initialPrayerSetup) { initialPrayerSetup = false; showHome(vault.load()); }
            else showSettings();
        });
        TextView title = text(initial ? "إعداد موقع مواقيت الصلاة" : "مواقيت الصلاة والتنبيهات", 23, Color.WHITE, true);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(0, dp(50), 1);
        titleParams.leftMargin = dp(12); header.addView(title, titleParams);
        appRoot.addView(header);

        ScrollView scroll = new ScrollView(this);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(-1, 0, 1);
        scrollParams.topMargin = dp(10); appRoot.addView(scroll, scrollParams);
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(6), dp(4), dp(6), dp(14));
        scroll.addView(form);

        TextView placeLabel = text("اختر الدولة واكتب اسم المدينة بالإنجليزية", 15, MUTED, true);
        form.addView(placeLabel, new LinearLayout.LayoutParams(-1, dp(34)));
        Spinner country = new Spinner(this);
        ArrayAdapter<String> countryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, COUNTRY_AR);
        countryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        country.setAdapter(countryAdapter);
        int savedCountry = Math.max(0, indexOf(COUNTRY_API, appPrefs.getString("prayer_country", "Egypt")));
        country.setSelection(savedCountry);
        form.addView(country, new LinearLayout.LayoutParams(-1, dp(50)));

        EditText city = field("المدينة بالإنجليزية — مثال Cairo", appPrefs.getString("prayer_city", CITY_DEFAULT[savedCountry]),
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        city.setId(View.generateViewId());
        form.addView(city, new LinearLayout.LayoutParams(-1, dp(50)));

        TextView methodLabel = text("طريقة حساب المواقيت", 15, MUTED, true);
        LinearLayout.LayoutParams methodLabelParams = new LinearLayout.LayoutParams(-1, dp(34));
        methodLabelParams.topMargin = dp(8); form.addView(methodLabel, methodLabelParams);
        Spinner method = new Spinner(this);
        ArrayAdapter<String> methodAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, METHOD_LABELS);
        methodAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        method.setAdapter(methodAdapter);
        int savedMethod = appPrefs.getInt("prayer_method", COUNTRY_METHOD[savedCountry]);
        method.setSelection(methodIndex(savedMethod));
        form.addView(method, new LinearLayout.LayoutParams(-1, dp(50)));
        country.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                method.setSelection(methodIndex(COUNTRY_METHOD[position]));
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });

        CheckBox alerts = new CheckBox(this);
        alerts.setText("تفعيل التنبيه عند أوقات الصلاة الخمسة");
        alerts.setTextColor(Color.WHITE); alerts.setTextSize(16); alerts.setButtonTintList(ColorStateList.valueOf(MINT));
        alerts.setChecked(appPrefs.getBoolean("prayer_alerts_enabled", initial));
        LinearLayout.LayoutParams alertsParams = new LinearLayout.LayoutParams(-1, dp(54));
        alertsParams.topMargin = dp(8); form.addView(alerts, alertsParams);

        TextView audioInfo = text("اختر من مكتبة الأصوات أو انسخ ملف أذان من الجهاز ليبقى متاحاً على التلفزيون.", 13, MUTED, false);
        form.addView(audioInfo, new LinearLayout.LayoutParams(-1, dp(36)));
        prayerAudioSummary = text("الصوت المحدد: " + prayerAudioLabel(), 12, Color.WHITE, false);
        form.addView(prayerAudioSummary, new LinearLayout.LayoutParams(-1, dp(30)));
        Button chooseAudio = actionButton("مكتبة صوت الأذان", TILE);
        LinearLayout.LayoutParams audioButtonParams = new LinearLayout.LayoutParams(-1, dp(48));
        audioButtonParams.topMargin = dp(4); form.addView(chooseAudio, audioButtonParams);
        chooseAudio.setOnClickListener(v -> showPrayerAudioLibrary());
        Button sourceAudio = actionButton("فتح ملف أذان الشيخ ناصر القطامي", TILE);
        LinearLayout.LayoutParams sourceParams = new LinearLayout.LayoutParams(-1, dp(48));
        sourceParams.topMargin = dp(7); form.addView(sourceAudio, sourceParams);
        sourceAudio.setOnClickListener(v -> openNasserAudioSource());

        Button visuals = actionButton("إعدادات شاشة الأذان ومكتبة الصور", TILE);
        LinearLayout.LayoutParams visualsParams = new LinearLayout.LayoutParams(-1, dp(48));
        visualsParams.topMargin = dp(7); form.addView(visuals, visualsParams);
        visuals.setOnClickListener(v -> showAdhanVisualSettings());

        Button exactPermission = actionButton("ضبط إذن التنبيه الدقيق", TILE);
        LinearLayout.LayoutParams exactParams = new LinearLayout.LayoutParams(-1, dp(48));
        exactParams.topMargin = dp(7); form.addView(exactPermission, exactParams);
        exactPermission.setOnClickListener(v -> requestExactAlarmAccess());

        prayerTimesSummary = text(prayerTimesText(), 15, Color.WHITE, false);
        prayerTimesSummary.setGravity(Gravity.CENTER_VERTICAL);
        prayerTimesSummary.setPadding(dp(14), dp(10), dp(14), dp(10));
        prayerTimesSummary.setBackground(rounded(PANEL, 15));
        LinearLayout.LayoutParams timesParams = new LinearLayout.LayoutParams(-1, -2);
        timesParams.topMargin = dp(10); form.addView(prayerTimesSummary, timesParams);
        TextView accuracyNote = text("تعتمد المواعيد على المدينة وطريقة الحساب المختارة. قد يختلف توقيت المسجد المحلي بدقائق.", 12, MUTED, false);
        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(-1, dp(46));
        noteParams.topMargin = dp(4); form.addView(accuracyNote, noteParams);

        Button save = actionButton(initial ? "حفظ والمتابعة" : "حفظ ومزامنة المواقيت", MINT);
        LinearLayout.LayoutParams saveParams = new LinearLayout.LayoutParams(-1, dp(54));
        saveParams.topMargin = dp(10); appRoot.addView(save, saveParams);
        save.setOnClickListener(v -> savePrayerSettings(country.getSelectedItemPosition(), city.getText().toString(),
                METHOD_IDS[method.getSelectedItemPosition()], alerts.isChecked(), initial));

        if (initial) {
            Button skip = actionButton("المتابعة الآن بدون تنبيهات الصلاة", TILE);
            LinearLayout.LayoutParams skipParams = new LinearLayout.LayoutParams(-1, dp(44));
            skipParams.topMargin = dp(4); appRoot.addView(skip, skipParams);
            skip.setOnClickListener(v -> {
                appPrefs.edit().putBoolean("prayer_setup_complete", true).putBoolean("prayer_alerts_enabled", false).apply();
                initialPrayerSetup = false; showHome(vault.load());
            });
        }
        setContentView(appRoot);
        if (initial) country.requestFocus(); else back.requestFocus();
    }

    private void savePrayerSettings(int countryIndex, String cityText, int method, boolean alerts, boolean initial) {
        String city = cityText.trim();
        if (city.isEmpty()) { toast("اكتب اسم المدينة بالإنجليزية أولاً"); return; }
        appPrefs.edit().putString("prayer_country", COUNTRY_API[countryIndex])
                .putString("prayer_country_ar", COUNTRY_AR[countryIndex])
                .putString("prayer_city", city).putInt("prayer_method", method)
                .putBoolean("prayer_setup_complete", true).putBoolean("prayer_alerts_enabled", alerts).apply();
        if (alerts) {
            preloadMosqueImages();
            requestNotificationPermissionIfNeeded();
            promptForExactAlarmAccess();
            syncPrayerTimes(true);
        } else PrayerScheduler.cancel(this);
        initialPrayerSetup = false;
        if (initial) showHome(vault.load()); else showSettings();
    }

    private void syncPrayerTimes(boolean reportFailure) {
        String city = appPrefs.getString("prayer_city", "");
        String country = appPrefs.getString("prayer_country", "");
        int method = appPrefs.getInt("prayer_method", 5);
        if (city.isEmpty() || country.isEmpty()) return;
        io.execute(() -> {
            try {
                PrayerTimesClient.Times times = PrayerTimesClient.fetch(city, country, method);
                if (appPrefs.getBoolean("prayer_alerts_enabled", false)) PrayerScheduler.schedule(this, times);
                appPrefs.edit().putString("prayer_timezone", times.timezone).putString("prayer_date", times.date)
                        .putString("prayer_fajr", times.values[0]).putString("prayer_dhuhr", times.values[1])
                        .putString("prayer_asr", times.values[2]).putString("prayer_maghrib", times.values[3])
                        .putString("prayer_isha", times.values[4]).apply();
                runOnUiThread(() -> { if (prayerTimesSummary != null && "prayerSettings".equals(currentScreen)) prayerTimesSummary.setText(prayerTimesText()); });
            } catch (Exception error) {
                runOnUiThread(() -> { if (reportFailure) toast("تعذر تحديث المواقيت. تحقق من اسم المدينة والإنترنت."); });
            }
        });
    }

    private String prayerTimesText() {
        return "مواقيت اليوم — " + appPrefs.getString("prayer_city", "") + "\n"
                + "الفجر  " + appPrefs.getString("prayer_fajr", "—") + "     "
                + "الظهر  " + appPrefs.getString("prayer_dhuhr", "—") + "     "
                + "العصر  " + appPrefs.getString("prayer_asr", "—") + "\n"
                + "المغرب  " + appPrefs.getString("prayer_maghrib", "—") + "     "
                + "العشاء  " + appPrefs.getString("prayer_isha", "—");
    }

    private void preloadMosqueImages() {
        String mode = appPrefs.getString("adhan_visual_mode", "mosques");
        if ("custom".equals(mode)) return;
        String[][] scenes = builtInAdhanScenes(mode);
        for (int i = 0; i < scenes.length; i++) requestAdhanImage(mode, i);
    }

    private String[][] builtInAdhanScenes(String mode) {
        return "nature".equals(mode) ? NATURE_SCENES : MOSQUE_SCENES;
    }

    private String adhanVisualMode() { return appPrefs.getString("adhan_visual_mode", "mosques"); }

    private File adhanImageFile(String mode, int index) {
        File directory = new File(getFilesDir(), "adhan_" + mode);
        if (!directory.exists()) directory.mkdirs();
        return new File(directory, ("mosques".equals(mode) ? "mosque_" : "scene_") + index + ".jpg");
    }

    private void requestAdhanImage(String mode, int index) {
        String[][] scenes = builtInAdhanScenes(mode);
        if (index < 0 || index >= scenes.length) return;
        File target = adhanImageFile(mode, index);
        if (target.exists() && target.length() > 20_000) return;
        String key = mode + ":" + index;
        if (!queuedAdhanImages.add(key)) return;
        imageIo.execute(() -> {
            File temporary = new File(target.getParentFile(), target.getName() + ".part");
            HttpURLConnection connection = null;
            boolean saved = false;
            try {
                String title = Uri.encode(scenes[index][1].replace(' ', '_'));
                URL url = new URL("https://commons.wikimedia.org/wiki/Special:FilePath/" + title + "?width=1600");
                connection = (HttpURLConnection) url.openConnection();
                connection.setConnectTimeout(12000);
                connection.setReadTimeout(18000);
                connection.setInstanceFollowRedirects(true);
                connection.setRequestProperty("User-Agent", "i-root-tv/0.12 AndroidTV (prayer scene cache)");
                int status = connection.getResponseCode();
                if (status < 200 || status >= 300) throw new IllegalStateException("Photo request failed: " + status);
                String contentType = connection.getContentType();
                if (contentType != null && !contentType.toLowerCase(Locale.ROOT).startsWith("image/"))
                    throw new IllegalStateException("Photo server returned non-image content");
                try (InputStream input = connection.getInputStream(); FileOutputStream output = new FileOutputStream(temporary)) {
                    byte[] buffer = new byte[16 * 1024];
                    int read;
                    long total = 0;
                    while ((read = input.read(buffer)) != -1) {
                        total += read;
                        if (total > 8L * 1024 * 1024) throw new IllegalStateException("Photo exceeds size limit");
                        output.write(buffer, 0, read);
                    }
                    output.flush();
                }
                if (temporary.length() > 20_000) {
                    if (target.exists()) target.delete();
                    saved = temporary.renameTo(target);
                }
            } catch (Exception ignored) {
                temporary.delete();
            } finally {
                if (connection != null) connection.disconnect();
                queuedAdhanImages.remove(key);
            }
            if (saved) runOnUiThread(() -> {
                if (adhanShowing && adhanSceneIndex == index && mode.equals(adhanVisualMode())) loadAdhanSceneImage(index);
            });
        });
    }

    private Bitmap decodeMosqueImage(File file) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(file.getAbsolutePath(), bounds);
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
        BitmapFactory.Options decode = new BitmapFactory.Options();
        decode.inSampleSize = Math.max(1, Math.min(bounds.outWidth / 1920, bounds.outHeight / 1080));
        return BitmapFactory.decodeFile(file.getAbsolutePath(), decode);
    }

    private void showPrayerAdhan(String prayer) {
        if (!"player".equals(currentScreen) || playerScreen == null) return;
        activePrayerName = prayer == null || prayer.trim().isEmpty() ? "الصلاة" : prayer;
        if (adhanShowing) {
            if (adhanPrayerLabel != null) adhanPrayerLabel.setText("حان الآن وقت صلاة " + activePrayerName);
            return;
        }
        player.pause();
        hidePlayerControls();
        adhanShowing = true;
        adhanPromptShowing = false;
        adhanSceneIndex = 0;
        View decor = getWindow().getDecorView();
        savedSystemUiVisibility = decor.getSystemUiVisibility();
        decor.setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);

        adhanOverlay = new FrameLayout(this);
        adhanOverlay.setBackgroundColor(Color.BLACK);
        adhanOverlay.setFocusable(true);
        adhanOverlay.setClickable(true);
        adhanOverlay.setOnClickListener(v -> showStopAdhanConfirmation());
        adhanImage = new ImageView(this);
        adhanImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        adhanImage.setBackground(tileGradient(PURPLE, true));
        adhanOverlay.addView(adhanImage, new FrameLayout.LayoutParams(-1, -1));
        View scrim = new View(this);
        GradientDrawable fade = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xAA090511, 0x16090511, 0x1A090511, 0xE6090511});
        scrim.setBackground(fade);
        adhanOverlay.addView(scrim, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout heading = new LinearLayout(this);
        heading.setOrientation(LinearLayout.VERTICAL);
        heading.setGravity(Gravity.CENTER);
        heading.setPadding(dp(24), dp(10), dp(24), dp(10));
        ImageView mark = logo(38);
        heading.addView(mark, new LinearLayout.LayoutParams(dp(46), dp(46)));
        TextView now = text("حان الآن وقت الأذان", 17, MUTED, true);
        now.setGravity(Gravity.CENTER);
        heading.addView(now, new LinearLayout.LayoutParams(-1, dp(34)));
        adhanPrayerLabel = text("صلاة " + activePrayerName, 34, Color.WHITE, true);
        adhanPrayerLabel.setGravity(Gravity.CENTER);
        heading.addView(adhanPrayerLabel, new LinearLayout.LayoutParams(-1, dp(54)));
        FrameLayout.LayoutParams headingParams = new FrameLayout.LayoutParams(-1, -2, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        headingParams.setMargins(dp(24), dp(22), dp(24), 0);
        adhanOverlay.addView(heading, headingParams);

        LinearLayout footer = new LinearLayout(this);
        footer.setOrientation(LinearLayout.VERTICAL);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(dp(16), dp(10), dp(16), dp(10));
        TextView mosque = text("", 26, Color.WHITE, true);
        mosque.setGravity(Gravity.CENTER);
        mosque.setMaxLines(2);
        mosque.setPadding(dp(24), dp(12), dp(24), dp(12));
        mosque.setBackground(outlined(0xE218102D, MINT, 2));
        mosque.setElevation(dp(12));
        footer.addView(mosque, new LinearLayout.LayoutParams(-2, -2));
        adhanMosqueLabel = mosque;
        adhanPhotoCredit = text("", 10, 0xFFE2D9EF, false);
        adhanPhotoCredit.setGravity(Gravity.CENTER);
        adhanPhotoCredit.setPadding(dp(10), dp(4), dp(10), 0);
        adhanPhotoCredit.setClickable(true);
        adhanPhotoCredit.setOnClickListener(v -> openCurrentMosqueSource());
        footer.addView(adhanPhotoCredit, new LinearLayout.LayoutParams(-1, dp(24)));
        TextView hint = text("OK / لمس الشاشة: خيارات الأذان", 11, MUTED, false);
        hint.setGravity(Gravity.CENTER);
        footer.addView(hint, new LinearLayout.LayoutParams(-1, dp(25)));
        FrameLayout.LayoutParams footerParams = new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        footerParams.setMargins(dp(20), 0, dp(20), dp(18));
        adhanOverlay.addView(footer, footerParams);

        playerScreen.addView(adhanOverlay, new FrameLayout.LayoutParams(-1, -1));
        adhanOverlay.bringToFront();
        adhanOverlay.requestFocus();
        showAdhanScene(0);
        playerUiHandler.removeCallbacks(nextAdhanSceneTask);
        playerUiHandler.postDelayed(nextAdhanSceneTask, 7000);
    }

    private void showNextAdhanScene() {
        if (!adhanShowing) return;
        int count = currentAdhanSceneCount();
        if (count > 0) showAdhanScene((adhanSceneIndex + 1) % count);
        playerUiHandler.postDelayed(nextAdhanSceneTask, 7000);
    }

    private void showAdhanScene(int index) {
        if (!adhanShowing || adhanImage == null) return;
        String mode = adhanVisualMode();
        if ("custom".equals(mode)) {
            List<String> custom = customAdhanImages();
            if (!custom.isEmpty()) {
                adhanSceneIndex = Math.max(0, Math.min(index, custom.size() - 1));
                adhanMosqueLabel.setText("من مكتبة صورك");
                adhanPhotoCredit.setText("صورة مضافة من جهازك");
                adhanImage.setImageDrawable(null); adhanImage.setAlpha(0.35f);
                loadCustomAdhanImage(Uri.parse(custom.get(adhanSceneIndex)), adhanSceneIndex);
                return;
            }
            mode = "mosques";
            appPrefs.edit().putString("adhan_visual_mode", mode).apply();
        }
        String[][] scenes = builtInAdhanScenes(mode);
        if (scenes.length == 0) return;
        adhanSceneIndex = Math.max(0, Math.min(index, scenes.length - 1));
        String[] scene = scenes[adhanSceneIndex];
        adhanMosqueLabel.setText(scene[0]);
        adhanPhotoCredit.setText("الصورة: " + scene[2] + " • " + scene[3] + " — المصدر");
        adhanImage.setImageDrawable(null);
        adhanImage.setAlpha(0.35f);
        loadAdhanSceneImage(adhanSceneIndex);
        requestAdhanImage(mode, adhanSceneIndex);
    }

    private int currentAdhanSceneCount() {
        return "custom".equals(adhanVisualMode()) ? customAdhanImages().size() : builtInAdhanScenes(adhanVisualMode()).length;
    }

    private List<String> customAdhanImages() {
        String saved = appPrefs.getString("adhan_custom_images", "");
        List<String> images = new ArrayList<>();
        if (!saved.isEmpty()) for (String value : saved.split("\\n")) if (!value.trim().isEmpty()) images.add(value);
        return images;
    }

    private void loadAdhanSceneImage(int index) {
        if (!adhanShowing || adhanImage == null) return;
        String mode = adhanVisualMode();
        if ("custom".equals(mode)) {
            List<String> custom = customAdhanImages();
            if (index >= 0 && index < custom.size()) loadCustomAdhanImage(Uri.parse(custom.get(index)), index);
            return;
        }
        File file = adhanImageFile(mode, index);
        if (!file.exists()) return;
        imageIo.execute(() -> {
            Bitmap bitmap = decodeMosqueImage(file);
            if (bitmap == null) return;
            runOnUiThread(() -> {
                if (adhanShowing && adhanSceneIndex == index && adhanImage != null && mode.equals(adhanVisualMode())) {
                    adhanImage.setImageBitmap(bitmap);
                    adhanImage.animate().alpha(1f).setDuration(450).start();
                }
            });
        });
    }

    private void loadCustomAdhanImage(Uri uri, int index) {
        imageIo.execute(() -> {
            Bitmap bitmap = null;
            try (InputStream input = getContentResolver().openInputStream(uri)) {
                if (input != null) bitmap = BitmapFactory.decodeStream(input);
            } catch (Exception ignored) { }
            Bitmap ready = bitmap;
            if (ready == null) return;
            runOnUiThread(() -> {
                if (adhanShowing && adhanSceneIndex == index && adhanImage != null
                        && "custom".equals(adhanVisualMode())) {
                    adhanImage.setImageBitmap(ready);
                    adhanImage.animate().alpha(1f).setDuration(450).start();
                }
            });
        });
    }

    private void openCurrentMosqueSource() {
        String mode = adhanVisualMode();
        if ("custom".equals(mode)) return;
        String[][] scenes = builtInAdhanScenes(mode);
        if (adhanSceneIndex < 0 || adhanSceneIndex >= scenes.length) return;
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(scenes[adhanSceneIndex][4]))); }
        catch (Exception ignored) { toast("تعذر فتح صفحة مصدر الصورة"); }
    }

    private void showStopAdhanConfirmation() {
        if (!adhanShowing || adhanPromptShowing) return;
        adhanPromptShowing = true;
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("إيقاف الأذان؟")
                .setMessage("هل تريد إيقاف أذان صلاة " + activePrayerName + "؟")
                .setNegativeButton("لا", null)
                .setPositiveButton("نعم، أوقف الأذان", (d, which) -> {
                    Intent stop = new Intent(this, PrayerAudioService.class).setAction(PrayerAlarmReceiver.ACTION_STOP_ADHAN);
                    try { startService(stop); } catch (RuntimeException ignored) { stopService(stop); }
                    hidePrayerAdhan();
                }).create();
        dialog.setOnShowListener(d -> {
            Button no = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
            if (no != null) no.requestFocus();
        });
        dialog.setOnDismissListener(d -> adhanPromptShowing = false);
        dialog.show();
    }

    private void hidePrayerAdhan() {
        if (!adhanShowing) return;
        adhanShowing = false;
        adhanPromptShowing = false;
        playerUiHandler.removeCallbacks(nextAdhanSceneTask);
        if (adhanOverlay != null && adhanOverlay.getParent() instanceof ViewGroup)
            ((ViewGroup) adhanOverlay.getParent()).removeView(adhanOverlay);
        adhanOverlay = null;
        adhanImage = null;
        adhanPrayerLabel = null;
        adhanMosqueLabel = null;
        adhanPhotoCredit = null;
        getWindow().getDecorView().setSystemUiVisibility(savedSystemUiVisibility);
        if ("player".equals(currentScreen) && playerView != null) {
            awaitingAdhanResume = true;
            playerView.requestFocus();
        }
    }

    private int indexOf(String[] values, String target) {
        for (int i = 0; i < values.length; i++) if (values[i].equalsIgnoreCase(target)) return i;
        return 0;
    }

    private int methodIndex(int methodId) {
        for (int i = 0; i < METHOD_IDS.length; i++) if (METHOD_IDS[i] == methodId) return i;
        return 0;
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 513);
        }
    }

    private void requestExactAlarmAccess() {
        if (Build.VERSION.SDK_INT < 31) { toast("جهازك يدعم التنبيه الدقيق تلقائيًا"); return; }
        android.app.AlarmManager alarmManager = (android.app.AlarmManager) getSystemService(ALARM_SERVICE);
        if (alarmManager != null && alarmManager.canScheduleExactAlarms()) { toast("إذن التنبيه الدقيق مفعّل"); return; }
        try {
            exactAlarmSettingsOpened = true;
            Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:" + getPackageName()));
            startActivityForResult(intent, EXACT_ALARM_REQUEST);
        } catch (Exception error) { toast("افتح إعدادات التطبيق واسمح بخيار المنبهات والتذكيرات"); }
    }

    private void promptForExactAlarmAccess() {
        if (Build.VERSION.SDK_INT < 31) return;
        android.app.AlarmManager alarmManager = (android.app.AlarmManager) getSystemService(ALARM_SERVICE);
        if (alarmManager == null || alarmManager.canScheduleExactAlarms()) return;
        new AlertDialog.Builder(this).setTitle("السماح بتنبيهات الصلاة في موعدها")
                .setMessage("يمكن تفعيل إذن المنبهات والتذكيرات لضبط التنبيه بدقة. بدون الإذن قد يتأخر التنبيه حسب نظام الجهاز.")
                .setPositiveButton("فتح إعدادات الإذن", (dialog, which) -> requestExactAlarmAccess())
                .setNegativeButton("المتابعة", null).show();
    }

    private String prayerAudioLabel() {
        String uri = appPrefs.getString("prayer_audio_uri", PrayerAlarmReceiver.NASSER_AZAN_URL);
        if (uri == null || uri.isEmpty() || PrayerAlarmReceiver.NASSER_AZAN_URL.equals(uri)) return "أذان الشيخ ناصر القطامي عبر الإنترنت";
        if (PrayerAlarmReceiver.SYSTEM_ALARM_AUDIO.equals(uri)) return "نغمة منبه الجهاز";
        return "ملف صوت محلي محفوظ في التطبيق";
    }

    private void showPrayerAudioLibrary() {
        String selected = appPrefs.getString("prayer_audio_uri", PrayerAlarmReceiver.NASSER_AZAN_URL);
        int checked = PrayerAlarmReceiver.SYSTEM_ALARM_AUDIO.equals(selected) ? 1
                : (selected == null || selected.isEmpty() || PrayerAlarmReceiver.NASSER_AZAN_URL.equals(selected) ? 0 : 2);
        String[] options = {"أذان الشيخ ناصر القطامي — عبر الإنترنت", "نغمة منبه الجهاز", "اختيار ملف أذان من الجهاز"};
        new AlertDialog.Builder(this).setTitle("مكتبة صوت الأذان")
                .setSingleChoiceItems(options, checked, (dialog, which) -> {
                    if (which == 2) {
                        dialog.dismiss(); choosePrayerAudio(); return;
                    }
                    String uri = which == 1 ? PrayerAlarmReceiver.SYSTEM_ALARM_AUDIO : PrayerAlarmReceiver.NASSER_AZAN_URL;
                    appPrefs.edit().putString("prayer_audio_uri", uri).apply();
                    if (prayerAudioSummary != null) prayerAudioSummary.setText("الصوت المحدد: " + prayerAudioLabel());
                    dialog.dismiss();
                }).setNegativeButton("إغلاق", null).show();
    }

    private void choosePrayerAudio() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE); intent.setType("audio/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        try { startActivityForResult(intent, AUDIO_PICK_REQUEST); }
        catch (Exception firstError) {
            Intent fallback = new Intent(Intent.ACTION_GET_CONTENT);
            fallback.addCategory(Intent.CATEGORY_OPENABLE); fallback.setType("audio/*");
            fallback.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            try { startActivityForResult(Intent.createChooser(fallback, "اختيار ملف صوت"), AUDIO_PICK_REQUEST); }
            catch (Exception error) { toast("لا يوجد مستعرض ملفات صوت مثبت على التلفزيون. استخدم مكتبة الصوت المدمجة أو ثبّت مدير ملفات."); }
        }
    }

    private void showAdhanVisualSettings() {
        adhanSettingsWasInitial = initialPrayerSetup;
        currentScreen = "adhanSettings";
        appRoot = new LinearLayout(this);
        appRoot.setOrientation(LinearLayout.VERTICAL);
        appRoot.setPadding(dp(24), dp(14), dp(24), dp(14));
        appRoot.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF25104D, BG, 0xFF3B1454}));
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        Button back = iconButton("‹", "العودة لإعدادات الصلاة");
        header.addView(back, new LinearLayout.LayoutParams(dp(58), dp(50)));
        back.setOnClickListener(v -> showPrayerSettings(adhanSettingsWasInitial));
        TextView title = text("إعداد شاشة الأذان", 23, Color.WHITE, true);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(0, dp(50), 1);
        titleParams.leftMargin = dp(10); header.addView(title, titleParams); appRoot.addView(header);

        TextView description = text("اختر مكتبة الصور التي تظهر أثناء الأذان. تتبدل الصورة كل 7 ثوانٍ، ويمكنك إضافة صورك وحفظها داخل التطبيق.", 15, MUTED, false);
        description.setPadding(dp(8), dp(8), dp(8), dp(8));
        appRoot.addView(description, new LinearLayout.LayoutParams(-1, dp(72)));
        RadioGroup group = new RadioGroup(this);
        group.setOrientation(RadioGroup.VERTICAL);
        String[] labels = {"المساجد والمعالم الإسلامية", "الطبيعة والسكينة", "صوري الخاصة من الجهاز"};
        String[] modes = {"mosques", "nature", "custom"};
        String current = adhanVisualMode();
        int checkedId = -1;
        for (int i = 0; i < labels.length; i++) {
            RadioButton option = new RadioButton(this);
            option.setId(View.generateViewId()); option.setText(labels[i]); option.setTextSize(17);
            option.setTextColor(Color.WHITE); option.setButtonTintList(ColorStateList.valueOf(MINT));
            option.setPadding(dp(12), dp(4), dp(12), dp(4)); option.setTag(modes[i]);
            group.addView(option, new RadioGroup.LayoutParams(-1, dp(54)));
            if (modes[i].equals(current)) checkedId = option.getId();
        }
        if (checkedId != -1) group.check(checkedId);
        group.setOnCheckedChangeListener((radioGroup, checked) -> {
            View choice = radioGroup.findViewById(checked);
            if (choice == null) return;
            String mode = String.valueOf(choice.getTag());
            appPrefs.edit().putString("adhan_visual_mode", mode).apply();
            if (!"custom".equals(mode)) preloadMosqueImages();
            updateAdhanImageSummary();
        });
        appRoot.addView(group);

        adhanImagesSummary = text("", 14, Color.WHITE, false);
        adhanImagesSummary.setPadding(dp(12), dp(10), dp(12), dp(10));
        adhanImagesSummary.setBackground(rounded(PANEL, 14));
        LinearLayout.LayoutParams summaryParams = new LinearLayout.LayoutParams(-1, dp(52));
        summaryParams.topMargin = dp(8); appRoot.addView(adhanImagesSummary, summaryParams);
        updateAdhanImageSummary();

        Button choose = actionButton("إضافة صور إلى مكتبتي", TILE);
        LinearLayout.LayoutParams chooseParams = new LinearLayout.LayoutParams(-1, dp(52));
        chooseParams.topMargin = dp(8); appRoot.addView(choose, chooseParams);
        choose.setOnClickListener(v -> choosePrayerImages());
        Button clear = actionButton("مسح صوري الخاصة", TILE);
        LinearLayout.LayoutParams clearParams = new LinearLayout.LayoutParams(-1, dp(48));
        clearParams.topMargin = dp(6); appRoot.addView(clear, clearParams);
        clear.setOnClickListener(v -> new AlertDialog.Builder(this).setTitle("مسح الصور الخاصة؟")
                .setMessage("سيتم حذف قائمة الصور التي أضفتها من شاشة الأذان.")
                .setNegativeButton("إلغاء", null).setPositiveButton("مسح", (d, w) -> {
            android.content.SharedPreferences.Editor editor = appPrefs.edit().remove("adhan_custom_images");
            if ("custom".equals(adhanVisualMode())) editor.putString("adhan_visual_mode", "mosques");
            editor.apply();
                    updateAdhanImageSummary(); toast("تم مسح قائمة الصور الخاصة");
                }).show());
        setContentView(appRoot);
        group.getChildAt(Math.max(0, modesForRadio(modes, current))).requestFocus();
    }

    private int modesForRadio(String[] modes, String mode) {
        for (int i = 0; i < modes.length; i++) if (modes[i].equals(mode)) return i;
        return 0;
    }

    private void updateAdhanImageSummary() {
        if (adhanImagesSummary == null) return;
        String mode = adhanVisualMode();
        String label = "nature".equals(mode) ? "مكتبة الطبيعة: " + NATURE_SCENES.length + " صور"
                : "custom".equals(mode) ? "مكتبتك الخاصة: " + customAdhanImages().size() + " صورة"
                : "مكتبة المساجد والمعالم: " + MOSQUE_SCENES.length + " صور";
        adhanImagesSummary.setText(label);
    }

    private void choosePrayerImages() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE); intent.setType("image/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        try { startActivityForResult(intent, IMAGE_PICK_REQUEST); }
        catch (Exception firstError) {
            Intent fallback = new Intent(Intent.ACTION_GET_CONTENT);
            fallback.addCategory(Intent.CATEGORY_OPENABLE); fallback.setType("image/*");
            fallback.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            fallback.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            try { startActivityForResult(Intent.createChooser(fallback, "اختيار صور الأذان"), IMAGE_PICK_REQUEST); }
            catch (Exception error) { toast("لا يوجد مستعرض صور على هذا التلفزيون. يمكنك اختيار مكتبة المساجد أو الطبيعة."); }
        }
    }

    private void handleSelectedPrayerImages(Intent data) {
        List<Uri> selected = new ArrayList<>();
        if (data.getClipData() != null) {
            for (int i = 0; i < data.getClipData().getItemCount() && selected.size() < 20; i++) {
                Uri uri = data.getClipData().getItemAt(i).getUri(); if (uri != null) selected.add(uri);
            }
        } else if (data.getData() != null) selected.add(data.getData());
        if (selected.isEmpty()) { toast("لم يتم اختيار صور"); return; }
        imageIo.execute(() -> {
            List<String> saved = new ArrayList<>(customAdhanImages());
            int index = saved.size();
            for (Uri uri : selected) {
                if (saved.size() >= 40) break;
                try {
                    File file = copyUriToPrivate(uri, "adhan_custom_images", "custom_" + index + ".img", 20L * 1024 * 1024);
                    saved.add(Uri.fromFile(file).toString()); index++;
                } catch (Exception ignored) { }
            }
            StringBuilder joinedBuilder = new StringBuilder();
            for (String uri : saved) { if (joinedBuilder.length() > 0) joinedBuilder.append('\n'); joinedBuilder.append(uri); }
            String joined = joinedBuilder.toString();
            runOnUiThread(() -> {
                if (saved.size() > 0) {
                    appPrefs.edit().putString("adhan_custom_images", joined).putString("adhan_visual_mode", "custom").apply();
                    updateAdhanImageSummary(); toast("تم حفظ الصور داخل مكتبة الأذان");
                } else toast("تعذر قراءة الصور. جرّب اختيارها من تطبيق الملفات في التلفزيون.");
            });
        });
    }

    private File copyUriToPrivate(Uri source, String directoryName, String fileName, long maxBytes) throws Exception {
        File directory = new File(getFilesDir(), directoryName);
        if (!directory.exists() && !directory.mkdirs()) throw new IllegalStateException("Cannot create media library");
        File target = new File(directory, fileName);
        File temporary = new File(directory, fileName + ".part");
        try (InputStream input = getContentResolver().openInputStream(source);
             FileOutputStream output = new FileOutputStream(temporary)) {
            if (input == null) throw new IllegalStateException("Cannot read selected media");
            byte[] buffer = new byte[32 * 1024]; int read; long total = 0;
            while ((read = input.read(buffer)) != -1) {
                total += read; if (total > maxBytes) throw new IllegalStateException("Selected media is too large");
                output.write(buffer, 0, read);
            }
            output.flush();
        }
        if (target.exists()) target.delete();
        if (!temporary.renameTo(target)) throw new IllegalStateException("Cannot save selected media");
        return target;
    }

    private void openNasserAudioSource() {
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(PrayerAlarmReceiver.NASSER_AZAN_URL))); }
        catch (Exception error) { toast("تعذر فتح صفحة مصدر الصوت"); }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (resultCode != RESULT_OK || data == null) return;
        if (requestCode == AUDIO_PICK_REQUEST && data.getData() != null) {
            Uri audio = data.getData();
            io.execute(() -> {
                try {
                    File savedAudio = copyUriToPrivate(audio, "adhan_audio", "selected_adhan.audio", 80L * 1024 * 1024);
                    String savedUri = Uri.fromFile(savedAudio).toString();
                    appPrefs.edit().putString("prayer_audio_uri", savedUri).apply();
                    runOnUiThread(() -> {
                        if (prayerAudioSummary != null) prayerAudioSummary.setText("الصوت المحدد: " + prayerAudioLabel());
                        toast("تم نسخ الصوت داخل التطبيق وسيعمل على التلفزيون");
                    });
                } catch (Exception error) {
                    runOnUiThread(() -> toast("تعذر قراءة هذا الملف الصوتي. جرّب MP3 أو ملفاً آخر."));
                }
            });
        } else if (requestCode == IMAGE_PICK_REQUEST) {
            handleSelectedPrayerImages(data);
        }
    }

    @Override protected void onResume() {
        super.onResume();
        if ("player".equals(currentScreen) && player != null && player.isPlaying()
                && !currentPlaybackPositionKey.isEmpty()) {
            playerUiHandler.removeCallbacks(savePlaybackPositionTask);
            playerUiHandler.postDelayed(savePlaybackPositionTask, 10_000L);
        }
        if (exactAlarmSettingsOpened) {
            exactAlarmSettingsOpened = false;
            if (appPrefs != null && appPrefs.getBoolean("prayer_alerts_enabled", false)) syncPrayerTimes(false);
        }
    }

    @Override protected void onStart() {
        super.onStart();
        if (adhanReceiverRegistered) return;
        IntentFilter filter = new IntentFilter();
        filter.addAction(PrayerAlarmReceiver.ACTION_ADHAN_STARTED);
        filter.addAction(PrayerAlarmReceiver.ACTION_ADHAN_FINISHED);
        if (Build.VERSION.SDK_INT >= 33)
            registerReceiver(prayerUiReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        else registerReceiver(prayerUiReceiver, filter);
        adhanReceiverRegistered = true;
    }

    @Override protected void onStop() {
        saveCurrentPlaybackPosition(true);
        playerUiHandler.removeCallbacks(savePlaybackPositionTask);
        if (adhanReceiverRegistered) {
            unregisterReceiver(prayerUiReceiver);
            adhanReceiverRegistered = false;
        }
        super.onStop();
    }

    // SETTINGS --------------------------------------------------------------
    private void showSettings() {
        if (!"settings".equals(currentScreen)) settingsReturnScreen = currentScreen;
        currentScreen = "settings";
        appRoot = new LinearLayout(this);
        appRoot.setOrientation(LinearLayout.VERTICAL);
        appRoot.setPadding(dp(28), dp(18), dp(28), dp(18));
        appRoot.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF25104D, BG, 0xFF3B1454}));
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        Button back = iconButton("‹", "الرئيسية");
        header.addView(back, new LinearLayout.LayoutParams(dp(60), dp(52)));
        back.setOnClickListener(v -> returnFromSettings());
        TextView title = text("الإعدادات", 27, Color.WHITE, true);
        LinearLayout.LayoutParams titlep = new LinearLayout.LayoutParams(0, dp(52), 1);
        titlep.leftMargin = dp(12); header.addView(title, titlep);
        appRoot.addView(header);

        ScrollView scroll = new ScrollView(this);
        LinearLayout.LayoutParams scrollp = new LinearLayout.LayoutParams(-1, 0, 1);
        scrollp.topMargin = dp(14); appRoot.addView(scroll, scrollp);
        GridLayout cards = new GridLayout(this);
        cards.setColumnCount(wideLayout ? 3 : 2);
        cards.setUseDefaultMargins(false);
        scroll.addView(cards);
        addSettingCard(cards, "⟳", "تحديث المكتبة", "جلب آخر القنوات والأفلام", BLUE, this::refreshCatalog);
        addSettingCard(cards, appPrefs.getBoolean("previews", true) ? "◉" : "○", "معاينات الصور",
                appPrefs.getBoolean("previews", true) ? "مفعلة" : "متوقفة", PURPLE, this::togglePreviews);
        addSettingCard(cards, "▶", "صيغة البث المباشر", appPrefs.getString("live_format", "ts").toUpperCase(), AMBER, this::chooseLiveFormat);
        addSettingCard(cards, "☆", "إدارة المفضلة", appPrefs.getStringSet("favorites", new HashSet<>()).size() + " عنصر", MINT, this::clearFavorites);
        addSettingCard(cards, "♙", "الحساب", "تغيير بيانات الاشتراك", BLUE, this::changeAccount);
        addSettingCard(cards, "◷", "مواقيت الصلاة", appPrefs.getString("prayer_city", "اختر المدينة"), PURPLE, () -> showPrayerSettings(false));
        addSettingCard(cards, "i", "عن التطبيق", "i-root tv  •  0.13.5", PURPLE, this::about);
        setContentView(appRoot);
        if (cards.getChildCount() > 0) cards.getChildAt(0).requestFocus();
    }

    private void addSettingCard(GridLayout parent, String icon, String title, String subtitle, int color, Runnable action) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(18), dp(16), dp(18), dp(15));
        card.setBackground(tileGradient(color, false));
        card.setFocusable(true); card.setClickable(true);
        TextView glyph = text(icon, 28, Color.WHITE, true);
        card.addView(glyph, new LinearLayout.LayoutParams(-1, dp(44)));
        card.addView(text(title, 17, Color.WHITE, true), new LinearLayout.LayoutParams(-1, dp(34)));
        card.addView(text(subtitle, 12, 0xFFE4E9F1, false), new LinearLayout.LayoutParams(-1, dp(28)));
        GridLayout.LayoutParams p = new GridLayout.LayoutParams();
        int columns = wideLayout ? 3 : 2;
        int horizontalContent = getResources().getConfiguration().screenWidthDp - 56;
        int cardWidth = Math.max(0, (horizontalContent - columns * 14) / columns);
        p.width = dp(cardWidth); p.height = dp(145);
        p.setMargins(dp(7), dp(7), dp(7), dp(7)); parent.addView(card, p);
        card.setOnClickListener(v -> action.run()); setFocusAnimation(card, color);
    }

    private void togglePreviews() {
        boolean enabled = !appPrefs.getBoolean("previews", true);
        appPrefs.edit().putBoolean("previews", enabled).apply();
        posterCache.evictAll(); showSettings();
    }

    private void chooseLiveFormat() {
        String[] labels = {"TS (موصى بها)", "HLS / M3U8"};
        String current = appPrefs.getString("live_format", "ts");
        new AlertDialog.Builder(this).setTitle("صيغة بث القنوات")
                .setSingleChoiceItems(labels, "m3u8".equals(current) ? 1 : 0, (dialog, which) -> {
                    appPrefs.edit().putString("live_format", which == 0 ? "ts" : "m3u8").apply();
                    JSONObject saved = vault.load();
                    if (saved != null) client = new XtreamClient(saved.optString("server"), saved.optString("username"),
                            saved.optString("password"), appPrefs.getString("live_format", "ts"));
                    dialog.dismiss(); showSettings();
                }).setNegativeButton("إلغاء", null).show();
    }

    private void clearFavorites() {
        new AlertDialog.Builder(this).setTitle("مسح المفضلة؟")
                .setMessage("سيتم حذف العناصر المحفوظة من المفضلة على هذا الجهاز.")
                .setNegativeButton("إلغاء", null)
                .setPositiveButton("مسح", (d, w) -> { appPrefs.edit().remove("favorites").apply(); showSettings(); }).show();
    }

    private void changeAccount() {
        JSONObject old = vault.load();
        if (old == null) { showLogin(null); return; }
        editingAccount = true;
        showLogin(old);
    }

    private void cancelAccountEdit() {
        editingAccount = false;
        returnFromSettings();
    }

    private void returnFromSettings() {
        if ("content".equals(settingsReturnScreen)) rebuildContent();
        else showHome(vault.load());
    }

    private void about() {
        new AlertDialog.Builder(this).setTitle("i-root tv")
                .setMessage("مشغل للمحتوى الذي يقدمه اشتراكك. لا يتضمن قنوات أو محتوى جاهزاً.")
                .setPositiveButton("حسناً", null).show();
    }

    private void refreshCatalog() {
        JSONObject saved = vault.load();
        if (saved == null) { showLogin(null); return; }
        showLoading("جارٍ تحديث القنوات والتصنيفات…");
        connect(saved.optString("server"), saved.optString("username"), saved.optString("password"), false, null, null);
    }

    // PLAYER ----------------------------------------------------------------
    // PLAYER ----------------------------------------------------------------
    private boolean play(String url, String title, String resumeIdentity) {
        boolean alreadyOnPlayer = "player".equals(currentScreen);
        if (alreadyOnPlayer) saveCurrentPlaybackPosition();
        if (!alreadyOnPlayer) {
            previousScreen = currentScreen;
            ViewGroup oldPlayerParent = (ViewGroup) playerView.getParent();
            if (oldPlayerParent != null) oldPlayerParent.removeView(playerView);
            playerScreen = new FrameLayout(this);
            playerScreen.setBackgroundColor(Color.BLACK);
            playerView.setUseController(false);
            playerScreen.addView(playerView, new FrameLayout.LayoutParams(-1, -1));
            buildPlayerControls();
            playerScreen.addView(playerControls, createPlayerControlsLayoutParams());
            setContentView(playerScreen);
            playerView.requestFocus();
            playerView.setClickable(true);
            playerView.setOnTouchListener((view, event) -> {
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    if (awaitingAdhanResume && player != null) {
                        awaitingAdhanResume = false;
                        player.play();
                    }
                    // A video tap reveals controls without toggling playback.
                    showPlayerControls(true);
                }
                return true;
            });
        }
        if (pendingPlaybackRetry != null) playerUiHandler.removeCallbacks(pendingPlaybackRetry);
        pendingPlaybackRetry = null;
        transientPlaybackRetryCount = 0;
        playbackStartedElapsedMs = 0L;
        currentTitle = title;
        currentUrl = url;
        boolean resumableItem = resumeIdentity != null && !resumeIdentity.trim().isEmpty();
        currentPlaybackPositionKey = resumableItem ? playbackPositionPreferenceKey(resumeIdentity) : "";
        currentLegacyPlaybackPositionKey = resumableItem ? legacyPlaybackPositionPreferenceKey(url) : "";
        pendingResumePositionMs = loadSavedPlaybackPosition(currentPlaybackPositionKey, currentLegacyPlaybackPositionKey);
        resumePending = pendingResumePositionMs > 0L;
        pendingDpadSeekMs = -1L;
        awaitingAdhanResume = false;
        currentScreen = "player";
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        replacingPlaybackItem = true;
        try {
            MediaItem mediaItem = MediaItem.fromUri(url);
            if (resumePending) player.setMediaItem(mediaItem, pendingResumePositionMs);
            else player.setMediaItem(mediaItem);
            player.prepare();
            player.play();
            replacingPlaybackItem = false;
        } catch (RuntimeException error) {
            replacingPlaybackItem = false;
            currentPlaybackPositionKey = "";
            currentLegacyPlaybackPositionKey = "";
            pendingResumePositionMs = 0L;
            resumePending = false;
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            currentScreen = alreadyOnPlayer ? "player" : previousScreen;
            toast("تعذر فتح رابط البث. تحقق من بيانات الاشتراك أو صيغة الملف.");
            return false;
        }
        updateEpisodeButtons();
        updatePlayPauseButton();
        showPlayerControls(false);
        return true;
    }

    private String playbackPositionPreferenceKey(String identity) {
        if (identity == null || identity.trim().isEmpty()) return "";
        try {
            JSONObject account = vault == null ? null : vault.load();
            String accountScope = account == null ? "" :
                    account.optString("server", "") + "|" + account.optString("username", "");
            String value = accountScope + "|" + identity;
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return "vod_resume_" + toHex(digest);
        } catch (Exception ignored) {
            return "";
        }
    }

    // v0.13.2 keyed saved positions by the full stream URL. Keep this only
    // to migrate existing positions once into the stable catalog-item key.
    private String legacyPlaybackPositionPreferenceKey(String url) {
        if (url == null || url.isEmpty()) return "";
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(url.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return "vod_resume_" + toHex(digest);
        } catch (Exception ignored) {
            return "";
        }
    }

    private String toHex(byte[] digest) {
        StringBuilder key = new StringBuilder();
        final char[] hex = "0123456789abcdef".toCharArray();
        for (byte value : digest) {
            int v = value & 0xff;
            key.append(hex[v >>> 4]).append(hex[v & 0x0f]);
        }
        return key.toString();
    }

    private long loadSavedPlaybackPosition(String stableKey, String legacyKey) {
        if (stableKey == null || stableKey.isEmpty() || appPrefs == null) return 0L;
        long saved = readSavedPlaybackPosition(stableKey);
        if (saved > 0L) return saved;
        if (legacyKey == null || legacyKey.isEmpty() || legacyKey.equals(stableKey)) return 0L;
        saved = readSavedPlaybackPosition(legacyKey);
        if (saved > 0L) appPrefs.edit().putLong(stableKey, saved).remove(legacyKey).apply();
        return saved;
    }

    private long readSavedPlaybackPosition(String key) {
        if (key == null || key.isEmpty() || appPrefs == null) return 0L;
        try { return Math.max(0L, appPrefs.getLong(key, 0L)); }
        catch (ClassCastException ignored) { return 0L; }
    }

    private void applyPendingResumePosition() {
        if (!resumePending || player == null || currentPlaybackPositionKey.isEmpty()) return;
        long position = pendingResumePositionMs;
        long duration = player.getDuration();
        if (duration > 0 && duration != androidx.media3.common.C.TIME_UNSET
                && position >= Math.max(0L, duration - 15_000L)) {
            player.seekTo(0L);
            clearSavedPlaybackPosition();
            return;
        }
        if (!player.isCurrentMediaItemSeekable()) {
            // Keep the checkpoint in case a later connection exposes a seekable VOD timeline.
            resumePending = false;
            pendingResumePositionMs = 0L;
            Toast.makeText(this, "مصدر الحلقة لا يسمح بالتقديم لهذا الموضع.", Toast.LENGTH_LONG).show();
            return;
        }
        player.seekTo(position);
        resumePending = false;
        pendingResumePositionMs = 0L;
    }

    private void saveCurrentPlaybackPosition() {
        saveCurrentPlaybackPosition(false);
    }

    private void saveCurrentPlaybackPosition(boolean flushToDisk) {
        if (replacingPlaybackItem || resumePending || player == null || appPrefs == null
                || currentPlaybackPositionKey.isEmpty() || !"player".equals(currentScreen)) return;
        long position = Math.max(0L, player.getContentPosition());
        if (position == 0L) return;
        long duration = player.getDuration();
        if (duration > 0 && duration != androidx.media3.common.C.TIME_UNSET
                && position >= Math.max(0L, duration - 15_000L)) {
            clearSavedPlaybackPosition();
            return;
        }
        android.content.SharedPreferences.Editor editor = appPrefs.edit().putLong(currentPlaybackPositionKey, position);
        if (flushToDisk) editor.commit();
        else editor.apply();
    }

    private void clearSavedPlaybackPosition() {
        if (appPrefs != null) {
            android.content.SharedPreferences.Editor editor = appPrefs.edit();
            if (!currentPlaybackPositionKey.isEmpty()) editor.remove(currentPlaybackPositionKey);
            if (!currentLegacyPlaybackPositionKey.isEmpty()) editor.remove(currentLegacyPlaybackPositionKey);
            editor.apply();
        }
        currentPlaybackPositionKey = "";
        currentLegacyPlaybackPositionKey = "";
        pendingResumePositionMs = 0L;
        resumePending = false;
    }

    private void handlePlaybackError(PlaybackException error) {
        if (!"player".equals(currentScreen) || currentUrl == null || currentUrl.isEmpty()) return;
        long now = android.os.SystemClock.elapsedRealtime();
        if (playbackStartedElapsedMs > 0 && now - playbackStartedElapsedMs >= 60_000L)
            transientPlaybackRetryCount = 0;

        boolean transientIo = error.errorCode == PlaybackException.ERROR_CODE_IO_UNSPECIFIED
                || error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED
                || error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT;
        if (transientIo && player != null && player.getPlayWhenReady() && transientPlaybackRetryCount < 2) {
            long position = MediaCatalog.LIVE.equals(currentSection) ? 0L : Math.max(0L, player.getCurrentPosition());
            String retryUrl = currentUrl;
            boolean shouldPlay = player.getPlayWhenReady();
            int attempt = ++transientPlaybackRetryCount;
            long delay = attempt == 1 ? 1_500L : 4_000L;
            Toast.makeText(this, "انقطع اتصال البث؛ جارٍ إعادة الاتصال (" + attempt + "/2)…",
                    Toast.LENGTH_LONG).show();
            if (pendingPlaybackRetry != null) playerUiHandler.removeCallbacks(pendingPlaybackRetry);
            pendingPlaybackRetry = () -> {
                pendingPlaybackRetry = null;
                if (!"player".equals(currentScreen) || player == null || !retryUrl.equals(currentUrl)) return;
                try {
                    player.setMediaItem(MediaItem.fromUri(retryUrl), position);
                    player.prepare();
                    if (shouldPlay) player.play(); else player.pause();
                } catch (RuntimeException retryError) {
                    showPlaybackFailure(error);
                }
            };
            playerUiHandler.postDelayed(pendingPlaybackRetry, delay);
            showPlayerControls(true);
            return;
        }
        showPlayerControls(true);
        showPlaybackFailure(error);
    }

    private void showPlaybackFailure(PlaybackException error) {
        String codeName;
        try { codeName = PlaybackException.getErrorCodeName(error.errorCode); }
        catch (RuntimeException ignored) { codeName = "غير معروف"; }
        String detail = playbackCauseSummary(error);
        String explanation = error.errorCode == PlaybackException.ERROR_CODE_IO_UNSPECIFIED
                ? "الخطأ 2000 هو خطأ إدخال/إخراج غير محدد؛ الرقم وحده لا يحدد إن كانت المشكلة من الاشتراك أو اتصال البث."
                : "الرمز يحدد فئة الخطأ فقط؛ راجع التفصيل أعلاه لمعرفة ما أعاده الخادم أو الشبكة.";
        String message = "رمز Media3: " + error.errorCode + " (" + codeName + ")"
                + (detail.isEmpty() ? "" : "\nالتفصيل: " + detail)
                + "\n\n" + explanation;
        new AlertDialog.Builder(this).setTitle("تعذر استمرار البث")
                .setMessage(message)
                .setNegativeButton("إغلاق", null)
                .setPositiveButton("إعادة الاتصال", (dialog, which) -> retryCurrentPlayback())
                .show();
    }

    private String playbackCauseSummary(Throwable error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof HttpDataSource.InvalidResponseCodeException) {
                return "رد الخادم برمز HTTP "
                        + ((HttpDataSource.InvalidResponseCodeException) cause).responseCode;
            }
            if (cause instanceof SocketTimeoutException) return "انتهت مهلة انتظار بيانات الشبكة";
            if (cause instanceof UnknownHostException) return "تعذر العثور على عنوان خادم البث";
            if (cause instanceof SocketException || cause instanceof java.io.EOFException)
                return "أغلق الخادم أو الشبكة اتصال البث";
            if (cause instanceof IOException) return "خطأ نقل بيانات: " + cause.getClass().getSimpleName();
        }
        return "";
    }

    private void retryCurrentPlayback() {
        if (player == null || currentUrl == null || currentUrl.isEmpty()) return;
        long position = MediaCatalog.LIVE.equals(currentSection) ? 0L : Math.max(0L, player.getCurrentPosition());
        try {
            player.setMediaItem(MediaItem.fromUri(currentUrl), position);
            player.prepare();
            player.play();
            showPlayerControls(true);
        } catch (RuntimeException error) {
            Toast.makeText(this, "تعذر إعادة الاتصال بالبث.", Toast.LENGTH_LONG).show();
        }
    }

    private void buildPlayerControls() {
        playerControls = new LinearLayout(this);
        playerControls.setOrientation(LinearLayout.VERTICAL);
        playerControls.setGravity(Gravity.CENTER);
        playerControls.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        playerControls.setPadding(dp(12), dp(8), dp(12), dp(8));
        playerControls.setBackground(rounded(0xEE150F27, 18));
        playerControls.setVisibility(View.GONE);
        playerControls.setFocusable(false);

        LinearLayout progressRow = new LinearLayout(this);
        progressRow.setGravity(Gravity.CENTER_VERTICAL);
        playbackTimeLabel = text("00:00 / --:--", 12, Color.WHITE, false);
        playbackTimeLabel.setGravity(Gravity.CENTER);
        progressRow.addView(playbackTimeLabel, new LinearLayout.LayoutParams(dp(112), dp(32)));
        playbackSeekBar = new SeekBar(this);
        playbackSeekBar.setMax(1000);
        if (Build.VERSION.SDK_INT >= 21) {
            playbackSeekBar.setProgressTintList(ColorStateList.valueOf(MINT));
            playbackSeekBar.setThumbTintList(ColorStateList.valueOf(Color.WHITE));
            playbackSeekBar.setProgressBackgroundTintList(ColorStateList.valueOf(0xFF716680));
        }
        progressRow.addView(playbackSeekBar, new LinearLayout.LayoutParams(0, dp(36), 1));
        playerControls.addView(progressRow, new LinearLayout.LayoutParams(-1, dp(40)));
        playbackSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && player != null) {
                    long duration = player.getDuration();
                    if (duration > 0 && duration != androidx.media3.common.C.TIME_UNSET)
                        playbackTimeLabel.setText(formatPlaybackTime(duration * progress / seekBar.getMax()) + " / " + formatPlaybackTime(duration));
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {
                pendingDpadSeekMs = -1L;
                playerUiHandler.removeCallbacks(updatePlaybackProgressTask);
            }
            @Override public void onStopTrackingTouch(SeekBar seekBar) {
                if (player != null && player.isCurrentMediaItemSeekable()) {
                    long duration = player.getDuration();
                    if (duration > 0 && duration != androidx.media3.common.C.TIME_UNSET)
                        player.seekTo(duration * seekBar.getProgress() / seekBar.getMax());
                }
                showPlayerControls(false);
            }
        });

        playerButtonsRow = new LinearLayout(this);
        playerButtonsRow.setOrientation(LinearLayout.HORIZONTAL);
        playerButtonsRow.setGravity(Gravity.CENTER);
        playerButtonsRow.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        playerControls.addView(playerButtonsRow, new LinearLayout.LayoutParams(-1, dp(58)));

        previousEpisodeButton = playbackButton(wideLayout ? "⏮  السابق" : "⏮", "الحلقة السابقة");
        Button rewindButton = playbackButton(wideLayout ? "−10 ث" : "−10", "تأخير 10 ثوانٍ");
        playPauseButton = playbackButton("⏸", "إيقاف مؤقت");
        Button forwardButton = playbackButton(wideLayout ? "+10 ث" : "+10", "تقديم 10 ثوانٍ");
        nextEpisodeButton = playbackButton(wideLayout ? "التالي  ⏭" : "⏭", "الحلقة التالية");

        previousEpisodeButton.setOnClickListener(v -> {
            if (activeEpisodeIndex > 0) playEpisodeAt(activeEpisodeIndex - 1);
            else schedulePlayerControlsHide();
        });
        rewindButton.setOnClickListener(v -> {
            player.seekTo(Math.max(0, player.getCurrentPosition() - 10000));
            showPlayerControls(false);
        });
        playPauseButton.setOnClickListener(v -> {
            if (player.isPlaying()) player.pause(); else player.play();
            updatePlayPauseButton();
            showPlayerControls(false);
        });
        forwardButton.setOnClickListener(v -> {
            long target = player.getCurrentPosition() + 10000;
            long duration = player.getDuration();
            if (duration != androidx.media3.common.C.TIME_UNSET && duration > 0) target = Math.min(target, duration);
            player.seekTo(target);
            showPlayerControls(false);
        });
        nextEpisodeButton.setOnClickListener(v -> {
            if (activeEpisodeIndex >= 0 && activeEpisodeIndex + 1 < activeEpisodes.size()) playEpisodeAt(activeEpisodeIndex + 1);
            else schedulePlayerControlsHide();
        });
        updateEpisodeButtons();
        Button[] focusOrder = {previousEpisodeButton, rewindButton, playPauseButton, forwardButton, nextEpisodeButton};
        for (int i = 0; i < focusOrder.length; i++) {
            if (i > 0) focusOrder[i].setNextFocusLeftId(focusOrder[i - 1].getId());
            if (i + 1 < focusOrder.length) focusOrder[i].setNextFocusRightId(focusOrder[i + 1].getId());
        }
    }

    private Button playbackButton(String label, String description) {
        Button button = actionButton(label, TILE);
        button.setId(View.generateViewId());
        button.setContentDescription(description);
        button.setTextSize(15);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(54), 1);
        params.setMargins(dp(4), 0, dp(4), 0);
        playerButtonsRow.addView(button, params);
        button.setOnFocusChangeListener((view, focused) -> {
            button.setBackground(focused ? outlined(TILE, Color.WHITE, 2) : rounded(TILE, 12));
            button.setElevation(focused ? dp(8) : dp(2));
            if (focused) schedulePlayerControlsHide();
        });
        return button;
    }

    private FrameLayout.LayoutParams createPlayerControlsLayoutParams() {
        int usableScreenWidth = Math.max(dp(320), dp(getResources().getConfiguration().screenWidthDp - 64));
        int controlsWidth = wideLayout ? Math.min(dp(960), usableScreenWidth) : ViewGroup.LayoutParams.MATCH_PARENT;
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                controlsWidth, dp(138),
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        params.setMargins(dp(20), 0, dp(20), dp(30));
        return params;
    }

    private void showPlayerControls(boolean focusPlayButton) {
        if (playerControls == null || closeDialogShowing) return;
        playerControlsVisible = true;
        playerControls.setVisibility(View.VISIBLE);
        playerControls.setAlpha(1f);
        updateEpisodeButtons();
        updatePlayPauseButton();
        updatePlaybackProgress();
        if (focusPlayButton && playPauseButton != null) {
            playerControls.post(() -> {
                if (playerControlsVisible && playPauseButton != null) playPauseButton.requestFocus();
            });
        }
        playerUiHandler.removeCallbacks(updatePlaybackProgressTask);
        playerUiHandler.post(updatePlaybackProgressTask);
        schedulePlayerControlsHide();
    }

    private void schedulePlayerControlsHide() {
        playerUiHandler.removeCallbacks(hidePlayerControlsTask);
        if (playerControlsVisible) playerUiHandler.postDelayed(hidePlayerControlsTask, 5000);
    }

    private void hidePlayerControls() {
        playerUiHandler.removeCallbacks(hidePlayerControlsTask);
        playerUiHandler.removeCallbacks(updatePlaybackProgressTask);
        playerControlsVisible = false;
        if (playerControls != null) playerControls.setVisibility(View.GONE);
        if ("player".equals(currentScreen) && playerView != null) playerView.requestFocus();
    }

    private void updateDpadSeekPreview(long duration) {
        if (pendingDpadSeekMs < 0 || playbackSeekBar == null || playbackTimeLabel == null) return;
        int progress = (int) Math.max(0L, Math.min(1000L, pendingDpadSeekMs * 1000L / duration));
        playbackSeekBar.setProgress(progress);
        playbackTimeLabel.setText(formatPlaybackTime(pendingDpadSeekMs) + " / " + formatPlaybackTime(duration));
    }

    private void updatePlaybackProgress() {
        if (player == null || playbackSeekBar == null || playbackTimeLabel == null) return;
        long duration = player.getDuration();
        long position = pendingDpadSeekMs >= 0 && playbackSeekBar.hasFocus()
                ? pendingDpadSeekMs : Math.max(0, player.getCurrentPosition());
        boolean seekable = player.isCurrentMediaItemSeekable()
                && duration > 0 && duration != androidx.media3.common.C.TIME_UNSET;
        playbackSeekBar.setEnabled(seekable);
        if (!seekable) {
            playbackTimeLabel.setText(player.isCurrentMediaItemLive() ? "بث مباشر" : formatPlaybackTime(position) + " / --:--");
            playbackSeekBar.setProgress(0);
            return;
        }
        if (!playbackSeekBar.isPressed()) playbackSeekBar.setProgress((int) Math.min(1000, position * 1000L / duration));
        playbackTimeLabel.setText(formatPlaybackTime(position) + " / " + formatPlaybackTime(duration));
    }

    private String formatPlaybackTime(long milliseconds) {
        long seconds = Math.max(0, milliseconds / 1000);
        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        long remaining = seconds % 60;
        return hours > 0 ? String.format(Locale.ROOT, "%d:%02d:%02d", hours, minutes, remaining)
                : String.format(Locale.ROOT, "%02d:%02d", minutes, remaining);
    }

    private void updatePlayPauseButton() {
        if (playPauseButton == null) return;
        boolean playing = player != null && player.isPlaying();
        playPauseButton.setText(playing ? "⏸" : "▶");
        playPauseButton.setContentDescription(playing ? "إيقاف مؤقت" : "استئناف التشغيل");
    }

    private void updateEpisodeButtons() {
        if (previousEpisodeButton == null || nextEpisodeButton == null) return;
        boolean canGoPrevious = activeEpisodeIndex > 0 && activeEpisodeIndex < activeEpisodes.size();
        boolean canGoNext = activeEpisodeIndex >= 0 && activeEpisodeIndex + 1 < activeEpisodes.size();
        previousEpisodeButton.setEnabled(canGoPrevious);
        previousEpisodeButton.setAlpha(canGoPrevious ? 1f : 0.45f);
        nextEpisodeButton.setEnabled(canGoNext);
        nextEpisodeButton.setAlpha(canGoNext ? 1f : 0.45f);
    }

    private void playEpisodeAt(int index) {
        if (index < 0 || index >= activeEpisodes.size()) return;
        MediaCatalog.Episode episode = activeEpisodes.get(index);
        String seriesIdentity = detailEntry != null && detailEntry.id != null && !detailEntry.id.isEmpty()
                ? detailEntry.id : activeSeriesTitle;
        String episodeIdentity = "series:" + seriesIdentity + ":episode:" + episode.id;
        if (play(client.episodeUrl(episode), activeSeriesTitle + " — " + episode.name, episodeIdentity)) {
            activeEpisodeIndex = index;
            if (detailEntry != null && MediaCatalog.SERIES.equals(detailEntry.kind))
                appPrefs.edit().putString(lastEpisodeKey(detailEntry), episode.id).apply();
            if (detailEntry != null) recordRecent(detailEntry);
            if (detailResumeButton != null) detailResumeButton.setText(resumeEpisodeLabel());
            updateEpisodeButtons();
        }
    }

    private boolean handlePlayerBack() {
        if (!"player".equals(currentScreen)) return false;
        if (playerControlsVisible) {
            hidePlayerControls();
            return true;
        }
        showClosePlaybackConfirmation();
        return true;
    }

    private void showClosePlaybackConfirmation() {
        if (closeDialogShowing) return;
        closeDialogShowing = true;
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("إغلاق المحتوى؟")
                .setMessage("هل تريد إيقاف المشاهدة والعودة للقائمة؟")
                .setNegativeButton("متابعة المشاهدة", (d, which) -> { })
                .setPositiveButton("إغلاق المشاهدة", (d, which) -> closePlayback())
                .create();
        dialog.setOnDismissListener(d -> {
            closeDialogShowing = false;
            if ("player".equals(currentScreen) && !playerControlsVisible) playerView.requestFocus();
        });
        dialog.show();
    }

    private void closePlayback() {
        saveCurrentPlaybackPosition(true);
        playerUiHandler.removeCallbacks(savePlaybackPositionTask);
        pendingDpadSeekMs = -1L;
        playerUiHandler.removeCallbacks(hidePlayerControlsTask);
        playerUiHandler.removeCallbacks(updatePlaybackProgressTask);
        player.pause(); player.clearMediaItems();
        currentPlaybackPositionKey = "";
        pendingResumePositionMs = 0L; resumePending = false;
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        playerControlsVisible = false;
        currentScreen = previousScreen;
        currentUrl = ""; currentTitle = "";
        if (!"details".equals(previousScreen)) {
            activeEpisodes.clear(); activeEpisodeIndex = -1; activeSeriesTitle = "";
        }
        if (playerControls != null) playerControls.setVisibility(View.GONE);
        if ("details".equals(previousScreen) && detailEntry != null) showMediaDetails(detailEntry, detailData);
        else if ("home".equals(previousScreen)) showHome(vault.load());
        else rebuildContent();
    }

    // POSTER ADAPTER --------------------------------------------------------
    private class PosterAdapter extends BaseAdapter {
        private final Context context;
        PosterAdapter(Context context) { this.context = context; }
        @Override public int getCount() { return visibleEntries.size(); }
        @Override public Object getItem(int position) { return visibleEntries.get(position); }
        @Override public long getItemId(int position) { return position; }

        @Override public View getView(int position, View convertView, ViewGroup parent) {
            MediaCatalog.Entry entry = visibleEntries.get(position);
            LinearLayout card = new LinearLayout(context);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(posterCardSelector());
            card.setFocusable(true); card.setClickable(true); card.setClipToOutline(true);
            card.setOnClickListener(v -> selectEntry(entry));
            card.setOnKeyListener((view, keyCode, event) -> {
                if (event.getAction() == KeyEvent.ACTION_UP && event.getRepeatCount() == 0
                        && (keyCode == KeyEvent.KEYCODE_DPAD_CENTER
                        || keyCode == KeyEvent.KEYCODE_ENTER
                        || keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER)) {
                    view.performClick();
                    return true;
                }
                return false;
            });
            FrameLayout posterFrame = new FrameLayout(context);
            card.setId(View.generateViewId());
            int posterHeight = wideLayout ? dp(112) : dp(185);
            card.addView(posterFrame, new LinearLayout.LayoutParams(-1, posterHeight));
            ImageView image = new ImageView(context);
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            posterFrame.addView(image, new FrameLayout.LayoutParams(-1, -1));
            TextView fallback = text(entry.kind.equals(MediaCatalog.MOVIE) ? "▶" : "▣", 42, Color.WHITE, true);
            fallback.setGravity(Gravity.CENTER);
            fallback.setBackground(tileGradient(posterColor(entry), true));
            posterFrame.addView(fallback, new FrameLayout.LayoutParams(-1, -1));
            if (appPrefs.getBoolean("previews", true) && entry.icon != null && !entry.icon.isEmpty()) loadPoster(image, fallback, entry.icon);

            TextView name = text(entry.name, wideLayout ? 12 : 13, Color.WHITE, true);
            name.setMaxLines(2); name.setEllipsize(android.text.TextUtils.TruncateAt.END);
            name.setPadding(dp(8), dp(3), dp(8), 0);
            card.addView(name, new LinearLayout.LayoutParams(-1, dp(wideLayout ? 34 : 48)));
            TextView meta = text(entry.kind.equals(MediaCatalog.SERIES) ? "مسلسل" : entry.kind.equals(MediaCatalog.MOVIE) ? "فيلم" : "مباشر",
                    11, MUTED, false);
            meta.setPadding(dp(8), 0, dp(8), dp(3));
            card.addView(meta, new LinearLayout.LayoutParams(-1, dp(wideLayout ? 19 : 25)));
            card.setOnFocusChangeListener((v, focused) -> {
                card.setBackground(focused ? outlined(TILE, Color.WHITE, 3) : rounded(TILE, 15));
                card.animate().scaleX(focused ? 1.035f : 1f).scaleY(focused ? 1.035f : 1f).setDuration(120).start();
                card.setElevation(focused ? dp(10) : dp(2));
            });
            return card;
        }
    }

    private void loadPoster(ImageView image, TextView fallback, String address) {
        image.setTag(address);
        Bitmap cached = posterCache.get(address);
        if (cached != null) { image.setImageBitmap(cached); fallback.setVisibility(View.GONE); return; }
        if (!(address.startsWith("http://") || address.startsWith("https://"))) return;
        imageIo.execute(() -> {
            Bitmap bitmap = null;
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) new URL(address).openConnection();
                connection.setConnectTimeout(10000); connection.setReadTimeout(12000);
                connection.setInstanceFollowRedirects(true);
                connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android TV) i-root-tv/0.10.0");
                connection.setRequestProperty("Accept", "image/avif,image/webp,image/*,*/*;q=0.8");
                int status = connection.getResponseCode();
                if (status >= 200 && status < 300) {
                    try (InputStream input = connection.getInputStream();
                         ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
                        byte[] chunk = new byte[16 * 1024];
                        int count;
                        int total = 0;
                        while ((count = input.read(chunk)) != -1) {
                            total += count;
                            if (total > 12 * 1024 * 1024) throw new IllegalStateException("Poster is too large");
                            bytes.write(chunk, 0, count);
                        }
                        byte[] data = bytes.toByteArray();
                        BitmapFactory.Options bounds = new BitmapFactory.Options();
                        bounds.inJustDecodeBounds = true;
                        BitmapFactory.decodeByteArray(data, 0, data.length, bounds);
                        if (bounds.outWidth > 0 && bounds.outHeight > 0) {
                            BitmapFactory.Options sample = new BitmapFactory.Options();
                            sample.inSampleSize = Math.max(1, Math.min(bounds.outWidth / 420, bounds.outHeight / 640));
                            bitmap = BitmapFactory.decodeByteArray(data, 0, data.length, sample);
                        }
                    }
                }
            } catch (Exception ignored) { }
            finally { if (connection != null) connection.disconnect(); }
            Bitmap ready = bitmap;
            if (ready == null) return;
            posterCache.put(address, ready);
            runOnUiThread(() -> {
                if (address.equals(image.getTag())) { image.setImageBitmap(ready); fallback.setVisibility(View.GONE); }
            });
        });
    }

    private int posterColor(MediaCatalog.Entry entry) {
        int h = Math.abs(entry.name.hashCode());
        int[] colors = {0xFF48267C, 0xFF62309A, 0xFF7B3DB7, 0xFF3E245F, 0xFF8C4BD1};
        return colors[h % colors.length];
    }

    private boolean isFavorite(MediaCatalog.Entry entry) {
        return appPrefs.getStringSet("favorites", new HashSet<>()).contains(favoriteKey(entry));
    }

    private void toggleFavorite(MediaCatalog.Entry entry, Button favoriteButton) {
        Set<String> favorites = new HashSet<>(appPrefs.getStringSet("favorites", new HashSet<>()));
        String key = favoriteKey(entry);
        if (!favorites.add(key)) favorites.remove(key);
        appPrefs.edit().putStringSet("favorites", favorites).apply();
        boolean isSaved = favorites.contains(key);
        favoriteButton.setText(isSaved ? "★" : "☆");
        favoriteButton.setTextColor(isSaved ? MINT : Color.WHITE);
        if ("favorites".equals(currentSection)) filterEntries();
    }

    private String favoriteKey(MediaCatalog.Entry entry) { return entry.kind + ":" + entry.id; }

    // CATEGORY ADAPTER ------------------------------------------------------
    private class CategoryAdapter extends BaseAdapter {
        private final Context context; private final List<String> names; private final List<String> ids;
        CategoryAdapter(Context context, List<String> names, List<String> ids) { this.context = context; this.names = names; this.ids = ids; }
        @Override public int getCount() { return names.size(); }
        @Override public Object getItem(int position) { return names.get(position); }
        @Override public long getItemId(int position) { return position; }
        @Override public boolean isEnabled(int position) { return !CATEGORY_DIVIDER.equals(ids.get(position)); }
        @Override public View getView(int position, View convertView, ViewGroup parent) {
            if (CATEGORY_DIVIDER.equals(ids.get(position))) {
                View divider = new View(context);
                divider.setBackgroundColor(0xFF493568);
                divider.setFocusable(false); divider.setEnabled(false);
                divider.setLayoutParams(new android.widget.AbsListView.LayoutParams(-1, dp(1)));
                return divider;
            }
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            row.setPadding(dp(9), dp(3), dp(7), dp(3));
            String id = ids.get(position);
            TextView label = text(names.get(position), 12, Color.WHITE, CATEGORY_RECENT.equals(id)
                    || CATEGORY_FAVORITES.equals(id) || "all".equals(id));
            label.setSingleLine(true);
            label.setEllipsize(android.text.TextUtils.TruncateAt.END);
            row.addView(label, new LinearLayout.LayoutParams(0, dp(38), 1));
            int count;
            if (CATEGORY_RECENT.equals(id)) count = recentEntriesInCurrentSection().size();
            else if (CATEGORY_FAVORITES.equals(id)) {
                count = 0; for (MediaCatalog.Entry entry : allSectionEntries) if (isFavorite(entry)) count++;
            } else if ("all".equals(id)) count = allSectionEntries.size();
            else count = countItemsInCategory(id);
            TextView total = text(String.valueOf(count), 10, MINT, true);
            total.setGravity(Gravity.CENTER);
            row.addView(total, new LinearLayout.LayoutParams(dp(28), dp(34)));
            row.setMinimumHeight(dp(42));
            row.setFocusable(false);
            row.setBackgroundColor(Color.TRANSPARENT);
            return row;
        }
    }

    private int countItemsInCategory(String id) {
        int count = 0;
        for (MediaCatalog.Entry entry : allSectionEntries) if (id.equals(entry.categoryId)) count++;
        return count;
    }

    // HOME TILE ICON --------------------------------------------------------
    private static class TileIcon extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final String kind;
        TileIcon(Context context, String kind) { super(context); this.kind = kind; setLayerType(View.LAYER_TYPE_SOFTWARE, null); }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth(), h = getHeight();
            paint.setColor(Color.WHITE); paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(Math.max(3, w * .055f));
            paint.setStrokeCap(Paint.Cap.ROUND); paint.setStrokeJoin(Paint.Join.ROUND);
            float l = w * .12f, r = w * .88f, t = h * .13f, b = h * .72f;
            if (MediaCatalog.LIVE.equals(kind)) {
                canvas.drawRoundRect(l, t, r, b, 8, 8, paint);
                canvas.drawLine(w*.38f,b+8,w*.62f,b+8,paint); canvas.drawLine(w*.5f,b+8,w*.5f,h*.9f,paint);
                canvas.drawLine(w*.32f,h*.9f,w*.68f,h*.9f,paint);
            } else if (MediaCatalog.MOVIE.equals(kind)) {
                canvas.drawRoundRect(l, h*.28f, r, h*.86f, 8, 8, paint);
                Path clapper = new Path(); clapper.moveTo(l, h*.26f); clapper.lineTo(r, h*.16f); clapper.lineTo(r,h*.34f); clapper.lineTo(l,h*.43f); clapper.close(); canvas.drawPath(clapper, paint);
                canvas.drawLine(w*.36f,h*.5f,w*.36f,h*.72f,paint); canvas.drawLine(w*.36f,h*.5f,w*.57f,h*.61f,paint); canvas.drawLine(w*.57f,h*.61f,w*.36f,h*.72f,paint);
            } else {
                canvas.drawRoundRect(l, t, r, b, 9, 9, paint);
                canvas.drawRoundRect(w*.2f,h*.28f,w*.8f,h*.57f,5,5,paint);
                canvas.drawRoundRect(w*.28f,h*.4f,w*.72f,h*.67f,5,5,paint);
            }
        }
    }

    // COMPONENTS ------------------------------------------------------------
    private ImageView logo(int sizeDp) {
        ImageView image = new ImageView(this);
        image.setImageResource(com.iroot.tvstream.R.drawable.iroot_tv_logo);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        return image;
    }

    private EditText field(String hint, String value, int inputType) {
        EditText input = new EditText(this);
        input.setSingleLine(true); input.setText(value); input.setHint(hint);
        input.setTextSize(15); input.setTextColor(Color.WHITE); input.setHintTextColor(MUTED);
        input.setInputType(inputType); input.setTextDirection(View.TEXT_DIRECTION_LTR);
        input.setPadding(dp(15), 0, dp(15), 0); input.setBackground(rounded(TILE, 12));
        input.setFocusable(true); input.setFocusableInTouchMode(true);
        input.setOnFocusChangeListener((v, focused) -> {
            input.setBackground(focused ? outlined(TILE, MINT, 2) : rounded(TILE, 12));
        });
        return input;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setGravity(Gravity.CENTER_VERTICAL); return t;
    }

    private TextView brandText(int size) {
        TextView t = text("i-root tv", size, Color.WHITE, true);
        SpannableString label = new SpannableString("i-root tv");
        label.setSpan(new ForegroundColorSpan(MINT), 7, 9, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        t.setText(label);
        return t;
    }

    private Button actionButton(String label, int color) {
        Button b = new Button(this); b.setText(label); b.setTextSize(15); b.setAllCaps(false);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD); b.setTextColor(color == MINT ? BG : Color.WHITE);
        b.setBackground(rounded(color, 12)); b.setFocusable(true); b.setFocusableInTouchMode(true);
        b.setOnFocusChangeListener((v, focused) -> {
            b.setBackground(focused ? outlined(color, Color.WHITE, 2) : rounded(color, 12));
            b.animate().scaleX(focused ? 1.04f : 1f).scaleY(focused ? 1.04f : 1f).setDuration(120).start();
            b.setElevation(focused ? dp(8) : dp(2));
            b.setTextColor(focused && color == MINT ? BG : Color.WHITE);
        });
        return b;
    }

    private Button iconButton(String glyph, String description) {
        Button b = actionButton(glyph, TILE); b.setContentDescription(description); b.setTextSize(22); return b;
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }

    private GradientDrawable outlined(int color, int strokeColor, int stroke) {
        GradientDrawable d = rounded(color, 14); d.setStroke(dp(stroke), strokeColor); return d;
    }

    private StateListDrawable posterCardSelector() {
        StateListDrawable selector = new StateListDrawable();
        selector.addState(new int[]{android.R.attr.state_focused}, outlined(TILE, Color.WHITE, 3));
        selector.addState(new int[]{android.R.attr.state_selected}, outlined(TILE, Color.WHITE, 3));
        selector.addState(new int[]{}, rounded(TILE, 15));
        return selector;
    }

    private StateListDrawable categorySelector() {
        StateListDrawable selector = new StateListDrawable();
        selector.addState(new int[]{android.R.attr.state_focused}, outlined(0xFF39215D, MINT, 2));
        selector.addState(new int[]{android.R.attr.state_selected}, outlined(0xFF39215D, MINT, 2));
        selector.addState(new int[]{}, rounded(TILE, 11));
        return selector;
    }

    private GradientDrawable tileGradient(int color, boolean poster) {
        int dark = blend(color, BG, poster ? .58f : .36f);
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{color, dark});
        d.setCornerRadius(dp(poster ? 14 : 20)); return d;
    }

    private int blend(int a, int b, float t) {
        return Color.rgb((int)(Color.red(a)*(1-t)+Color.red(b)*t),
                (int)(Color.green(a)*(1-t)+Color.green(b)*t), (int)(Color.blue(a)*(1-t)+Color.blue(b)*t));
    }

    private void setFocusAnimation(View view, int color) {
        view.setOnFocusChangeListener((v, focused) -> {
            view.setBackground(tileGradient(focused ? blend(color, Color.WHITE, .18f) : color, false));
            if (focused) {
                GradientDrawable d = tileGradient(blend(color, Color.WHITE, .18f), false);
                d.setStroke(dp(3), Color.WHITE); view.setBackground(d);
            }
            view.animate().scaleX(focused ? 1.035f : 1f).scaleY(focused ? 1.035f : 1f).setDuration(130).start();
            view.setElevation(focused ? dp(12) : dp(3));
        });
    }

    private void gap(LinearLayout parent, int height) {
        parent.addView(new View(this), new LinearLayout.LayoutParams(1, dp(height)));
    }

    private String sectionTitle(String section) {
        if (MediaCatalog.LIVE.equals(section)) return "البث المباشر";
        if (MediaCatalog.MOVIE.equals(section)) return "الأفلام";
        if (MediaCatalog.SERIES.equals(section)) return "المسلسلات";
        return "المفضلة";
    }

    private void toast(String message) { Toast.makeText(this, message, Toast.LENGTH_LONG).show(); }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private int focusedPosterPosition(GridView grid) {
        if (grid == null) return -1;
        View focused = grid.findFocus();
        while (focused != null && focused != grid) {
            int position = grid.getPositionForView(focused);
            if (position >= 0 && position < visibleEntries.size()) return position;
            if (!(focused.getParent() instanceof View)) break;
            focused = (View) focused.getParent();
        }
        int selected = grid.getSelectedItemPosition();
        return selected >= 0 && selected < visibleEntries.size() ? selected : -1;
    }

    private boolean movePosterGridByRow(int direction) {
        if (posterGrid == null || visibleEntries.isEmpty()) return false;
        View focused = posterGrid.findFocus();
        if (focused != null && "favorite_toggle".equals(focused.getTag())) return false;
        int position = focusedPosterPosition(posterGrid);
        if (position < 0 || position >= visibleEntries.size()) return false;
        int columns = Math.max(1, posterGrid.getNumColumns());
        int target = position + direction * columns;
        if (direction > 0 && target >= visibleEntries.size()) {
            int rows = (visibleEntries.size() + columns - 1) / columns;
            if (position / columns + 1 >= rows) return false;
            target = visibleEntries.size() - 1;
        }
        if (target < 0 || target >= visibleEntries.size()) return false;
        final int targetPosition = target;
        posterGrid.setSelection(targetPosition);
        posterGrid.smoothScrollToPosition(targetPosition);
        posterGrid.post(() -> {
            if (posterGrid == null) return;
            int index = targetPosition - posterGrid.getFirstVisiblePosition();
            View child = index >= 0 ? posterGrid.getChildAt(index) : null;
            if (child != null && child.isFocusable()) child.requestFocus();
        });
        return true;
    }

    private boolean focusPosterAt(int requestedPosition) {
        if (posterGrid == null || visibleEntries.isEmpty()) return false;
        int position = Math.max(0, Math.min(requestedPosition, visibleEntries.size() - 1));
        posterGrid.setSelection(position);
        posterGrid.smoothScrollToPosition(position);
        posterGrid.post(() -> {
            if (posterGrid == null) return;
            int childIndex = position - posterGrid.getFirstVisiblePosition();
            View child = childIndex >= 0 ? posterGrid.getChildAt(childIndex) : null;
            if (child != null && child.isFocusable()) child.requestFocus();
            else posterGrid.requestFocus();
        });
        return true;
    }

    @Override public boolean dispatchKeyEvent(KeyEvent event) {
        if (adhanShowing && !adhanPromptShowing) {
            if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0
                    && (event.getKeyCode() == KeyEvent.KEYCODE_DPAD_CENTER
                    || event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    || event.getKeyCode() == KeyEvent.KEYCODE_NUMPAD_ENTER))
                showStopAdhanConfirmation();
            return true;
        }
        View posterFocus = posterGrid == null ? null : posterGrid.findFocus();
        boolean favoriteHasFocus = posterFocus != null && "favorite_toggle".equals(posterFocus.getTag());
        if ("content".equals(currentScreen) && posterGrid != null && posterGrid.hasFocus()
                && !favoriteHasFocus && event.getAction() == KeyEvent.ACTION_DOWN
                && (event.getKeyCode() == KeyEvent.KEYCODE_DPAD_UP || event.getKeyCode() == KeyEvent.KEYCODE_DPAD_DOWN)) {
            if (movePosterGridByRow(event.getKeyCode() == KeyEvent.KEYCODE_DPAD_DOWN ? 1 : -1)) return true;
        }
        if ("content".equals(currentScreen) && posterGrid != null && posterGrid.hasFocus() && !favoriteHasFocus
                && event.getAction() == KeyEvent.ACTION_UP && event.getRepeatCount() == 0
                && (event.getKeyCode() == KeyEvent.KEYCODE_DPAD_CENTER || event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                || event.getKeyCode() == KeyEvent.KEYCODE_NUMPAD_ENTER)) {
            int selected = focusedPosterPosition(posterGrid);
            if (selected >= 0 && selected < visibleEntries.size()) {
                selectEntry(visibleEntries.get(selected));
                return true;
            }
        }
        if ("player".equals(currentScreen) && !closeDialogShowing) {
            int key = event.getKeyCode();
            boolean center = key == KeyEvent.KEYCODE_DPAD_CENTER || key == KeyEvent.KEYCODE_ENTER
                    || key == KeyEvent.KEYCODE_NUMPAD_ENTER;
            if (event.getAction() == KeyEvent.ACTION_DOWN) {
                if (key == KeyEvent.KEYCODE_BACK || key == KeyEvent.KEYCODE_ESCAPE) return handlePlayerBack();
                if (playerControlsVisible && playbackSeekBar != null && playbackSeekBar.hasFocus()
                        && (key == KeyEvent.KEYCODE_DPAD_LEFT || key == KeyEvent.KEYCODE_DPAD_RIGHT)
                        && player != null && player.isCurrentMediaItemSeekable()) {
                    long duration = player.getDuration();
                    if (duration > 0 && duration != androidx.media3.common.C.TIME_UNSET) {
                        long base = pendingDpadSeekMs >= 0 ? pendingDpadSeekMs : player.getCurrentPosition();
                        long step = Math.max(10_000L, duration / 20L);
                        long delta = key == KeyEvent.KEYCODE_DPAD_RIGHT ? step : -step;
                        pendingDpadSeekMs = Math.max(0L, Math.min(duration, base + delta));
                        updateDpadSeekPreview(duration);
                        schedulePlayerControlsHide();
                        return true;
                    }
                }
                if (center && event.getRepeatCount() == 0) {
                    if (awaitingAdhanResume) {
                        awaitingAdhanResume = false;
                        player.play();
                        showPlayerControls(false);
                        consumedPlayerCenterUp = true;
                        return true;
                    }
                    if (!playerControlsVisible || playerButtonsRow == null || !playerButtonsRow.hasFocus()) {
                        consumedPlayerCenterUp = true;
                        showPlayerControls(true);
                        return true;
                    }
                    schedulePlayerControlsHide();
                } else if (playerControlsVisible && (key == KeyEvent.KEYCODE_DPAD_LEFT || key == KeyEvent.KEYCODE_DPAD_RIGHT
                        || key == KeyEvent.KEYCODE_DPAD_UP || key == KeyEvent.KEYCODE_DPAD_DOWN)) {
                    schedulePlayerControlsHide();
                }
            } else if (event.getAction() == KeyEvent.ACTION_UP
                    && (key == KeyEvent.KEYCODE_DPAD_LEFT || key == KeyEvent.KEYCODE_DPAD_RIGHT)
                    && pendingDpadSeekMs >= 0) {
                long target = pendingDpadSeekMs;
                pendingDpadSeekMs = -1L;
                if (player != null && player.isCurrentMediaItemSeekable()) {
                    player.seekTo(target);
                    updatePlaybackProgress();
                    schedulePlayerControlsHide();
                }
                return true;
            } else if (event.getAction() == KeyEvent.ACTION_UP && center) {
                if (consumedPlayerCenterUp) {
                    consumedPlayerCenterUp = false;
                    return true;
                }
                if (playerControlsVisible) {
                    View focused = getCurrentFocus();
                    View top = focused;
                    while (top != null && top != playerControls && top != playerButtonsRow) {
                        if (!(top.getParent() instanceof View)) break;
                        top = (View) top.getParent();
                    }
                    if (focused != null && top == playerButtonsRow) {
                        focused.performClick();
                        schedulePlayerControlsHide();
                        return true;
                    }
                    if (playerView.hasFocus()) {
                        consumedPlayerCenterUp = true;
                        showPlayerControls(true);
                        return true;
                    }
                }
            }
        }
        if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0
                && "content".equals(currentScreen) && wideLayout && categoryList != null && posterGrid != null) {
            int key = event.getKeyCode();
            if ((key == KeyEvent.KEYCODE_DPAD_RIGHT || key == KeyEvent.KEYCODE_DPAD_LEFT) && categoryList.hasFocus()) {
                int selected = posterGrid.getSelectedItemPosition();
                return focusPosterAt(selected < 0 ? 0 : selected) || super.dispatchKeyEvent(event);
            }
            if (key == KeyEvent.KEYCODE_DPAD_LEFT && posterGrid.hasFocus()) {
                int selected = posterGrid.getSelectedItemPosition();
                int columns = Math.max(1, posterGrid.getNumColumns());
                if (selected >= 0 && selected % columns == 0) {
                    categoryList.requestFocus();
                    return true;
                }
            }
        }
        return super.dispatchKeyEvent(event);
    }

    @Override public void onBackPressed() {
        if (adhanShowing && !adhanPromptShowing) return;
        if ("player".equals(currentScreen)) { handlePlayerBack(); return; }
        if ("details".equals(currentScreen)) { rebuildContent(); return; }
        if ("prayerSettings".equals(currentScreen)) {
            if (initialPrayerSetup) { initialPrayerSetup = false; showHome(vault.load()); }
            else showSettings();
            return;
        }
        if ("adhanSettings".equals(currentScreen)) { showPrayerSettings(adhanSettingsWasInitial); return; }
        if ("login".equals(currentScreen) && editingAccount) { cancelAccountEdit(); return; }
        if ("settings".equals(currentScreen)) { returnFromSettings(); return; }
        if ("content".equals(currentScreen)) {
            showHome(vault.load()); return;
        }
        if ("home".equals(currentScreen)) { showExitConfirmation(); return; }
        super.onBackPressed();
    }

    private void showExitConfirmation() {
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("الخروج من البرنامج؟")
                .setMessage("هل تريد الخروج من i-root tv؟")
                .setNegativeButton("لا", null)
                .setPositiveButton("نعم، خروج", (d, which) -> finish())
                .create();
        dialog.setOnShowListener(d -> {
            Button stay = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
            if (stay != null) stay.requestFocus();
        });
        dialog.show();
    }

    private String previousScreen = "content";

    @Override protected void onSaveInstanceState(Bundle out) {
        out.putString("play_url", currentUrl); out.putString("play_title", currentTitle);
        super.onSaveInstanceState(out);
    }

    @Override protected void onDestroy() {
        saveCurrentPlaybackPosition(true);
        playerUiHandler.removeCallbacks(savePlaybackPositionTask);
        playerUiHandler.removeCallbacks(hidePlayerControlsTask);
        playerUiHandler.removeCallbacks(updatePlaybackProgressTask);
        playerUiHandler.removeCallbacks(nextAdhanSceneTask);
        if (adhanShowing) hidePrayerAdhan();
        if (player != null) player.release();
        io.shutdownNow(); imageIo.shutdownNow();
        super.onDestroy();
    }

}
