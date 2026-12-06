package com.iroot.tvstream;

import android.net.Uri;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

final class XtreamClient {
    private final String base, username, password, liveExtension;

    XtreamClient(String server, String username, String password, String liveExtension) {
        String cleaned = server.trim();
        while (cleaned.endsWith("/")) cleaned = cleaned.substring(0, cleaned.length() - 1);
        this.base = cleaned;
        this.username = username;
        this.password = password;
        this.liveExtension = "m3u8".equalsIgnoreCase(liveExtension) ? "m3u8" : "ts";
    }

    JSONObject authenticate() throws Exception {
        JSONObject root = request(null, null, null);
        JSONObject info = root.optJSONObject("user_info");
        if (info == null) throw new IllegalStateException("رد الخادم غير متوافق مع Xtream Codes");
        Object auth = info.opt("auth");
        boolean valid = "1".equals(String.valueOf(auth)) || Boolean.TRUE.equals(auth);
        if (!valid) throw new IllegalStateException("اسم المستخدم أو كلمة المرور غير صحيحة أو الاشتراك منتهي");
        return root;
    }

    MediaCatalog loadCatalog() throws Exception {
        MediaCatalog catalog = new MediaCatalog();
        loadSection(catalog.liveCategories, catalog.live, "get_live_categories", "get_live_streams", MediaCatalog.LIVE);
        loadSection(catalog.movieCategories, catalog.movies, "get_vod_categories", "get_vod_streams", MediaCatalog.MOVIE);
        loadSection(catalog.seriesCategories, catalog.series, "get_series_categories", "get_series", MediaCatalog.SERIES);
        if (catalog.live.isEmpty() && catalog.movies.isEmpty() && catalog.series.isEmpty()) {
            throw new IllegalStateException("تم تسجيل الدخول لكن الخادم لم يُرجع قنوات أو محتوى");
        }
        return catalog;
    }

    private void loadSection(List<MediaCatalog.Category> categories, List<MediaCatalog.Entry> entries,
                             String categoriesAction, String entriesAction, String kind) {
        try { categories.addAll(categories(categoriesAction)); } catch (Exception ignored) { }
        try { entries.addAll(entries(entriesAction, kind)); } catch (Exception ignored) { }
    }

    MediaCatalog.Details mediaDetails(MediaCatalog.Entry entry) throws Exception {
        boolean series = MediaCatalog.SERIES.equals(entry.kind);
        JSONObject root = request(series ? "get_series_info" : "get_vod_info",
                series ? "series_id" : "vod_id", entry.id);
        MediaCatalog.Details details = new MediaCatalog.Details();
        JSONObject info = root.optJSONObject("info");
        if (info == null) info = root;
        details.plot = firstNonEmpty(info, "plot", "description", "overview");
        details.genre = firstNonEmpty(info, "genre", "category");
        details.director = firstNonEmpty(info, "director");
        details.cast = firstNonEmpty(info, "cast", "actors");
        details.releaseDate = firstNonEmpty(info, "releasedate", "release_date", "releaseDate", "year");
        details.rating = firstNonEmpty(info, "rating", "rating_5based");
        details.cover = resolveImageUrl(firstNonEmpty(info, "movie_image", "cover_big", "cover", "stream_icon"));
        if (!series) return details;

        JSONObject episodesBySeason = root.optJSONObject("episodes");
        if (episodesBySeason == null) return details;
        List<String> seasons = new ArrayList<>();
        Iterator<String> keys = episodesBySeason.keys();
        while (keys.hasNext()) seasons.add(keys.next());
        Collections.sort(seasons, (a, b) -> Integer.compare(seasonNumber(a), seasonNumber(b)));
        for (String season : seasons) {
            JSONArray episodes = episodesBySeason.optJSONArray(season);
            if (episodes == null) continue;
            for (int i = 0; i < episodes.length(); i++) {
                JSONObject episode = episodes.optJSONObject(i);
                if (episode == null) continue;
                String id = string(episode, "id", string(episode, "episode_id", ""));
                if (id.isEmpty()) continue;
                String name = firstNonEmpty(episode, "title", "name");
                if (name.isEmpty()) name = "الحلقة " + (i + 1);
                String ext = string(episode, "container_extension", "mp4");
                int number = integer(episode, "episode_num", i + 1);
                String duration = firstNonEmpty(episode, "duration", "duration_secs");
                JSONObject episodeInfo = episode.optJSONObject("info");
                if (episodeInfo != null) {
                    if (duration.isEmpty()) duration = firstNonEmpty(episodeInfo, "duration", "duration_secs");
                }
                if (duration.matches("\\d+")) duration = formatDuration(duration);
                String icon = firstNonEmpty(episode, "movie_image", "cover", "stream_icon");
                if (icon.isEmpty() && episodeInfo != null) icon = firstNonEmpty(episodeInfo, "movie_image", "cover", "stream_icon");
                details.episodes.add(new MediaCatalog.Episode(id, name, ext, season, number, duration, resolveImageUrl(icon)));
            }
        }
        Collections.sort(details.episodes, Comparator
                .comparingInt((MediaCatalog.Episode e) -> seasonNumber(e.season))
                .thenComparingInt(e -> e.episodeNumber));
        return details;
    }

    private static int integer(JSONObject object, String key, int fallback) {
        Object value = object.opt(key);
        try { return value instanceof Number ? ((Number) value).intValue() : Integer.parseInt(String.valueOf(value)); }
        catch (Exception ignored) { return fallback; }
    }

