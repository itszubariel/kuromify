package com.kuromi.live;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.BatteryManager;

public class BatteryW extends K {
    int cells() { return 3; }
    long every() { return 2 * 60 * 1000L; }

    void draw(Context c, Canvas cv, int w, int h) {
        Intent b = c.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        int level = 0;
        boolean chg = false;
        if (b != null) {
            int l = b.getIntExtra(BatteryManager.EXTRA_LEVEL, 0), s = b.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
            level = Math.round(l * 100f / s);
            int st = b.getIntExtra(BatteryManager.EXTRA_STATUS, 0);
            chg = st == BatteryManager.BATTERY_STATUS_CHARGING || st == BatteryManager.BATTERY_STATUS_FULL
                    || b.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0;
        }
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(14);
        p.setColor(LITE);
        cv.drawRoundRect(new RectF(54, 160, 454, 380), 36, 36, p);
        p.setStyle(Paint.Style.FILL);
        cv.drawRoundRect(new RectF(466, 232, 490, 308), 10, 10, p);
        int cols = 14, lit = Math.round(level / 100f * cols);
        for (int i = 0; i < cols; i++)
            for (int r = 0; r < 5; r++)
                dot(cv, 92 + i * 24.5f, 196 + r * 32, 9.5f, i < lit ? PINK : DIM);
        if (chg) {
            Path bolt = new Path();
            bolt.moveTo(268, 148);
            bolt.lineTo(214, 276);
            bolt.lineTo(254, 276);
            bolt.lineTo(232, 392);
            bolt.lineTo(300, 244);
            bolt.lineTo(258, 244);
            bolt.close();
            p.setColor(BG);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(14);
            cv.drawPath(bolt, p);
            p.setStyle(Paint.Style.FILL);
            p.setColor(LITE);
            cv.drawPath(bolt, p);
        }
        text(cv, level + "%", 520, 258, level >= 100 ? 96 : 118, LITE, Paint.Align.LEFT);
        String s = level >= 95 && chg ? "FULL OF LOVE" : chg ? "CHARGING" : level <= 20 ? "NEEDS LOVE" : "BATTERY";
        text(cv, s, 524, 332, 38, PINK, Paint.Align.LEFT);
        heart(cv, 722, 420, 12, PINK);
    }
}
