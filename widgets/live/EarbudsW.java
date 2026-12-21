package com.kuromi.live;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;

public class EarbudsW extends K {
    int cells() { return 2; }
    long every() { return 15 * 60 * 1000L; }
    boolean framed() { return false; }

    AudioDeviceInfo connected(Context c) {
        AudioManager am = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE);
        for (AudioDeviceInfo d : am.getDevices(AudioManager.GET_DEVICES_OUTPUTS)) {
            int t = d.getType();
            if (t == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP || t == AudioDeviceInfo.TYPE_BLE_HEADSET || t == AudioDeviceInfo.TYPE_HEARING_AID) return d;
        }
        return null;
    }

    int battery(AudioDeviceInfo d) {
        try {
            BluetoothDevice bd = BluetoothAdapter.getDefaultAdapter().getRemoteDevice(d.getAddress());
            return (Integer) BluetoothDevice.class.getMethod("getBatteryLevel").invoke(bd);
        } catch (Throwable t) {
            return -1;
        }
    }

    void draw(Context c, Canvas cv, int w, int h) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(BG);
        cv.drawCircle(w / 2f, h / 2f, 268, p);
        p.setColor(0xFF110D20);
        for (int x = 40; x < w - 20; x += 22)
            for (int y = 40; y < h - 20; y += 22)
                if (Math.hypot(x - w / 2f, y - h / 2f) < 236) cv.drawCircle(x, y, 2.2f, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(4);
        p.setColor(EDGE);
        cv.drawCircle(w / 2f, h / 2f, 266, p);
        AudioDeviceInfo d = connected(c);
        float size = d == null ? 390 : 340;
        Path disc = new Path();
        disc.addCircle(w / 2f, h / 2f, 262, Path.Direction.CW);
        cv.save();
        cv.clipPath(disc);
        image(cv, bmp(c, "earbuds"), (w - size) / 2f, d == null ? 36 : 22, size);
        cv.restore();
        if (d == null) {
            text(cv, "LISTEN", w / 2f, 462, 56, PINK, Paint.Align.CENTER);
        } else {
            int level = battery(d);
            String name = d.getProductName() == null ? "EARBUDS" : d.getProductName().toString().toUpperCase();
            if (name.startsWith("NOTHING ") && name.length() > 8) name = name.substring(8);
            text(cv, fit(name, 40, 380), w / 2f, 404, 40, LITE, Paint.Align.CENTER);
            text(cv, level >= 0 ? level + "%" : "CONNECTED", w / 2f, 478, level >= 0 ? 70 : 44, PINK, Paint.Align.CENTER);
        }
    }
}
