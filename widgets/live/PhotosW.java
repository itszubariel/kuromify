package com.kuromi.live;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Size;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class PhotosW extends PagedW {
    static final int MAX = 60;
    static final int HAZE = 0x6E7A38C8;

    int cells() { return 2; }
    long every() { return 20 * 60 * 1000L; }
    boolean framed() { return false; }
    boolean dots() { return false; }

    List<Long> favourites(Context c) {
        List<Long> ids = new ArrayList<Long>();
        try {
            Bundle q = new Bundle();
            q.putString(ContentResolver.QUERY_ARG_SQL_SELECTION, MediaStore.MediaColumns.IS_FAVORITE + "=1");
            Cursor cur = c.getContentResolver().query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    new String[]{MediaStore.Images.Media._ID}, q, null);
            if (cur != null) {
                while (cur.moveToNext()) ids.add(cur.getLong(0));
                cur.close();
            }
        } catch (Throwable t) {}
        Collections.shuffle(ids, new Random(System.currentTimeMillis() / 86400000L));
        return ids.size() > MAX ? new ArrayList<Long>(ids.subList(0, MAX)) : ids;
    }

    int pageCount(Context c) {
        return favourites(c).size();
    }

    boolean handle(Context c, Intent i) {
        if (TICK.equals(i.getAction())) {
            int n = Math.max(1, pageCount(c));
            c.getSharedPreferences("pages", 0).edit().putInt("PhotosW", (page(c) + 1) % n).apply();
            return false;
        }
        return super.handle(c, i);
    }

    void drawPage(Context c, Canvas cv, int w, int h, int page) {
        float inset = w * 64f / 720f;
        RectF box = new RectF(inset, inset, w - inset, h - inset);
        cv.drawRect(0, 0, w, h, solid(BG));
        List<Long> ids = favourites(c);
        if (!ids.isEmpty()) {
            try {
                Uri uri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, ids.get(Math.floorMod(page, ids.size())));
                Bitmap b = c.getContentResolver().loadThumbnail(uri, new Size(720, 720), null);
                float scale = Math.max(box.width() / b.getWidth(), box.height() / b.getHeight());
                float sw = box.width() / scale, sh = box.height() / scale;
                Rect src = new Rect((int) ((b.getWidth() - sw) / 2), (int) ((b.getHeight() - sh) / 2),
                        (int) ((b.getWidth() + sw) / 2), (int) ((b.getHeight() + sh) / 2));
                Path clip = new Path();
                clip.addRoundRect(box, w * 90f / 720f, w * 90f / 720f, Path.Direction.CW);
                cv.save();
                cv.clipPath(clip);
                Paint photo = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
                ColorMatrix muted = new ColorMatrix();
                muted.setSaturation(0.55f);
                photo.setColorFilter(new ColorMatrixColorFilter(muted));
                cv.drawBitmap(b, src, box, photo);
                cv.drawColor(HAZE);
                cv.restore();
            } catch (Throwable t) {}
        }
        cv.drawBitmap(bmp(c, "photo_frame"), null, new RectF(0, 0, w, h), new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG));
    }

    static Paint solid(int color) {
        Paint p = new Paint();
        p.setColor(color);
        return p;
    }
}
