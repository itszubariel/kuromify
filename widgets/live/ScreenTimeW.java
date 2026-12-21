package com.kuromi.live;

import android.app.usage.UsageEvents;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class ScreenTimeW extends K {
    static final int GOAL_HOURS = 8;

    int cells() { return 2; }
    long every() { return 10 * 60 * 1000L; }

    boolean counts(Context c, String p) {
        return !p.equals(c.getPackageName()) && !p.equals("com.nothing.launcher") && !p.equals("com.android.systemui") && !p.equals("android");
    }

    long today(Context c) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long total = 0, now = System.currentTimeMillis();
        try {
            UsageStatsManager usm = (UsageStatsManager) c.getSystemService(Context.USAGE_STATS_SERVICE);
            UsageEvents ev = usm.queryEvents(cal.getTimeInMillis(), now);
            UsageEvents.Event e = new UsageEvents.Event();
            Map<String, Long> open = new HashMap<String, Long>();
            while (ev.hasNextEvent()) {
                ev.getNextEvent(e);
                String key = e.getPackageName() + "/" + e.getClassName();
                int type = e.getEventType();
                if (type == UsageEvents.Event.ACTIVITY_RESUMED) {
                    open.put(key, e.getTimeStamp());
                } else if (type == UsageEvents.Event.ACTIVITY_PAUSED || type == UsageEvents.Event.ACTIVITY_STOPPED) {
                    Long start = open.remove(key);
                    if (start != null && counts(c, e.getPackageName())) total += e.getTimeStamp() - start;
                }
            }
            for (Map.Entry<String, Long> o : open.entrySet())
                if (counts(c, o.getKey().substring(0, o.getKey().indexOf('/')))) total += now - o.getValue();
        } catch (Throwable t) {}
        return total;
    }

    void draw(Context c, Canvas cv, int w, int h) {
        long ms = today(c);
        long hours = ms / 3600000L, mins = (ms / 60000L) % 60;
        String t = hours > 0 ? hours + "H " + mins + "M" : mins + "M";
        text(cv, "SCREEN TIME", 56, 96, 30, PINK, Paint.Align.LEFT);
        image(cv, bmp(c, "phone"), 372, 40, 112);
        text(cv, fit(t, 104, 440), 56, 250, 104, LITE, Paint.Align.LEFT);
        text(cv, "TODAY", 58, 312, 38, LIL, Paint.Align.LEFT);
        int cols = 12, lit = (int) Math.min(cols, Math.round(ms / 3600000f / GOAL_HOURS * cols));
        for (int i = 0; i < cols; i++) dot(cv, 70 + i * 36, 400, 10, i < lit ? PINK : DIM);
        heart(cv, 440, 448, 9, PINK);
    }
}
