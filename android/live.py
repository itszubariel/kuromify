import glob
import json
import os
import shutil

from PIL import Image

import kuromi.dots as dots
from android import apk
from kuromi import glyphs, photos

PACKAGE = "com.kuromi.live"
ECJ = os.path.join("tools", "ecj.jar")
EVENTS = [
    "android.appwidget.action.APPWIDGET_UPDATE",
    "com.kuromi.live.TICK",
    "android.intent.action.TIME_SET",
    "android.intent.action.TIMEZONE_CHANGED",
    "android.intent.action.BOOT_COMPLETED",
    "android.intent.action.MY_PACKAGE_REPLACED",
]
PERMISSIONS = [
    "INTERNET",
    "ACTIVITY_RECOGNITION",
    "USE_EXACT_ALARM",
    "SCHEDULE_EXACT_ALARM",
    "RECEIVE_BOOT_COMPLETED",
    "READ_MEDIA_IMAGES",
    "BLUETOOTH_CONNECT",
    "PACKAGE_USAGE_STATS",
]
SINGLE_LAYOUT = (
    f'<?xml version="1.0" encoding="utf-8"?>\n<FrameLayout {apk.NS} android:layout_width="match_parent" android:layout_height="match_parent">\n'
    '    <ImageView android:id="@+id/img" android:layout_width="match_parent" android:layout_height="match_parent" android:scaleType="fitCenter" />\n'
    "</FrameLayout>\n"
)
MUSIC_LAYOUT = (
    f'<?xml version="1.0" encoding="utf-8"?>\n<FrameLayout {apk.NS} android:layout_width="match_parent" android:layout_height="match_parent">\n'
    '    <ImageView android:id="@+id/img" android:layout_width="match_parent" android:layout_height="match_parent" android:scaleType="fitCenter" />\n'
    '    <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_gravity="bottom" android:orientation="horizontal" android:layout_marginBottom="12dp" android:layout_marginStart="12dp" android:layout_marginEnd="12dp">\n'
    + "".join(
        f'        <ImageView android:id="@+id/b{i}" android:layout_width="0dp" android:layout_height="40dp" android:layout_weight="1" />\n'
        for i in range(3)
    )
    + "    </LinearLayout>\n</FrameLayout>\n"
)


CLOCK_ITEM = (
    f'<?xml version="1.0" encoding="utf-8"?>\n<FrameLayout {apk.NS} android:layout_width="match_parent" android:layout_height="match_parent">\n'
    '    <ImageView android:id="@+id/img" android:layout_width="match_parent" android:layout_height="match_parent" android:scaleType="fitCenter" />\n'
    '    <TextClock android:id="@+id/time" android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_gravity="top" '
    'android:layout_marginTop="38dp" android:gravity="center" android:includeFontPadding="false" android:fontFamily="NDot57" android:textSize="41.5dp" />\n'
    '    <TextClock android:id="@+id/date" android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_gravity="top" '
    'android:layout_marginTop="81dp" android:gravity="center" android:includeFontPadding="false" android:fontFamily="NDot57" android:textAllCaps="true" android:textSize="9.6dp" />\n'
    "</FrameLayout>\n"
)


def stack_layout(margin):
    left, top, right, bottom = margin
    return (
        f'<?xml version="1.0" encoding="utf-8"?>\n<FrameLayout {apk.NS} android:layout_width="match_parent" android:layout_height="match_parent">\n'
        '    <StackView android:id="@+id/stack" android:layout_width="match_parent" android:layout_height="match_parent" android:loopViews="true" '
        f'android:layout_marginLeft="{left}dp" android:layout_marginTop="{top}dp" android:layout_marginRight="{right}dp" android:layout_marginBottom="{bottom}dp" />\n'
        "</FrameLayout>\n"
    )


ITEM_LAYOUT = (
    f'<?xml version="1.0" encoding="utf-8"?>\n<FrameLayout {apk.NS} android:layout_width="match_parent" android:layout_height="match_parent">\n'
    '    <ImageView android:id="@+id/img" android:layout_width="match_parent" android:layout_height="match_parent" android:scaleType="fitCenter" />\n'
    "</FrameLayout>\n"
)
PAGED_LAYOUT = (
    f'<?xml version="1.0" encoding="utf-8"?>\n<FrameLayout {apk.NS} android:layout_width="match_parent" android:layout_height="match_parent">\n'
    '    <ImageView android:id="@+id/img" android:layout_width="match_parent" android:layout_height="match_parent" android:scaleType="fitCenter" />\n'
    '    <LinearLayout android:layout_width="match_parent" android:layout_height="match_parent" android:orientation="horizontal">\n'
    '        <ImageView android:id="@+id/b0" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" />\n'
    '        <ImageView android:id="@+id/b1" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" />\n'
    "    </LinearLayout>\n</FrameLayout>\n"
)


def metas():
    with open(os.path.join("widgets", "live", "widgets.json")) as f:
        return json.load(f)


def receiver(meta):
    actions = EVENTS + meta.get("actions", [])
    filters = "\n".join(f'                <action android:name="{a}" />' for a in actions)
    key = meta["class"].lower()
    return (
        f'        <receiver android:name=".{meta["class"]}" android:label="{meta["label"]}" android:exported="true">\n'
        f"            <intent-filter>\n{filters}\n            </intent-filter>\n"
        f'            <meta-data android:name="android.appwidget.provider" android:resource="@xml/{key}" />\n'
        "        </receiver>\n"
    )


