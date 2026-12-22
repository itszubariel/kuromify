package com.kuromi.live;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.widget.RemoteViews;

public abstract class K extends AppWidgetProvider {
    public static final String TICK = "com.kuromi.live.TICK";
    public static final int BG = 0xFF271236;
    public static final int PINK = 0xFFFF60BA;
    public static final int LITE = 0xFFECDCFF;
    public static final int LIL = 0xFFB794F6;
    public static final int DIM = 0xFF402664;
    public static final int EDGE = 0xFF603C96;
    static Typeface font;

    abstract int cells();
    abstract long every();
    abstract void draw(Context c, Canvas cv, int w, int h);
    void prepare(Context c) {}
    boolean exact() { return false; }
    boolean framed() { return true; }
    String layout() { return "w_layout"; }
    void clicks(Context c, RemoteViews rv) {}
    boolean handle(Context c, Intent i) { return false; }

    int width() { return cells() == 3 ? 840 : 540; }
    int height() { return 540; }
    float corner() { return 0.2f; }

    @Override
    public void onReceive(final Context c, final Intent i) {
        String a = i.getAction();
        if (handle(c, i)) return;
        if (AppWidgetManager.ACTION_APPWIDGET_UPDATE.equals(a) || TICK.equals(a)
                || Intent.ACTION_TIME_CHANGED.equals(a) || Intent.ACTION_TIMEZONE_CHANGED.equals(a)
                || Intent.ACTION_BOOT_COMPLETED.equals(a) || Intent.ACTION_MY_PACKAGE_REPLACED.equals(a)) {
            final PendingResult pr = goAsync();
            new Thread(new Runnable() {
                public void run() {
                    try { prepare(c); } catch (Throwable t) {}
                    try { refresh(c); } catch (Throwable t) {}
                    try { schedule(c); } catch (Throwable t) {}
                    pr.finish();
                }
            }).start();
            return;
        }
        super.onReceive(c, i);
    }

    public void refresh(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, getClass()));
        if (ids.length == 0) return;
        int w = width(), h = height();
        Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(b);
        if (framed()) body(cv, w, h, corner());
        draw(c, cv, w, h);
        for (int id : ids) {
            RemoteViews rv = new RemoteViews(c.getPackageName(), res(c, layout(), "layout"));
            rv.setImageViewBitmap(res(c, "img", "id"), b);
            clicks(c, rv);
            m.updateAppWidget(id, rv);
        }
    }

    void schedule(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        long now = System.currentTimeMillis();
        long next = now - now % every() + every();
        PendingIntent pi = PendingIntent.getBroadcast(c, 0, new Intent(c, getClass()).setAction(TICK),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        try {
            if (exact() && am.canScheduleExactAlarms()) am.setExactAndAllowWhileIdle(AlarmManager.RTC, next, pi);
            else am.setAndAllowWhileIdle(AlarmManager.RTC, next, pi);
        } catch (Throwable t) {
            am.set(AlarmManager.RTC, next, pi);
        }
    }

    @Override
    public void onEnabled(Context c) {
        try { schedule(c); } catch (Throwable t) {}
    }

    @Override
    public void onDisabled(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        am.cancel(PendingIntent.getBroadcast(c, 0, new Intent(c, getClass()).setAction(TICK),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));
    }

    static int res(Context c, String n, String t) {
        return c.getResources().getIdentifier(n, t, c.getPackageName());
    }

    static Bitmap bmp(Context c, String n) {
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inScaled = false;
        return BitmapFactory.decodeResource(c.getResources(), res(c, n, "drawable"), o);
    }

    static Typeface tf() {
        if (font == null) font = Typeface.create("NDot57", Typeface.NORMAL);
        return font;
    }

    static Paint paint(float size, int color, Paint.Align al) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setTypeface(tf());
        p.setTextSize(size);
        p.setColor(color);
        p.setTextAlign(al);
        return p;
    }

    static float text(Canvas cv, String s, float x, float y, float size, int color, Paint.Align al) {
        Paint p = paint(size, color, al);
        cv.drawText(s, x, y, p);
        return p.measureText(s);
    }

    static String fit(String s, float size, float max) {
        Paint p = paint(size, 0, Paint.Align.LEFT);
        if (p.measureText(s) <= max) return s;
        while (s.length() > 1 && p.measureText(s + "..") > max) s = s.substring(0, s.length() - 1);
        return s.trim() + "..";
    }

    static void body(Canvas cv, int w, int h, float corner) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        float r = h * corner;
        RectF rf = new RectF(2, 2, w - 2, h - 2);
        p.setColor(BG);
        cv.drawRoundRect(rf, r, r, p);
        p.setColor(0xFF110D20);
        for (int x = 40; x < w - 20; x += 22)
            for (int y = 40; y < h - 20; y += 22) cv.drawCircle(x, y, 2.2f, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(4);
        p.setColor(EDGE);
        cv.drawRoundRect(rf, r, r, p);
    }

    static final String[] HEART = {"0110110", "1111111", "1111111", "0111110", "0011100", "0001000"};

    static void heart(Canvas cv, float x, float y, float px, int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        for (int r = 0; r < HEART.length; r++)
            for (int q = 0; q < 7; q++)
                if (HEART[r].charAt(q) == '1') cv.drawCircle(x + q * px + px / 2, y + r * px + px / 2, px * 0.46f, p);
    }

    static void image(Canvas cv, Bitmap b, float x, float y, float size) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        cv.drawBitmap(b, null, new RectF(x, y, x + size, y + size), p);
    }

    static void dot(Canvas cv, float x, float y, float r, int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        cv.drawCircle(x, y, r, p);
    }
}
