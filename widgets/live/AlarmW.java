package com.kuromi.live;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.provider.AlarmClock;
import android.widget.RemoteViews;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AlarmW extends K {
    int cells() { return 2; }
    int height() { return 240; }
    float corner() { return 0.5f; }
    long every() { return 15 * 60 * 1000L; }

    void clicks(Context c, RemoteViews rv) {
        Intent i = new Intent(AlarmClock.ACTION_SHOW_ALARMS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        rv.setOnClickPendingIntent(res(c, "img", "id"),
                PendingIntent.getActivity(c, 7, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));
    }

    void draw(Context c, Canvas cv, int w, int h) {
        image(cv, bmp(c, "face"), 52, 42, 156);
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        AlarmManager.AlarmClockInfo next = am.getNextAlarmClock();
        if (next == null) {
            text(cv, "NO ALARM", 240, 118, 52, LITE, Paint.Align.LEFT);
            text(cv, "SLEEP IN", 242, 170, 32, LIL, Paint.Align.LEFT);
            return;
        }
        Date d = new Date(next.getTriggerTime());
        text(cv, "NEXT ALARM", 242, 74, 26, PINK, Paint.Align.LEFT);
        text(cv, new SimpleDateFormat("HH:mm", Locale.US).format(d), 238, 160, 84, LITE, Paint.Align.LEFT);
        text(cv, when(d), 242, 206, 28, LIL, Paint.Align.LEFT);
    }

    static String when(Date d) {
        Calendar a = Calendar.getInstance(), b = Calendar.getInstance();
        b.setTime(d);
        if (a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR) && a.get(Calendar.YEAR) == b.get(Calendar.YEAR)) return "TODAY";
        a.add(Calendar.DAY_OF_YEAR, 1);
        if (a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR) && a.get(Calendar.YEAR) == b.get(Calendar.YEAR)) return "TOMORROW";
        return new SimpleDateFormat("EEEE", Locale.US).format(d).toUpperCase(Locale.US);
    }
}