    private static int seasonNumber(String season) {
        if (season == null) return 0;
        String digits = season.replaceAll("[^0-9]", "");
        try { return digits.isEmpty() ? 0 : Integer.parseInt(digits); }
        catch (Exception ignored) { return 0; }
    }

    private static String formatDuration(String secondsText) {
        try {
            long seconds = Long.parseLong(secondsText);
            long hours = seconds / 3600, minutes = (seconds % 3600) / 60, remainder = seconds % 60;
            return hours > 0 ? String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, remainder)
                    : String.format(Locale.US, "%02d:%02d", minutes, remainder);
        } catch (Exception ignored) { return secondsText; }
    }

    String playbackUrl(MediaCatalog.Entry entry) {
        String path;
        if (MediaCatalog.LIVE.equals(entry.kind)) path = "live/" + segment(username) + "/" + segment(password) + "/" + segment(entry.id) + "." + liveExtension;
        else if (MediaCatalog.MOVIE.equals(entry.kind)) path = "movie/" + segment(username) + "/" + segment(password) + "/" + segment(entry.id) + "." + extension(entry.extension, "mp4");
        else path = "series/" + segment(username) + "/" + segment(password) + "/" + segment(entry.id) + "." + extension(entry.extension, "mp4");
        return base + "/" + path;
    }

    String episodeUrl(MediaCatalog.Episode episode) {
        return base + "/series/" + segment(username) + "/" + segment(password) + "/" + segment(episode.id) + "." + extension(episode.extension, "mp4");
    }

    private List<MediaCatalog.Category> categories(String action) throws Exception {
        JSONArray array = requestArray(action);
        List<MediaCatalog.Category> result = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            JSONObject o = array.optJSONObject(i);
            if (o == null) continue;
            String id = string(o, "category_id", "");
            String name = string(o, "category_name", "غير مصنف");
            if (!id.isEmpty()) result.add(new MediaCatalog.Category(id, name));
        }
        return result;
    }

    private List<MediaCatalog.Entry> entries(String action, String kind) throws Exception {
        JSONArray array = requestArray(action);
        List<MediaCatalog.Entry> result = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            JSONObject o = array.optJSONObject(i);
            if (o == null) continue;
            String idKey = MediaCatalog.SERIES.equals(kind) ? "series_id" : "stream_id";
            String id = string(o, idKey, "");
            if (id.isEmpty()) continue;
            String name = string(o, "name", string(o, "title", "بدون اسم"));
            String categoryId = string(o, "category_id", "");
            String icon = MediaCatalog.SERIES.equals(kind)
                    ? firstNonEmpty(o, "cover_big", "cover", "stream_icon", "icon")
                    : firstNonEmpty(o, "stream_icon", "cover_big", "cover", "icon");
            icon = resolveImageUrl(icon);
            String ext = string(o, "container_extension", "");
            result.add(new MediaCatalog.Entry(kind, id, categoryId, name, icon, ext));
        }
        return result;
    }

    private JSONArray requestArray(String action) throws Exception {
        Object response = requestValue(action, null, null);
        if (response instanceof JSONArray) return (JSONArray) response;
        throw new IllegalStateException("رد القائمة غير متوقع: " + action);
    }

    private JSONObject request(String action, String extraKey, String extraValue) throws Exception {
        Object response = requestValue(action, extraKey, extraValue);
        if (response instanceof JSONObject) return (JSONObject) response;
        throw new IllegalStateException("رد الخادم غير متوقع");
    }

    private Object requestValue(String action, String extraKey, String extraValue) throws Exception {
        Uri.Builder builder = Uri.parse(base + "/player_api.php")
                .buildUpon()
                .appendQueryParameter("username", username)
                .appendQueryParameter("password", password);
        if (action != null) builder.appendQueryParameter("action", action);
        if (extraKey != null) builder.appendQueryParameter(extraKey, extraValue);
        HttpURLConnection connection = (HttpURLConnection) new URL(builder.build().toString()).openConnection();
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(30000);
        connection.setRequestProperty("User-Agent", "i-root-tv/0.4 AndroidTV");
        try {
            int code = connection.getResponseCode();
            if (code < 200 || code >= 300) throw new IllegalStateException("الخادم أعاد HTTP " + code);
            StringBuilder body = new StringBuilder();
            try (InputStream in = connection.getInputStream();
                 BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                char[] buffer = new char[8192];
                int read;
                while ((read = reader.read(buffer)) != -1) body.append(buffer, 0, read);
            }
            String text = body.toString().trim();
            if (text.startsWith("[")) return new JSONArray(text);
            return new JSONObject(text);
        } finally { connection.disconnect(); }
    }

    static String string(JSONObject o, String key, String fallback) {
        Object value = o.opt(key);
        return value == null || JSONObject.NULL.equals(value) ? fallback : String.valueOf(value);
    }

    private static String firstNonEmpty(JSONObject o, String... keys) {
        for (String key : keys) {
            String value = string(o, key, "").trim();
            if (!value.isEmpty() && !"null".equalsIgnoreCase(value)) return value;
        }
        return "";
    }

    private String resolveImageUrl(String image) {
        if (image == null || image.trim().isEmpty()) return "";
        String value = image.trim();
        if (value.startsWith("https://") || value.startsWith("http://")) return value;
        if (value.startsWith("//")) return (base.startsWith("https://") ? "https:" : "http:") + value;
        if (value.startsWith("/")) return base + value;
        return base + "/" + value;
    }

    private static String segment(String s) {
        return Uri.encode(s, "");
    }

    private static String extension(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) return fallback;
        String clean = value.trim().replace(".", "");
        return clean.matches("[A-Za-z0-9]{1,8}") ? clean : fallback;
    }
}
