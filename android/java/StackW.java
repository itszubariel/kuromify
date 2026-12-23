package com.kuromi.live;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.widget.RemoteViews;

public abstract class StackW extends K {
    abstract int pageCount(Context c);
    abstract void drawPage(Context c, Canvas cv, int w, int h, int page);
    abstract String app();

    String layout() { return "w_" + getClass().getSimpleName().toLowerCase(); }

    void draw(Context c, Canvas cv, int w, int h) { drawPage(c, cv, w, h, 0); }

    static final float SCALE = 0.75f;

    Bitmap render(Context c, int page) {
        int w = width(), h = height(), n = pageCount(c);
        Bitmap b = Bitmap.createBitmap((int) (w * SCALE), (int) (h * SCALE), Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(b);
        cv.scale(SCALE, SCALE);
        body(cv, w, h, corner());
        drawPage(c, cv, w, h, page);
        if (n > 1) for (int i = 0; i < n; i++) dot(cv, w - 30, h / 2f + (i - (n - 1) / 2f) * 28, 7, i == page ? PINK : DIM);
        return b;
    }

    RemoteViews card(Context c, int page) {
        RemoteViews rv = new RemoteViews(c.getPackageName(), res(c, "w_item", "layout"));
        rv.setImageViewBitmap(res(c, "img", "id"), render(c, page));
        rv.setOnClickFillInIntent(res(c, "img", "id"), new Intent());
        return rv;
    }

    public void refresh(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, getClass()));
        if (ids.length == 0) return;
        int stack = res(c, "stack", "id");
        RemoteViews.RemoteCollectionItems.Builder cards = new RemoteViews.RemoteCollectionItems.Builder();
        for (int p = 0; p < pageCount(c); p++) cards.addItem(p, card(c, p));
        cards.setViewTypeCount(1);
        RemoteViews.RemoteCollectionItems items = cards.build();
        Intent launch = c.getPackageManager().getLaunchIntentForPackage(app());
        PendingIntent open = launch == null ? null
                : PendingIntent.getActivity(c, getClass().getSimpleName().hashCode() & 0xffff, launch,
                        PendingIntent.FLAG_MUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        for (int id : ids) {
            RemoteViews rv = new RemoteViews(c.getPackageName(), res(c, layout(), "layout"));
            rv.setRemoteAdapter(stack, items);
            rv.setDisplayedChild(stack, 0);
            if (open != null) rv.setPendingIntentTemplate(stack, open);
            m.updateAppWidget(id, rv);
        }
    }
}
