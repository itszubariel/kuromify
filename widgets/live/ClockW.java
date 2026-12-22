package com.kuromi.live;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class ClockW extends StackW {
    int cells() { return 2; }
    long every() { return 60 * 1000L; }
    boolean exact() { return true; }
    int pageCount(Context c) { return Places.CLOCK_NAME.length; }
    String app() { return "com.google.android.deskclock"; }

    void drawPage(Context c, Canvas cv, int w, int h, int page) {
        TimeZone z = TimeZone.getTimeZone(Places.CLOCK_ZONE[page]);
        SimpleDateFormat t = new SimpleDateFormat("HH:mm", Locale.US);
        SimpleDateFormat d = new SimpleDateFormat("EEE d MMM", Locale.US);
        t.setTimeZone(z);
        d.setTimeZone(z);
        Date n = new Date();
        text(cv, Places.CLOCK_NAME[page], 270, 96, 40, PINK, Paint.Align.CENTER);
        text(cv, t.format(n), 270, 280, 138, LITE, Paint.Align.CENTER);
        text(cv, d.format(n).toUpperCase(Locale.US), 270, 346, 38, LIL, Paint.Align.CENTER);
        image(cv, bmp(c, "face"), 205, 372, 130);
    }
}
