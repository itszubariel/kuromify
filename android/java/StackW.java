package com.kuromi.live;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.net.Uri;
import android.widget.RemoteViews;

public abstract class StackW extends K {
    abstract int pageCount(Context c);
    abstract void drawPage(Context c, Canvas cv, int w, int h, int page);
    abstract String app();

    String layout() { return "w_" + getClass().getSimpleName().toLowerCase(); }

    void draw(Context c, Canvas cv, int w, int h) { drawPage(c, cv, w, h, 0); }

    Bitmap render(Context c, int page) {
        int w = width(), h = height(), n = pageCount(c);
        Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(b);
        body(cv, w, h, corner());
        drawPage(c, cv, w, h, page);
        if (n > 1) for (int i = 0; i < n; i++) dot(cv, w - 30, h / 2f + (i - (n - 1) / 2f) * 28, 7, i == page ? PINK : DIM);
        return b;
    }

    public void refresh(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, getClass()));
        if (ids.length == 0) return;
        Intent launch = c.getPackageManager().getLaunchIntentForPackage(app());
        PendingIntent open = launch == null ? null
                : PendingIntent.getActivity(c, getClass().getSimpleName().hashCode() & 0xffff, launch,
                        PendingIntent.FLAG_MUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        int stack = res(c, "stack", "id");
        for (int id : ids) {
            Intent si = new Intent(c, StackService.class).putExtra("w", getClass().getName())
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
            si.setData(Uri.parse(si.toUri(Intent.URI_INTENT_SCHEME)));
            RemoteViews rv = new RemoteViews(c.getPackageName(), res(c, layout(), "layout"));
            rv.setRemoteAdapter(stack, si);
            if (open != null) rv.setPendingIntentTemplate(stack, open);
            m.updateAppWidget(id, rv);
            m.notifyAppWidgetViewDataChanged(id, stack);
        }
    }
}
