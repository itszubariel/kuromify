import importlib.util
import os
import shutil

from PIL import Image

from android import apk

IMAGE_VIEW = '<ImageView android:layout_width="match_parent" android:layout_height="match_parent" android:src="@drawable/{src}" android:scaleType="fitCenter" />'
ANALOG = '<AnalogClock android:layout_width="match_parent" android:layout_height="match_parent" android:dial="@drawable/w_art" android:hand_hour="@drawable/c_hh" android:hand_minute="@drawable/c_hm" />'


def load(name):
    return importlib.import_module("widgets.art." + name)


def layout_xml(body):
    return (
        f'<?xml version="1.0" encoding="utf-8"?>\n<FrameLayout {apk.NS} android:layout_width="match_parent" '
        f'android:layout_height="match_parent">\n{body}\n</FrameLayout>\n'
    )


def manifest_xml(widget):
    return (
        f'<?xml version="1.0" encoding="utf-8"?>\n<manifest {apk.NS} package="{widget.PACKAGE}">\n'
        f'    <uses-sdk android:minSdkVersion="{apk.MIN_SDK}" android:targetSdkVersion="{apk.TARGET_SDK}" />\n'
        f'    <application android:label="{widget.LABEL}" android:hasCode="false">\n'
        f'        <receiver android:name="android.appwidget.AppWidgetProvider" android:label="{widget.LABEL}" android:exported="true">\n'
        '            <intent-filter>\n                <action android:name="android.appwidget.action.APPWIDGET_UPDATE" />\n            </intent-filter>\n'
        '            <meta-data android:name="android.appwidget.provider" android:resource="@xml/w_info" />\n'
        "        </receiver>\n    </application>\n</manifest>\n"
    )


def build(name, out_dir):
    widget = load(name)
    kind = getattr(widget, "KIND", "static")
    root = os.path.join("build", "work", name)
    shutil.rmtree(root, ignore_errors=True)
    drawables = os.path.join(root, "res", "drawable-nodpi")
    for sub in ("res/drawable-nodpi", "res/layout", "res/xml"):
        os.makedirs(os.path.join(root, sub))
    art = widget.render()
    art.save(os.path.join(drawables, "w_art.png"))
    art.resize((art.width // 2, art.height // 2), Image.LANCZOS).save(os.path.join(drawables, "w_prev.png"))
    if kind == "analog":
        hour, minute = widget.render_hands()
        hour.save(os.path.join(drawables, "c_hh.png"))
        minute.save(os.path.join(drawables, "c_hm.png"))
        body = ANALOG
    else:
        body = IMAGE_VIEW.format(src="w_art")
    with open(os.path.join(root, "res", "layout", "w_layout.xml"), "w") as f:
        f.write(layout_xml(body))
    with open(os.path.join(root, "res", "xml", "w_info.xml"), "w") as f:
        f.write(apk.widget_info(widget.CELLS))
    with open(os.path.join(root, "AndroidManifest.xml"), "w") as f:
        f.write(manifest_xml(widget))
    out = os.path.join(out_dir, name.replace("_", "-") + ".apk")
    apk.package(os.path.join(root, "res"), os.path.join(root, "AndroidManifest.xml"), out, os.path.join(root, "out"))
    shutil.rmtree(root)
    return out
