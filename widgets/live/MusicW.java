package com.kuromi.live;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.app.PendingIntent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.widget.RemoteViews;
import java.util.List;

public class MusicW extends K {
    static final String PREV = "com.kuromi.live.M_PREV", PLAY = "com.kuromi.live.M_PLAY", NEXT = "com.kuromi.live.M_NEXT";
    int cells() { return 2; }
    long every() { return 10 * 60 * 1000L; }
    String layout() { return "w_music"; }

    void clicks(Context c, RemoteViews rv) {
        String pkg = c.getSharedPreferences("music", 0).getString("pkg", "");
        Intent open = pkg.length() == 0 ? null : c.getPackageManager().getLaunchIntentForPackage(pkg);
        if (open != null)
            rv.setOnClickPendingIntent(res(c, "img", "id"),
                    PendingIntent.getActivity(c, 9, open, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));
        rv.setOnClickPendingIntent(res(c, "b0", "id"), pi(c, PREV));
        rv.setOnClickPendingIntent(res(c, "b1", "id"), pi(c, PLAY));
        rv.setOnClickPendingIntent(res(c, "b2", "id"), pi(c, NEXT));
    }

    PendingIntent pi(Context c, String a) {
        return PendingIntent.getBroadcast(c, a.hashCode() & 0xffff, new Intent(c, MusicW.class).setAction(a),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    boolean handle(Context c, Intent i) {
        String a = i.getAction();
        if (!PREV.equals(a) && !PLAY.equals(a) && !NEXT.equals(a)) return false;
        try {
            MediaSessionManager m = (MediaSessionManager) c.getSystemService(Context.MEDIA_SESSION_SERVICE);
            List<MediaController> l = m.getActiveSessions(new ComponentName(c, MediaListener.class));
            MediaController pick = null;
            for (MediaController mc : l) {
                if (!MediaListener.music(mc.getPackageName())) continue;
                PlaybackState s = mc.getPlaybackState();
                if (s != null && s.getState() == PlaybackState.STATE_PLAYING) { pick = mc; break; }
            }
            if (pick == null) for (MediaController mc : l) if (MediaListener.music(mc.getPackageName())) { pick = mc; break; }
            if (pick != null) {
                if (PREV.equals(a)) pick.getTransportControls().skipToPrevious();
                else if (NEXT.equals(a)) pick.getTransportControls().skipToNext();
                else {
                    PlaybackState s = pick.getPlaybackState();
                    if (s != null && s.getState() == PlaybackState.STATE_PLAYING) pick.getTransportControls().pause();
                    else pick.getTransportControls().play();
                }
            }
        } catch (Throwable t) {}
        return true;
    }

    void draw(Context c, Canvas cv, int w, int h) {
        android.content.SharedPreferences sp = c.getSharedPreferences("music", 0);
        String title = sp.getString("title", ""), artist = sp.getString("artist", "");
        boolean playing = sp.getBoolean("playing", false);
        text(cv, "NOW PLAYING", 56, 96, 30, PINK, Paint.Align.LEFT);
        image(cv, bmp(c, "face"), 360, 36, 140);
        if (title.length() == 0) {
            text(cv, "NOTHING", 56, 230, 58, LITE, Paint.Align.LEFT);
            text(cv, "PLAYING YET", 56, 290, 40, LIL, Paint.Align.LEFT);
        } else {
            text(cv, fit(title.toUpperCase(), 50, 430), 56, 232, 50, LITE, Paint.Align.LEFT);
            text(cv, fit(artist.toUpperCase(), 34, 430), 56, 290, 34, LIL, Paint.Align.LEFT);
        }
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(PINK);
        float y = 432;
        tri(cv, p, 110, y, -1);
        tri(cv, p, 128, y, -1);
        if (playing) {
            cv.drawRect(246, y - 26, 266, y + 26, p);
            cv.drawRect(280, y - 26, 300, y + 26, p);
        } else {
            tri(cv, p, 252, y, 1);
        }
        tri(cv, p, 396, y, 1);
        tri(cv, p, 414, y, 1);
    }

    static void tri(Canvas cv, Paint p, float x, float y, int dir) {
        Path t = new Path();
        t.moveTo(x - dir * 18, y - 24);
        t.lineTo(x + dir * 18, y);
        t.lineTo(x - dir * 18, y + 24);
        t.close();
        cv.drawPath(t, p);
    }
}
