package com.kuromi.live;

import android.app.AlarmManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioDeviceCallback;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.os.BatteryManager;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.service.notification.NotificationListenerService;
import java.util.ArrayList;
import java.util.List;

public class MediaListener extends NotificationListenerService {
    final List<MediaController> watched = new ArrayList<MediaController>();
    MediaSessionManager msm;
    final MediaController.Callback cb = new MediaController.Callback() {
        public void onPlaybackStateChanged(PlaybackState s) { sync(); }
        public void onMetadataChanged(MediaMetadata m) { sync(); }
    };
    final MediaSessionManager.OnActiveSessionsChangedListener sl = new MediaSessionManager.OnActiveSessionsChangedListener() {
        public void onActiveSessionsChanged(List<MediaController> l) { watch(l); }
    };

    int minutes;
    int lastLevel = -1;
    boolean lastPlugged;

    final BroadcastReceiver pulse = new BroadcastReceiver() {
        public void onReceive(Context c, Intent i) {
            String a = i.getAction();
            if (Intent.ACTION_TIME_TICK.equals(a)) {
                minutes++;
                poke(ClockW.class);
                if (minutes % 5 == 0) {
                    poke(StepsW.class);
                    poke(ScreenTimeW.class);
                    poke(AlarmW.class);
                }
                if (minutes % 20 == 0) poke(WeatherW.class);
            } else if (Intent.ACTION_DATE_CHANGED.equals(a) || Intent.ACTION_TIMEZONE_CHANGED.equals(a)) {
                poke(CalendarW.class);
                poke(MoonW.class);
                poke(ClockW.class);
            } else if (AlarmManager.ACTION_NEXT_ALARM_CLOCK_CHANGED.equals(a)) {
                poke(AlarmW.class);
            } else if (Intent.ACTION_BATTERY_CHANGED.equals(a)) {
                int level = i.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                boolean plugged = i.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0;
                if (level != lastLevel || plugged != lastPlugged) {
                    lastLevel = level;
                    lastPlugged = plugged;
                    poke(BatteryW.class);
                }
            }
        }
    };

    final AudioDeviceCallback audio = new AudioDeviceCallback() {
        public void onAudioDevicesAdded(AudioDeviceInfo[] d) { poke(EarbudsW.class); }
        public void onAudioDevicesRemoved(AudioDeviceInfo[] d) { poke(EarbudsW.class); }
    };

    static boolean music(String pkg) {
        return pkg != null && !pkg.equals("android") && !pkg.startsWith("com.android.") && !pkg.startsWith("com.nothing.")
                && !pkg.startsWith("com.google.android.gms");
    }

    void poke(Class<?> widget) {
        sendBroadcast(new Intent(this, widget).setAction(K.TICK));
    }

    public void onListenerConnected() {
        IntentFilter f = new IntentFilter();
        f.addAction(Intent.ACTION_TIME_TICK);
        f.addAction(Intent.ACTION_DATE_CHANGED);
        f.addAction(Intent.ACTION_TIMEZONE_CHANGED);
        f.addAction(Intent.ACTION_BATTERY_CHANGED);
        f.addAction(AlarmManager.ACTION_NEXT_ALARM_CLOCK_CHANGED);
        registerReceiver(pulse, f);
        ((AudioManager) getSystemService(Context.AUDIO_SERVICE)).registerAudioDeviceCallback(audio, null);
        msm = (MediaSessionManager) getSystemService(Context.MEDIA_SESSION_SERVICE);
        ComponentName cn = new ComponentName(this, MediaListener.class);
        msm.addOnActiveSessionsChangedListener(sl, cn);
        watch(msm.getActiveSessions(cn));
    }

    public void onListenerDisconnected() {
        try { unregisterReceiver(pulse); } catch (Throwable t) {}
        try { ((AudioManager) getSystemService(Context.AUDIO_SERVICE)).unregisterAudioDeviceCallback(audio); } catch (Throwable t) {}
        try { msm.removeOnActiveSessionsChangedListener(sl); } catch (Throwable t) {}
        for (MediaController m : watched) m.unregisterCallback(cb);
        watched.clear();
    }

    void watch(List<MediaController> l) {
        for (MediaController m : watched) m.unregisterCallback(cb);
        watched.clear();
        if (l != null) for (MediaController m : l) { m.registerCallback(cb); watched.add(m); }
        sync();
    }

    void sync() {
        MediaController pick = null;
        for (MediaController m : watched) {
            if (!music(m.getPackageName())) continue;
            PlaybackState s = m.getPlaybackState();
            if (s != null && s.getState() == PlaybackState.STATE_PLAYING) { pick = m; break; }
            if (pick == null) pick = m;
        }
        android.content.SharedPreferences.Editor e = getSharedPreferences("music", 0).edit();
        if (pick == null) e.putBoolean("playing", false);
        else {
            MediaMetadata md = pick.getMetadata();
            PlaybackState s = pick.getPlaybackState();
            String t = md == null ? null : md.getString(MediaMetadata.METADATA_KEY_TITLE);
            String a = md == null ? null : md.getString(MediaMetadata.METADATA_KEY_ARTIST);
            if (t != null && t.length() > 0) e.putString("title", t).putString("artist", a == null ? "" : a).putString("pkg", pick.getPackageName());
            e.putBoolean("playing", s != null && s.getState() == PlaybackState.STATE_PLAYING);
        }
        e.apply();
        sendBroadcast(new Intent(this, MusicW.class).setAction(K.TICK));
    }
}
