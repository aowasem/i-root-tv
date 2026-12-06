package com.iroot.tvstream;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.media3.common.MediaItem;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private static final int BG = Color.rgb(9, 14, 24);
    private static final int SURFACE = Color.rgb(19, 27, 42);
    private static final int SURFACE_2 = Color.rgb(28, 39, 58);
    private static final int ACCENT = Color.rgb(64, 220, 175);
    private static final int MUTED = Color.rgb(165, 180, 198);

    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final List<MediaCatalog.Entry> visibleEntries = new ArrayList<>();
    private final List<MediaCatalog.Category> visibleCategories = new ArrayList<>();
    private CredentialVault vault;
    private android.content.SharedPreferences appPrefs;
    private ExoPlayer player;
    private PlayerView playerView;
    private FrameLayout inlinePlayerHost;
    private LinearLayout root;
    private LinearLayout contentListPanel;
    private ListView listView;
    private EntryAdapter adapter;
    private Spinner categorySpinner;
    private EditText searchBox;
    private TextView accountStatus, nowPlaying;
    private TextView sectionTitle, resultsCount;
    private final Map<String, Button> navTabs = new HashMap<>();
    private XtreamClient client;
    private MediaCatalog catalog;
    private String currentSection = MediaCatalog.LIVE;
    private String currentTitle = "";
    private String currentUrl = "";
    private boolean connected = false;
    private boolean connecting = false;
    private boolean wideLayout = false;

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        vault = new CredentialVault(this);
        appPrefs = getSharedPreferences("streamhub", MODE_PRIVATE);
        player = new ExoPlayer.Builder(this).build();
        playerView = new PlayerView(this);
        playerView.setPlayer(player);
        playerView.setUseController(true);
        playerView.setBackgroundColor(Color.BLACK);
        player.addListener(new Player.Listener() {
            @Override public void onPlayerError(PlaybackException error) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this,
                        "تعذر تشغيل البث. قد تكون صيغة القناة غير متاحة أو الرابط منتهي الصلاحية.", Toast.LENGTH_LONG).show());
            }
        });

        JSONObject savedAccount = vault.load();
        if (savedAccount != null) {
            showLoading();
            connect(savedAccount.optString("server"), savedAccount.optString("username"), savedAccount.optString("password"), false);
        }
        else showLogin(null);

        if (saved != null) {
            currentUrl = saved.getString("play_url", "");
            currentTitle = saved.getString("play_title", "");
        }
    }

    private void showLoading() {
        LinearLayout loading = new LinearLayout(this);
        loading.setOrientation(LinearLayout.VERTICAL);
        loading.setGravity(Gravity.CENTER);
        loading.setBackgroundColor(BG);
        TextView logo = text("STREAMHUB", 30, ACCENT, true);
        logo.setGravity(Gravity.CENTER);
        loading.addView(logo, new LinearLayout.LayoutParams(-1, dp(54)));
        TextView message = text("جارٍ الاتصال وتحميل اشتراكك…", 15, MUTED, false);
        message.setGravity(Gravity.CENTER);
        loading.addView(message, new LinearLayout.LayoutParams(-1, dp(42)));
        setContentView(loading);
    }

    private void showLogin(JSONObject previous) {
        connected = false;
        ViewGroup playerParent = (ViewGroup) playerView.getParent();
        if (playerParent != null) playerParent.removeView(playerView);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(20), dp(24), dp(20), dp(24));
        root.setBackgroundColor(BG);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, -1));
        LinearLayout center = new LinearLayout(this);
        center.setGravity(Gravity.CENTER);
        center.setOrientation(LinearLayout.VERTICAL);
        center.setPadding(dp(12), dp(18), dp(12), dp(18));
        scroll.addView(center, new ScrollView.LayoutParams(-1, -1));

        TextView logo = text("STREAMHUB", 32, ACCENT, true);
        logo.setGravity(Gravity.CENTER);
        center.addView(logo, new LinearLayout.LayoutParams(-1, dp(48)));
        TextView tagline = text("مشاهدة أسهل لكل محتواك", 16, MUTED, false);
        tagline.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams tagp = new LinearLayout.LayoutParams(-1, dp(34));
        tagp.bottomMargin = dp(18);
        center.addView(tagline, tagp);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(22), dp(22), dp(22), dp(22));
        card.setBackground(rounded(SURFACE, 24));
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(Math.min(dp(540), getResources().getDisplayMetrics().widthPixels - dp(32)), -2);
        center.addView(card, cp);
        TextView heading = text("تسجيل الدخول", 24, Color.WHITE, true);
        card.addView(heading);
        TextView hint = text("أدخل بيانات الاشتراك من مزود الخدمة", 14, MUTED, false);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2);
        hp.topMargin = dp(4); hp.bottomMargin = dp(18);
        card.addView(hint, hp);

        String oldServer = "https://2mtv.co:8080", oldUser = "", oldPass = "";
        JSONObject stored = previous != null ? previous : vault.load();
        if (stored != null) {
            oldServer = stored.optString("server", oldServer);
            oldUser = stored.optString("username", "");
            oldPass = stored.optString("password", "");
        }
        EditText server = field("عنوان السيرفر / Portal URL", oldServer, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        EditText username = field("اسم المستخدم", oldUser, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
        EditText password = field("كلمة المرور", oldPass, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        card.addView(server); addGap(card, 10); card.addView(username); addGap(card, 10); card.addView(password);

        CheckBox showPassword = new CheckBox(this);
        showPassword.setText("إظهار كلمة المرور");
        showPassword.setTextColor(MUTED);
        showPassword.setButtonTintList(ColorStateList.valueOf(ACCENT));
        LinearLayout.LayoutParams showp = new LinearLayout.LayoutParams(-2, dp(46));
        showp.topMargin = dp(3);
        card.addView(showPassword, showp);
        showPassword.setOnCheckedChangeListener((button, checked) -> {
            int cursor = password.getSelectionStart();
            password.setInputType(InputType.TYPE_CLASS_TEXT | (checked ? InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD : InputType.TYPE_TEXT_VARIATION_PASSWORD));
            password.setSelection(Math.max(0, Math.min(cursor, password.length())));
        });

        TextView loginStatus = text("بيانات الدخول تُحفظ مشفرة على هذا الجهاز فقط", 12, MUTED, false);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.topMargin = dp(7); sp.bottomMargin = dp(12);
        card.addView(loginStatus, sp);
        Button login = button("اتصال وتحميل المحتوى");
        card.addView(login, new LinearLayout.LayoutParams(-1, dp(54)));
        login.setOnClickListener(v -> {
            String s = server.getText().toString().trim();
            String u = username.getText().toString().trim();
            String p = password.getText().toString();
            if (!(s.startsWith("https://") || s.startsWith("http://")) || u.isEmpty() || p.isEmpty()) {
                loginStatus.setText("اكتب رابط السيرفر واسم المستخدم وكلمة المرور");
                loginStatus.setTextColor(0xFFFF9A91);
                return;
            }
            connect(s, u, p, true, login, loginStatus);
        });
        setContentView(root);
        login.requestFocus();
    }

    private void connect(String server, String username, String password, boolean save,
                         Button button, TextView status) {
        connectInternal(server, username, password, save, button, status);
    }

    private void connect(String server, String username, String password, boolean save) {
        connectInternal(server, username, password, save, null, null);
    }

    private void connectInternal(String server, String username, String password, boolean save,
                                 Button button, TextView status) {
        if (connecting) return;
        connecting = true;
        if (button != null) { button.setEnabled(false); button.setText("جارٍ الاتصال…"); }
        if (status != null) { status.setText("نتحقق من الحساب ونحمّل القوائم…"); status.setTextColor(MUTED); }
        String s = server, u = username, p = password;
        io.execute(() -> {
            try {
                XtreamClient newClient = new XtreamClient(s, u, p);
                JSONObject account = newClient.authenticate();
                MediaCatalog newCatalog = newClient.loadCatalog();
                if (save) vault.save(s, u, p);
                runOnUiThread(() -> {
                    connecting = false; client = newClient; catalog = newCatalog; connected = true;
                    showHome(account);
                });
            } catch (Exception error) {
                runOnUiThread(() -> {
                    connecting = false;
                    if (button != null) { button.setEnabled(true); button.setText("اتصال وتحميل المحتوى"); }
                    if (status != null) {
                        status.setText(error.getMessage() == null ? "تعذر الاتصال بالخادم" : error.getMessage());
                        status.setTextColor(0xFFFF9A91);
                    }
                    if (button == null) showLogin(null);
                });
            }
        });
    }

    private void showHome(JSONObject account) {
        ViewGroup playerParent = (ViewGroup) playerView.getParent();
        if (playerParent != null) playerParent.removeView(playerView);
        wideLayout = getResources().getConfiguration().screenWidthDp >= 850;
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(14), dp(18), dp(14));
        root.setBackgroundColor(BG);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView brand = text("STREAMHUB", 22, ACCENT, true);
        header.addView(brand, new LinearLayout.LayoutParams(0, dp(42), 1));
        String user = account.optJSONObject("user_info") == null ? "متصل" : account.optJSONObject("user_info").optString("username", "متصل");
        accountStatus = text("●  " + user, 13, MUTED, false);
        accountStatus.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
        header.addView(accountStatus, new LinearLayout.LayoutParams(0, dp(42), 1));
        Button change = smallButton("الحساب");
        header.addView(change);
        change.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("إدارة الحساب")
                .setItems(new String[]{"إعادة تحميل القوائم", "تغيير الحساب"}, (d, which) -> {
                    if (which == 0) connect(vault.load().optString("server"), vault.load().optString("username"), vault.load().optString("password"), false);
                    else { JSONObject old = vault.load(); vault.clear(); showLogin(old); }
                }).show());
        root.addView(header);

        LinearLayout tabs = new LinearLayout(this);
        tabs.setGravity(Gravity.CENTER_VERTICAL);
        tabs.setPadding(0, dp(10), 0, dp(10));
        addTab(tabs, "مباشر", MediaCatalog.LIVE);
        addTab(tabs, "أفلام", MediaCatalog.MOVIE);
        addTab(tabs, "مسلسلات", MediaCatalog.SERIES);
        addTab(tabs, "المفضلة", "favorites");
        root.addView(tabs);

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, 0, 1);
        root.addView(body, bp);

        contentListPanel = new LinearLayout(this);
        contentListPanel.setOrientation(LinearLayout.VERTICAL);
        contentListPanel.setPadding(dp(12), dp(10), dp(12), dp(10));
        contentListPanel.setBackground(rounded(SURFACE, 18));
        LinearLayout.LayoutParams listParams = new LinearLayout.LayoutParams(wideLayout ? 0 : -1, -1, wideLayout ? 0.48f : 1f);
        body.addView(contentListPanel, listParams);

        LinearLayout filterRow = new LinearLayout(this);
        filterRow.setGravity(Gravity.CENTER_VERTICAL);
        categorySpinner = new Spinner(this);
        categorySpinner.setBackground(rounded(SURFACE_2, 12));
        filterRow.addView(categorySpinner, new LinearLayout.LayoutParams(0, dp(48), 0.42f));
        searchBox = field("بحث بالاسم", "", InputType.TYPE_CLASS_TEXT);
        LinearLayout.LayoutParams searchP = new LinearLayout.LayoutParams(0, dp(48), 0.58f);
        searchP.leftMargin = dp(8);
        filterRow.addView(searchBox, searchP);
        contentListPanel.addView(filterRow);

        sectionTitle = text("القنوات المباشرة", 18, Color.WHITE, true);
        LinearLayout.LayoutParams titleP = new LinearLayout.LayoutParams(-1, dp(34));
        titleP.topMargin = dp(4);
        contentListPanel.addView(sectionTitle, titleP);
        resultsCount = text("اختَر محتوى للبدء", 12, MUTED, false);
        LinearLayout.LayoutParams countP = new LinearLayout.LayoutParams(-1, dp(36));
        contentListPanel.addView(resultsCount, countP);
        listView = new ListView(this);
        listView.setDivider(null);
        listView.setCacheColorHint(Color.TRANSPARENT);
        listView.setSelector(android.R.color.transparent);
        contentListPanel.addView(listView, new LinearLayout.LayoutParams(-1, 0, 1));
        adapter = new EntryAdapter(this);
        listView.setAdapter(adapter);
        listView.setOnItemClickListener((parent, view, position, id) -> {
            MediaCatalog.Entry entry = visibleEntries.get(position);
            if (MediaCatalog.SERIES.equals(entry.kind)) loadEpisodes(entry);
            else startPlayback(entry, entry.name, client.playbackUrl(entry));
        });
        searchBox.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { refreshEntries(); }
            @Override public void afterTextChanged(Editable e) { }
        });
        categorySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) { refreshEntries(); }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });

        inlinePlayerHost = new FrameLayout(this);
        inlinePlayerHost.setBackground(rounded(Color.BLACK, 18));
        LinearLayout.LayoutParams playerParams = new LinearLayout.LayoutParams(0, -1, 0.52f);
        playerParams.leftMargin = dp(14);
        body.addView(inlinePlayerHost, playerParams);
        inlinePlayerHost.addView(playerView, new FrameLayout.LayoutParams(-1, -1));
        nowPlaying = text("ابدأ باختيار قسم ثم قناة أو فيلم", 16, MUTED, false);
        nowPlaying.setGravity(Gravity.CENTER);
        inlinePlayerHost.addView(nowPlaying, new FrameLayout.LayoutParams(-1, -1));
        playerView.setVisibility(View.GONE);

        setContentView(root);
        setSection(MediaCatalog.LIVE);
        if (!wideLayout) inlinePlayerHost.setVisibility(View.GONE);
    }

    private void addTab(LinearLayout tabs, String label, String section) {
        Button b = smallButton(label);
        navTabs.put(section, b);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(44), 1);
        p.setMargins(dp(3), 0, dp(3), 0);
        tabs.addView(b, p);
        b.setOnClickListener(v -> setSection(section));
    }

    private void setSection(String section) {
        currentSection = section;
        String title = "favorites".equals(section) ? "المفضلة" : MediaCatalog.LIVE.equals(section) ? "القنوات المباشرة" : MediaCatalog.MOVIE.equals(section) ? "الأفلام" : "المسلسلات";
        if (sectionTitle != null) sectionTitle.setText(title);
        for (Map.Entry<String, Button> tab : navTabs.entrySet()) {
            boolean selected = tab.getKey().equals(section);
            tab.getValue().setTextColor(selected ? BG : Color.WHITE);
            tab.getValue().setBackground(rounded(selected ? ACCENT : SURFACE_2, 12));
        }
        searchBox.setText("");
        visibleCategories.clear();
        if (catalog != null) {
            if (MediaCatalog.LIVE.equals(section)) visibleCategories.addAll(catalog.liveCategories);
            else if (MediaCatalog.MOVIE.equals(section)) visibleCategories.addAll(catalog.movieCategories);
            else if (MediaCatalog.SERIES.equals(section)) visibleCategories.addAll(catalog.seriesCategories);
        }
        List<String> labels = new ArrayList<>();
        labels.add("كل التصنيفات");
        for (MediaCatalog.Category c : visibleCategories) labels.add(c.name);
        android.widget.ArrayAdapter<String> categoriesAdapter = new android.widget.ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_item, labels) {
            @Override public View getView(int position, View convertView, ViewGroup parent) {
                TextView t = (TextView) super.getView(position, convertView, parent);
                t.setTextColor(Color.WHITE); t.setTextSize(14); t.setPadding(dp(10), 0, dp(8), 0);
                return t;
            }
            @Override public View getDropDownView(int position, View convertView, ViewGroup parent) {
                TextView t = (TextView) super.getDropDownView(position, convertView, parent);
                t.setTextColor(Color.WHITE); t.setBackgroundColor(SURFACE_2); t.setPadding(dp(12), dp(12), dp(12), dp(12));
                return t;
            }
        };
        categoriesAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(categoriesAdapter);
        refreshEntries();
    }

    private void refreshEntries() {
        if (catalog == null || listView == null) return;
        visibleEntries.clear();
        Set<String> favs = appPrefs.getStringSet("favorites", new HashSet<>());
        String query = searchBox == null ? "" : searchBox.getText().toString().trim().toLowerCase();
        int selected = categorySpinner == null ? 0 : categorySpinner.getSelectedItemPosition();
        List<MediaCatalog.Entry> source;
        if ("favorites".equals(currentSection)) {
            source = new ArrayList<>();
            addFavorites(source, catalog.live, favs); addFavorites(source, catalog.movies, favs); addFavorites(source, catalog.series, favs);
        } else if (MediaCatalog.MOVIE.equals(currentSection)) source = catalog.movies;
        else if (MediaCatalog.SERIES.equals(currentSection)) source = catalog.series;
        else source = catalog.live;
        for (MediaCatalog.Entry e : source) {
            if (selected > 0 && selected <= visibleCategories.size() && !visibleCategories.get(selected - 1).id.equals(e.categoryId)) continue;
            if (!query.isEmpty() && !e.name.toLowerCase().contains(query)) continue;
            visibleEntries.add(e);
        }
        if (adapter != null) adapter.notifyDataSetChanged();
        if (resultsCount != null) resultsCount.setText(visibleEntries.size() + " عنصر");
    }

    private void addFavorites(List<MediaCatalog.Entry> to, List<MediaCatalog.Entry> from, Set<String> favs) {
        for (MediaCatalog.Entry e : from) if (favs.contains(favoriteKey(e))) to.add(e);
    }

    private void loadEpisodes(MediaCatalog.Entry series) {
        Toast.makeText(this, "جارٍ تحميل الحلقات…", Toast.LENGTH_SHORT).show();
        io.execute(() -> {
            try {
                List<MediaCatalog.Episode> episodes = client.seriesEpisodes(series.id);
                runOnUiThread(() -> {
                    if (episodes.isEmpty()) { Toast.makeText(this, "لا توجد حلقات متاحة لهذا المسلسل", Toast.LENGTH_LONG).show(); return; }
                    String[] labels = new String[episodes.size()];
                    for (int i = 0; i < episodes.size(); i++) {
                        MediaCatalog.Episode e = episodes.get(i);
                        labels[i] = "موسم " + e.season + "  •  " + e.name;
                    }
                    new AlertDialog.Builder(this).setTitle(series.name).setItems(labels, (d, which) -> {
                        MediaCatalog.Episode episode = episodes.get(which);
                        startPlayback(null, series.name + " — " + episode.name, client.episodeUrl(episode));
                    }).setNegativeButton("إغلاق", null).show();
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "تعذر تحميل حلقات المسلسل", Toast.LENGTH_LONG).show());
            }
        });
    }

    private void startPlayback(MediaCatalog.Entry entry, String title, String url) {
        currentUrl = url; currentTitle = title;
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        player.setMediaItem(MediaItem.fromUri(url)); player.prepare(); player.play();
        if (wideLayout && connected) {
            ViewGroup oldParent = (ViewGroup) playerView.getParent();
            if (oldParent != null) oldParent.removeView(playerView);
            inlinePlayerHost.removeAllViews();
            inlinePlayerHost.addView(playerView, new FrameLayout.LayoutParams(-1, -1));
            nowPlaying.setText("▶  " + title);
            nowPlaying.setTextColor(Color.WHITE);
            playerView.setVisibility(View.VISIBLE);
            inlinePlayerHost.removeView(nowPlaying);
            TextView overlay = text(title, 16, Color.WHITE, true);
            overlay.setBackground(rounded(0xB9000000, 10));
            overlay.setPadding(dp(12), dp(8), dp(12), dp(8));
            FrameLayout.LayoutParams op = new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM);
            op.setMargins(dp(10), 0, dp(10), dp(10)); inlinePlayerHost.addView(overlay, op);
        } else showFullPlayer(title);
    }

    private void showFullPlayer(String title) {
        FrameLayout full = new FrameLayout(this);
        full.setBackgroundColor(Color.BLACK);
        ViewGroup parent = (ViewGroup) playerView.getParent();
        if (parent != null) parent.removeView(playerView);
        full.addView(playerView, new FrameLayout.LayoutParams(-1, -1));
        TextView label = text(title, 17, Color.WHITE, true);
        label.setPadding(dp(16), dp(12), dp(16), dp(12));
        label.setBackground(rounded(0xA9000000, 12));
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-1, -2, Gravity.TOP);
        lp.setMargins(dp(12), dp(12), dp(12), 0); full.addView(label, lp);
        setContentView(full);
        playerView.requestFocus();
    }

    private void returnToHome() {
        if (connected && root != null) {
            ViewGroup parent = (ViewGroup) playerView.getParent();
            if (parent != null) parent.removeView(playerView);
            if (wideLayout && inlinePlayerHost != null) {
                inlinePlayerHost.removeAllViews();
                inlinePlayerHost.addView(playerView, new FrameLayout.LayoutParams(-1, -1));
                if (player.isPlaying()) {
                    TextView overlay = text("▶  " + currentTitle, 16, Color.WHITE, true);
                    overlay.setPadding(dp(12), dp(8), dp(12), dp(8));
                    overlay.setBackground(rounded(0xB9000000, 10));
                    FrameLayout.LayoutParams op = new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM);
                    op.setMargins(dp(10), 0, dp(10), dp(10)); inlinePlayerHost.addView(overlay, op);
                } else {
                    nowPlaying = text("ابدأ باختيار قسم ثم قناة أو فيلم", 16, MUTED, false);
                    nowPlaying.setGravity(Gravity.CENTER); inlinePlayerHost.addView(nowPlaying, new FrameLayout.LayoutParams(-1, -1));
                }
            } else {
                player.pause();
                getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                playerView.setVisibility(View.GONE);
                setContentView(root);
            }
        }
    }

    private String favoriteKey(MediaCatalog.Entry e) { return e.kind + ":" + e.id; }

    private void toggleFavorite(MediaCatalog.Entry entry) {
        Set<String> favorites = new HashSet<>(appPrefs.getStringSet("favorites", new HashSet<>()));
        String key = favoriteKey(entry);
        if (!favorites.add(key)) favorites.remove(key);
        appPrefs.edit().putStringSet("favorites", favorites).apply();
        refreshEntries();
    }

    private class EntryAdapter extends BaseAdapter {
        private final Context context;
        EntryAdapter(Context context) { this.context = context; }
        @Override public int getCount() { return visibleEntries.size(); }
        @Override public Object getItem(int position) { return visibleEntries.get(position); }
        @Override public long getItemId(int position) { return position; }
        @Override public View getView(int position, View convertView, ViewGroup parent) {
            MediaCatalog.Entry e = visibleEntries.get(position);
            LinearLayout row = new LinearLayout(context);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(10), dp(7), dp(7), dp(7));
            row.setBackground(rounded(SURFACE_2, 14));
            row.setFocusable(true); row.setClickable(true);
            TextView avatar = text(e.name.isEmpty() ? "•" : e.name.substring(0, 1).toUpperCase(), 18, BG, true);
            avatar.setGravity(Gravity.CENTER); avatar.setBackground(rounded(ACCENT, 12));
            row.addView(avatar, new LinearLayout.LayoutParams(dp(42), dp(42)));
            LinearLayout labels = new LinearLayout(context); labels.setOrientation(LinearLayout.VERTICAL);
            labels.setPadding(dp(10), 0, dp(3), 0);
            LinearLayout.LayoutParams labelp = new LinearLayout.LayoutParams(0, -2, 1);
            TextView name = text(e.name, 15, Color.WHITE, true);
            TextView meta = text(sectionLabel(e.kind) + " • " + categoryName(e), 12, MUTED, false);
            labels.addView(name); labels.addView(meta);
            row.addView(labels, labelp);
            boolean favorite = appPrefs.getStringSet("favorites", new HashSet<>()).contains(favoriteKey(e));
            Button star = smallButton(favorite ? "★" : "☆");
            star.setTextColor(favorite ? ACCENT : MUTED);
            row.addView(star, new LinearLayout.LayoutParams(dp(44), dp(42)));
            star.setOnClickListener(v -> toggleFavorite(e));
            row.setOnFocusChangeListener((v, focused) -> row.setBackground(rounded(focused ? 0xFF244B48 : SURFACE_2, 14)));
            LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2);
            rp.setMargins(0, dp(3), 0, dp(3)); row.setLayoutParams(rp);
            return row;
        }
    }

    private String categoryName(MediaCatalog.Entry entry) {
        for (MediaCatalog.Category c : visibleCategories) if (c.id.equals(entry.categoryId)) return c.name;
        return "متاح للمشاهدة";
    }

    private String sectionLabel(String kind) {
        if (MediaCatalog.LIVE.equals(kind)) return "مباشر";
        if (MediaCatalog.MOVIE.equals(kind)) return "فيلم";
        return "مسلسل";
    }

    private EditText field(String hint, String value, int inputType) {
        EditText e = new EditText(this);
        e.setSingleLine(true); e.setText(value); e.setHint(hint); e.setTextSize(15);
        e.setTextColor(Color.WHITE); e.setHintTextColor(MUTED); e.setInputType(inputType);
        e.setPadding(dp(14), 0, dp(14), 0); e.setBackground(rounded(SURFACE_2, 12));
        e.setSelectAllOnFocus(false); e.setFocusable(true);
        return e;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setGravity(Gravity.CENTER_VERTICAL);
        return t;
    }

    private Button button(String label) {
        Button b = new Button(this); b.setText(label); b.setTextSize(15); b.setAllCaps(false);
        b.setTextColor(BG); b.setTypeface(Typeface.DEFAULT, Typeface.BOLD); b.setBackground(rounded(ACCENT, 13));
        b.setFocusable(true); return b;
    }

    private Button smallButton(String label) {
        Button b = new Button(this); b.setText(label); b.setTextSize(13); b.setAllCaps(false);
        b.setTextColor(Color.WHITE); b.setBackground(rounded(SURFACE_2, 12)); b.setFocusable(true);
        b.setPadding(dp(5), 0, dp(5), 0);
        b.setOnFocusChangeListener((v, focused) -> b.setBackground(rounded(focused ? 0xFF244B48 : SURFACE_2, 12)));
        return b;
    }

    private void addGap(LinearLayout parent, int height) {
        View gap = new View(this); parent.addView(gap, new LinearLayout.LayoutParams(1, dp(height)));
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override public void onBackPressed() {
        if (connected && root != null && getContentView() != root) {
            returnToHome();
            return;
        }
        if (player != null && player.isPlaying()) player.pause();
        super.onBackPressed();
    }

    private View getContentView() {
        return ((ViewGroup) findViewById(android.R.id.content)).getChildAt(0);
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        out.putString("play_url", currentUrl); out.putString("play_title", currentTitle);
        super.onSaveInstanceState(out);
    }

    @Override protected void onDestroy() {
        if (player != null) player.release();
        io.shutdownNow();
        super.onDestroy();
    }
}
