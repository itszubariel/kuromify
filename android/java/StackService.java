package com.kuromi.live;

import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;
import android.widget.RemoteViewsService;

public class StackService extends RemoteViewsService {
    public RemoteViewsFactory onGetViewFactory(Intent i) {
        return new Factory(getApplicationContext(), i.getStringExtra("w"));
    }

    static class Factory implements RemoteViewsFactory {
        final Context c;
        final String cls;
        StackW w;

        Factory(Context c, String cls) {
            this.c = c;
            this.cls = cls;
        }

        StackW widget() {
            if (w == null) {
                try { w = (StackW) Class.forName(cls).newInstance(); } catch (Throwable t) {}
            }
            return w;
        }

        public void onCreate() {}
        public void onDestroy() {}
        public void onDataSetChanged() {}
        public int getCount() { return widget() == null ? 0 : widget().pageCount(c); }

        public RemoteViews getViewAt(int p) {
            RemoteViews rv = new RemoteViews(c.getPackageName(), K.res(c, "w_item", "layout"));
            rv.setImageViewBitmap(K.res(c, "img", "id"), widget().render(c, p));
            rv.setOnClickFillInIntent(K.res(c, "img", "id"), new Intent());
            return rv;
        }

        public RemoteViews getLoadingView() { return null; }
        public int getViewTypeCount() { return 1; }
        public long getItemId(int p) { return p; }
        public boolean hasStableIds() { return false; }
    }
}
