package com.kuromi.live;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

public class WeatherW extends StackW {
    static final String[] CITY = Places.CITY;
    static final double[][] AT = Places.AT;
    static final String API = "https://api.open-meteo.com/v1/forecast?latitude=%s&longitude=%s&current=temperature_2m,weather_code&daily=weather_code,temperature_2m_max,temperature_2m_min&timezone=auto&forecast_days=5";
    static final long FRESH = 15 * 60 * 1000L;

    int cells() { return 3; }
    long every() { return 20 * 60 * 1000L; }
    int pageCount(Context c) { return CITY.length; }
    String app() { return "com.nothing.weather"; }

    void prepare(Context c) {
        SharedPreferences sp = c.getSharedPreferences("weather", 0);
        for (int i = 0; i < CITY.length; i++) {
            if (System.currentTimeMillis() - sp.getLong("t" + i, 0) < FRESH) continue;
            String body = fetch(String.format(Locale.US, API, AT[i][0], AT[i][1]));
            if (body != null) sp.edit().putString("j" + i, body).putLong("t" + i, System.currentTimeMillis()).apply();
        }
    }

    static String fetch(String url) {
        HttpURLConnection h = null;
        try {
            h = (HttpURLConnection) new URL(url).openConnection();
            h.setConnectTimeout(8000);
            h.setReadTimeout(8000);
            BufferedReader r = new BufferedReader(new InputStreamReader(h.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String l;
            while ((l = r.readLine()) != null) sb.append(l);
            new JSONObject(sb.toString());
            return sb.toString();
        } catch (Throwable t) {
            return null;
        } finally {
            if (h != null) h.disconnect();
        }
    }

    static String name(int code) {
        if (code == 0) return "SUNNY";
        if (code == 1) return "MOSTLY SUNNY";
        if (code == 2) return "PARTLY CLOUDY";
        if (code == 3) return "CLOUDY";
        if (code == 45 || code == 48) return "FOGGY";
        if (code >= 51 && code <= 57) return "DRIZZLE";
        if (code >= 61 && code <= 67) return "RAINY";
        if (code >= 71 && code <= 77) return "SNOWY";
        if (code >= 80 && code <= 82) return "SHOWERS";
        if (code >= 85 && code <= 86) return "SNOWY";
        if (code >= 95) return "STORMY";
        return "CLOUDY";
    }

    void drawPage(Context c, Canvas cv, int w, int h, int page) {
        SharedPreferences sp = c.getSharedPreferences("weather", 0);
        String j = sp.getString("j" + page, null);
        text(cv, CITY[page], 56, 96, 38, PINK, Paint.Align.LEFT);
        if (j == null) {
            text(cv, "LOADING", 56, 260, 90, LITE, Paint.Align.LEFT);
            text(cv, "SOMETHING CUTE", 56, 330, 40, LIL, Paint.Align.LEFT);
            image(cv, bmp(c, "face"), 560, 70, 230);
            return;
        }
        try {
            JSONObject o = new JSONObject(j);
            JSONObject cur = o.getJSONObject("current");
            int code = cur.getInt("weather_code");
            String t = String.valueOf((int) Math.round(cur.getDouble("temperature_2m")));
            float tw = text(cv, t, 56, 270, 170, LITE, Paint.Align.LEFT);
            Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
            ring.setStyle(Paint.Style.STROKE);
            ring.setStrokeWidth(9);
            ring.setColor(PINK);
            cv.drawCircle(56 + tw + 26, 150, 17, ring);
            text(cv, name(code), 56, 316, 40, LIL, Paint.Align.LEFT);
            if (code <= 1) sun(cv, 676, 170, 100);
            else image(cv, bmp(c, "cloud"), 560, 60, 230);
            JSONObject d = o.getJSONObject("daily");
            JSONArray days = d.getJSONArray("time");
            JSONArray hi = d.getJSONArray("temperature_2m_max");
            JSONArray lo = d.getJSONArray("temperature_2m_min");
            SimpleDateFormat in = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            SimpleDateFormat out = new SimpleDateFormat("EEE", Locale.US);
            for (int i = 1; i <= 4 && i < days.length(); i++) {
                float cx = 135 + (i - 1) * 190;
                String dn = out.format(in.parse(days.getString(i))).toUpperCase(Locale.US);
                text(cv, dn, cx, 372, 30, PINK, Paint.Align.CENTER);
                text(cv, String.valueOf(Math.round(hi.getDouble(i))), cx, 428, 46, LITE, Paint.Align.CENTER);
                text(cv, String.valueOf(Math.round(lo.getDouble(i))), cx, 476, 36, LIL, Paint.Align.CENTER);
            }
        } catch (Throwable t) {
            text(cv, "OFFLINE", 56, 260, 90, LITE, Paint.Align.LEFT);
        }
    }

    static void sun(Canvas cv, float cx, float cy, float r) {
        for (float y = -r; y <= r; y += 17)
            for (float x = -r; x <= r; x += 17)
                if (x * x + y * y <= r * r) dot(cv, cx + x, cy + y, 6.5f, LIL);
        for (int k = 0; k < 8; k++) {
            double a = Math.PI * k / 4;
            dot(cv, cx + (float) Math.cos(a) * (r + 34), cy + (float) Math.sin(a) * (r + 34), 7, PINK);
        }
    }
}
