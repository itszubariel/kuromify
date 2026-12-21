package com.kuromi.live;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.HandlerThread;
import android.util.Log;
import java.util.Calendar;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class StepsW extends K {
    int cells() { return 2; }
    long every() { return 5 * 60 * 1000L; }

    void prepare(Context c) {
        SensorManager sm = (SensorManager) c.getSystemService(Context.SENSOR_SERVICE);
        Sensor s = sm.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);
        if (s == null) return;
        final float[] val = {-1};
        final CountDownLatch l = new CountDownLatch(1);
        HandlerThread ht = new HandlerThread("st");
        ht.start();
        SensorEventListener sl = new SensorEventListener() {
            public void onSensorChanged(SensorEvent e) { val[0] = e.values[0]; l.countDown(); }
            public void onAccuracyChanged(Sensor s, int a) {}
        };
        sm.registerListener(sl, s, SensorManager.SENSOR_DELAY_NORMAL, 0, new Handler(ht.getLooper()));
        try { l.await(4, TimeUnit.SECONDS); } catch (Throwable t) {}
        sm.unregisterListener(sl);
        ht.quit();
        if (val[0] < 0) return;
        SharedPreferences sp = c.getSharedPreferences("steps", 0);
        Calendar n = Calendar.getInstance();
        int day = n.get(Calendar.YEAR) * 400 + n.get(Calendar.DAY_OF_YEAR);
        float v = val[0];
        Log.d("KuromiSteps", "counter=" + v);
        float base = sp.getFloat("base", v), carry = sp.getFloat("carry", 0), last = sp.getFloat("last", v);
        if (sp.getInt("day", 0) != day) {
            base = v;
            carry = 0;
        } else if (v < last) {
            carry = carry + (last - base);
            base = 0;
        }
        sp.edit().putInt("day", day).putFloat("base", base).putFloat("carry", carry).putFloat("last", v)
                .putInt("steps", Math.round(carry + v - base)).apply();
    }

    void draw(Context c, Canvas cv, int w, int h) {
        SharedPreferences sp = c.getSharedPreferences("steps", 0);
        int steps = sp.getInt("steps", 0);
        text(cv, "STEPS", 56, 96, 38, PINK, Paint.Align.LEFT);
        image(cv, bmp(c, "face"), 336, 40, 160);
        text(cv, String.valueOf(steps), 56, 290, steps > 9999 ? 100 : 124, LITE, Paint.Align.LEFT);
        text(cv, "KEEP MOVING", 56, 352, 40, LIL, Paint.Align.LEFT);
        int lit = Math.min(12, steps * 12 / 8000);
        for (int i = 0; i < 12; i++) dot(cv, 70 + i * 36, 436, 10, i < lit ? PINK : DIM);
        heart(cv, 440, 468, 6, PINK);
    }
}
