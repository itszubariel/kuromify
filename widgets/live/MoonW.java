package com.kuromi.live;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;

public class MoonW extends K {
    int cells() { return 2; }
    long every() { return 60 * 60 * 1000L; }

    void draw(Context c, Canvas cv, int w, int h) {
        double days = (System.currentTimeMillis() / 86400000.0) - 10962.76;
        double ph = (days % 29.530588853) / 29.530588853;
        if (ph < 0) ph += 1;
        double k = Math.cos(2 * Math.PI * ph);
        int pct = (int) Math.round((1 - k) / 2 * 100);
        String[] names = {"NEW MOON", "WAXING CRESCENT", "FIRST QUARTER", "WAXING GIBBOUS", "FULL MOON", "WANING GIBBOUS", "LAST QUARTER", "WANING CRESCENT"};
        String nm = names[(int) Math.floor(ph * 8 + 0.5) % 8];
        float cx = 270, cy = 215, R = 140, step = 14.5f;
        for (float y = -R; y <= R; y += step)
            for (float x = -R; x <= R; x += step) {
                if (x * x + y * y > R * R) continue;
                double u = x / R, v = y / R;
                double edge = k * Math.sqrt(Math.max(0, 1 - v * v));
                boolean lit = ph < 0.5 ? u < -edge : u > edge;
                dot(cv, cx + x, cy + y, 5.8f, lit ? LIL : 0xFF2A2048);
            }
        text(cv, fit(nm, 32, 440), 270, 448, 32, LIL, Paint.Align.CENTER);
        text(cv, pct + "% LIT", 270, 494, 30, PINK, Paint.Align.CENTER);
        heart(cv, 66, 66, 6, PINK);
        heart(cv, 442, 66, 6, LITE);
    }
}
