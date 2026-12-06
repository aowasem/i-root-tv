package com.iroot.tvstream;

import android.content.Context;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

final class PrayerTimesClient {
    static final String[] KEYS = {"Fajr", "Dhuhr", "Asr", "Maghrib", "Isha"};
    static final String[] ARABIC = {"الفجر", "الظهر", "العصر", "المغرب", "العشاء"};

    static final class Times {
        final String date;
        final String timezone;
        final String[] values;
        final long[] millis;

        Times(String date, String timezone, String[] values, long[] millis) {
            this.date = date; this.timezone = timezone; this.values = values; this.millis = millis;
        }
    }

    static Times fetch(String city, String country, int method) throws Exception {
        String requestDate = new SimpleDateFormat("dd-MM-yyyy", Locale.US).format(new Date());
        String address = "https://api.aladhan.com/v1/timingsByCity/" + requestDate
                + "?city=" + URLEncoder.encode(city, "UTF-8")
                + "&country=" + URLEncoder.encode(country, "UTF-8")
                + "&method=" + method;
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        connection.setConnectTimeout(12000); connection.setReadTimeout(15000);
        connection.setRequestProperty("User-Agent", "i-root-tv/0.5 AndroidTV");
        try {
            int status = connection.getResponseCode();
            if (status < 200 || status >= 300) throw new IllegalStateException("خدمة المواقيت أعادت HTTP " + status);
            StringBuilder body = new StringBuilder();
            try (InputStream input = connection.getInputStream();
                 BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
                char[] buffer = new char[4096]; int count;
                while ((count = reader.read(buffer)) != -1) body.append(buffer, 0, count);
            }
            JSONObject root = new JSONObject(body.toString());
            JSONObject data = root.optJSONObject("data");
            if (data == null) throw new IllegalStateException("لم تصل مواقيت لهذه المدينة. راجع كتابة اسم المدينة.");
            JSONObject timings = data.optJSONObject("timings");
            JSONObject meta = data.optJSONObject("meta");
            if (timings == null) throw new IllegalStateException("استجابة خدمة المواقيت غير مكتملة");
            String timezone = meta == null ? TimeZone.getDefault().getID() : meta.optString("timezone", TimeZone.getDefault().getID());
            String[] values = new String[KEYS.length]; long[] millis = new long[KEYS.length];
            SimpleDateFormat parser = new SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.US);
            parser.setLenient(false); parser.setTimeZone(TimeZone.getTimeZone(timezone));
            for (int i = 0; i < KEYS.length; i++) {
                String value = timings.optString(KEYS[i], "").replaceAll("\\s*\\([^)]*\\)", "").trim();
                if (value.isEmpty()) throw new IllegalStateException("لم يصل موعد " + ARABIC[i]);
                Date date = parser.parse(requestDate + " " + value);
                if (date == null) throw new IllegalStateException("تنسيق وقت الصلاة غير صالح");
                values[i] = value; millis[i] = date.getTime();
            }
            return new Times(requestDate, timezone, values, millis);
        } finally { connection.disconnect(); }
    }

    private PrayerTimesClient() { }
}
