package com.kuromi.live;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.widget.RemoteViews;

public abstract class PagedW extends K {
    static final String PREV = "com.kuromi.live.PAGE_PREV", NEXT = "com.kuromi.live.PAGE_NEXT";

    abstract int pageCount(Context c);
    abstract void drawPage(Context c, Canvas cv, int w, int h, int page);

    String layout() { return "w_paged"; }
    boolean dots() { return true; }

    int page(Context c) {
        int n = Math.max(1, pageCount(c));
        return Math.floorMod(c.getSharedPreferences("pages", 0).getInt(getClass().getSimpleName(), 0), n);
    }

    void draw(Context c, Canvas cv, int w, int h) {
        int n = pageCount(c), p = page(c);
        drawPage(c, cv, w, h, p);
        if (dots() && n > 1) for (int i = 0; i < n; i++) dot(cv, w / 2f + (i - (n - 1) / 2f) * 28, h - 30, 7, i == p ? PINK : DIM);
    }

    void clicks(Context c, RemoteViews rv) {
        rv.setOnClickPendingIntent(res(c, "b0", "id"), pi(c, PREV));
        rv.setOnClickPendingIntent(res(c, "b1", "id"), pi(c, NEXT));
    }

    PendingIntent pi(Context c, String action) {
        return PendingIntent.getBroadcast(c, action.hashCode() & 0xffff, new Intent(c, getClass()).setAction(action),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    boolean handle(Context c, Intent i) {
        String a = i.getAction();
        if (!PREV.equals(a) && !NEXT.equals(a)) return false;
        SharedPreferences sp = c.getSharedPreferences("pages", 0);
        int n = Math.max(1, pageCount(c));
        int next = Math.floorMod(page(c) + (NEXT.equals(a) ? 1 : -1), n);
        sp.edit().putInt(getClass().getSimpleName(), next).apply();
        refresh(c);
        return true;
    }
}
