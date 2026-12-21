package com.kuromi.live;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import java.util.Calendar;
import java.util.Locale;

public class CalendarW extends K {
    int cells() { return 3; }
    long every() { return 30 * 60 * 1000L; }

    void draw(Context c, Canvas cv, int w, int h) {
        Calendar now = Calendar.getInstance();
        String mn = now.getDisplayName(Calendar.MONTH, Calendar.SHORT, Locale.US).toUpperCase(Locale.US);
        text(cv, mn + " " + now.get(Calendar.YEAR), 56, 104, 54, PINK, Paint.Align.LEFT);
        image(cv, bmp(c, "face"), 690, 34, 110);
        String[] dn = {"M", "T", "W", "T", "F", "S", "S"};
        for (int i = 0; i < 7; i++)
            text(cv, dn[i], 100 + i * 107, 190, 30, i >= 5 ? PINK : LIL, Paint.Align.CENTER);
        Calendar f = (Calendar) now.clone();
        f.set(Calendar.DAY_OF_MONTH, 1);
        int off = (f.get(Calendar.DAY_OF_WEEK) + 5) % 7;
        int days = now.getActualMaximum(Calendar.DAY_OF_MONTH);
        int today = now.get(Calendar.DAY_OF_MONTH);
        for (int d = 1; d <= days; d++) {
            int idx = off + d - 1, col = idx % 7, row = idx / 7;
            float cx = 100 + col * 107, by = 242 + row * 47;
            boolean t = d == today;
            if (t) dot(cv, cx, by - 13, 25, PINK);
            text(cv, String.valueOf(d), cx, by, 32, t ? BG : (col >= 5 ? 0xFFFF9AD5 : LITE), Paint.Align.CENTER);
        }
    }
}