def manifest(items):
    perms = "\n".join(f'    <uses-permission android:name="android.permission.{p}" />' for p in PERMISSIONS)
    receivers = "".join(receiver(m) for m in items)
    return (
        f'<?xml version="1.0" encoding="utf-8"?>\n<manifest {apk.NS} package="{PACKAGE}">\n'
        f'    <uses-sdk android:minSdkVersion="{apk.MIN_SDK}" android:targetSdkVersion="{apk.TARGET_SDK}" />\n{perms}\n'
        '    <queries>\n        <package android:name="com.nothing.weather" />\n        <package android:name="com.google.android.deskclock" />\n        <intent>\n            <action android:name="android.intent.action.MAIN" />\n            <category android:name="android.intent.category.LAUNCHER" />\n        </intent>\n    </queries>\n'
        '    <application android:label="Kuromi Widgets" android:hasCode="true">\n'
        f"{receivers}"
        '        <service android:name=".MediaListener" android:label="Kuromi Widgets" android:exported="true" android:permission="android.permission.BIND_NOTIFICATION_LISTENER_SERVICE">\n'
        '            <intent-filter>\n                <action android:name="android.service.notification.NotificationListenerService" />\n            </intent-filter>\n'
        "        </service>\n"
        "    </application>\n</manifest>\n"
    )


def sprite(name, layer, size, grid, root):
    img = Image.new("RGBA", (size + 20, size + 20), (0, 0, 0, 0))
    dots.paste_dots(img, layer, 10, 10, size, grid)
    img.crop(img.getbbox()).save(os.path.join(root, "res", "drawable-nodpi", name + ".png"))


def places_java():
    path = "places.json" if os.path.exists("places.json") else "places.example.json"
    with open(path) as f:
        data = json.load(f)
    cities = ", ".join(f'"{c["name"]}"' for c in data["cities"])
    spots = ", ".join("{%s, %s}" % (c["lat"], c["lon"]) for c in data["cities"])
    names = ", ".join(f'"{c["name"]}"' for c in data["clocks"])
    zones = ", ".join(f'"{c["zone"]}"' for c in data["clocks"])
    return (
        "package com.kuromi.live;\n\nclass Places {\n"
        f"    static final String[] CITY = {{{cities}}};\n"
        f"    static final double[][] AT = {{{spots}}};\n"
        f"    static final String[] CLOCK_NAME = {{{names}}};\n"
        f"    static final String[] CLOCK_ZONE = {{{zones}}};\n"
        "}\n"
    )


def build(out_dir):
    items = metas()
    root = os.path.join("build", "work", "live")
    shutil.rmtree(root, ignore_errors=True)
    for sub in ("res/drawable-nodpi", "res/layout", "res/xml", "classes", "out", "gen"):
        os.makedirs(os.path.join(root, sub))
    sprite("face", dots.face_layer(), 440, 36, root)
    sprite("cloud", dots.glyph_layer(glyphs.d_cloud), 440, 34, root)
    sprite("phone", dots.glyph_layer(glyphs.d_phone), 440, 38, root)
    sprite("earbuds", dots.canvas_layer(glyphs.earbuds), 440, 38, root)
    for meta in items:
        key = meta["class"].lower()
        preview = Image.open(os.path.join("previews", meta["preview"] + ".png")).convert("RGBA")
        preview.thumbnail((420, 420))
        preview.save(os.path.join(root, "res", "drawable-nodpi", f"prev_{key}.png"))
        with open(os.path.join(root, "res", "xml", key + ".xml"), "w") as f:
            f.write(apk.widget_info(meta["cells"], preview=f"prev_{key}"))
    with open(os.path.join(root, "res", "layout", "w_layout.xml"), "w") as f:
        f.write(SINGLE_LAYOUT)
    with open(os.path.join(root, "res", "layout", "w_music.xml"), "w") as f:
        f.write(MUSIC_LAYOUT)
    with open(os.path.join(root, "res", "layout", "w_paged.xml"), "w") as f:
        f.write(PAGED_LAYOUT)
    with open(os.path.join(root, "res", "layout", "w_clockitem.xml"), "w") as f:
        f.write(CLOCK_ITEM)
    for meta in items:
        if "margin" in meta:
            with open(os.path.join(root, "res", "layout", "w_" + meta["class"].lower() + ".xml"), "w") as f:
                f.write(stack_layout(meta["margin"]))
    with open(os.path.join(root, "res", "layout", "w_item.xml"), "w") as f:
        f.write(ITEM_LAYOUT)
    photos.frame_overlay().save(os.path.join(root, "res", "drawable-nodpi", "photo_frame.png"))
    with open(os.path.join(root, "AndroidManifest.xml"), "w") as f:
        f.write(manifest(items))
    with open(os.path.join(root, "gen", "Places.java"), "w") as f:
        f.write(places_java())
    sources = (
        [os.path.join(root, "gen", "Places.java")]
        + glob.glob(os.path.join("android", "java", "*.java"))
        + glob.glob(os.path.join("widgets", "live", "*.java"))
    )
    apk.run(
        "java",
        "-jar",
        ECJ,
        "-source",
        "8",
        "-target",
        "8",
        "-bootclasspath",
        apk.ANDROID_JAR,
        "-proc:none",
        "-nowarn",
        "-d",
        os.path.join(root, "classes"),
        *sources,
    )
    classes = glob.glob(os.path.join(root, "classes", "**", "*.class"), recursive=True)
    out = os.path.join(root, "out")
    apk.run(apk.tool("d8"), "--min-api", apk.MIN_SDK, "--lib", apk.ANDROID_JAR, "--output", out, *classes)
    target = os.path.join(out_dir, "kuromi-live.apk")
    apk.package(
        os.path.join(root, "res"),
        os.path.join(root, "AndroidManifest.xml"),
        target,
        os.path.join(root, "pkg"),
        dex=os.path.join(out, "classes.dex"),
    )
    shutil.rmtree(root)
    return target
