package com.kuromi.live;

import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.TypedValue;
import android.widget.RemoteViews;

public class ClockW extends StackW {
    int cells() { return 2; }
    long every() { return 6 * 60 * 60 * 1000L; }
    int pageCount(Context c) { return Places.CLOCK_NAME.length; }
    String app() { return "com.google.android.deskclock"; }

    void drawPage(Context c, Canvas cv, int w, int h, int page) {
        text(cv, Places.CLOCK_NAME[page], 270, 96, 40, PINK, Paint.Align.CENTER);
        image(cv, bmp(c, "face"), 205, 372, 130);
    }

    RemoteViews card(Context c, int page) {
        RemoteViews rv = new RemoteViews(c.getPackageName(), res(c, "w_clockitem", "layout"));
        int img = res(c, "img", "id"), time = res(c, "time", "id"), date = res(c, "date", "id");
        rv.setImageViewBitmap(img, render(c, page));
        rv.setOnClickFillInIntent(img, new Intent());
        rv.setOnClickFillInIntent(time, new Intent());
        rv.setOnClickFillInIntent(date, new Intent());
        String zone = Places.CLOCK_ZONE[page];
        rv.setString(time, "setTimeZone", zone);
        rv.setString(date, "setTimeZone", zone);
        rv.setCharSequence(time, "setFormat24Hour", "HH:mm");
        rv.setCharSequence(time, "setFormat12Hour", "HH:mm");
        rv.setCharSequence(date, "setFormat24Hour", "EEE d MMM");
        rv.setCharSequence(date, "setFormat12Hour", "EEE d MMM");
        rv.setTextColor(time, LITE);
        rv.setTextColor(date, LIL);
        rv.setTextViewTextSize(time, TypedValue.COMPLEX_UNIT_DIP, 41.5f);
        rv.setTextViewTextSize(date, TypedValue.COMPLEX_UNIT_DIP, 9.6f);
        return rv;
    }
}
