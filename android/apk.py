import os
import subprocess
import sys

SDK = os.environ.get("ANDROID_SDK", os.path.expanduser("~/Android/Sdk"))
BUILD_TOOLS = os.path.join(SDK, "build-tools", os.environ.get("ANDROID_BUILD_TOOLS", "36.1.0"))
ANDROID_JAR = os.path.join(SDK, "platforms", os.environ.get("ANDROID_PLATFORM", "android-36"), "android.jar")
NS = 'xmlns:android="http://schemas.android.com/apk/res/android"'
KEYSTORE = "debug.keystore"
MIN_SDK = "31"
TARGET_SDK = "35"


def run(*cmd):
    result = subprocess.run(cmd, capture_output=True, text=True)
    if result.returncode:
        print(result.stdout, result.stderr)
        sys.exit(1)


def tool(name):
    return os.path.join(BUILD_TOOLS, name)


def package(res_dir, manifest, out_apk, workdir, dex=None):
    os.makedirs(workdir, exist_ok=True)
    compiled = os.path.join(workdir, "res.zip")
    unsigned = os.path.join(workdir, "unsigned.apk")
    aligned = os.path.join(workdir, "aligned.apk")
    run(tool("aapt2"), "compile", "--dir", res_dir, "-o", compiled)
    run(
        tool("aapt2"),
        "link",
        "-o",
        unsigned,
        "-I",
        ANDROID_JAR,
        "--manifest",
        manifest,
        compiled,
        "--min-sdk-version",
        MIN_SDK,
        "--target-sdk-version",
        TARGET_SDK,
    )
    if dex:
        import zipfile

        with zipfile.ZipFile(unsigned, "a") as z:
            z.write(dex, "classes.dex")
    run(tool("zipalign"), "-f", "4", unsigned, aligned)
    os.makedirs(os.path.dirname(out_apk), exist_ok=True)
    run(tool("apksigner"), "sign", "--ks", KEYSTORE, "--ks-pass", "pass:android", "--key-pass", "pass:android", "--out", out_apk, aligned)


def widget_info(cells, receiver_layout="w_layout", preview="w_prev"):
    cw, ch = cells
    min_w = {1: 50, 2: 110, 3: 180, 4: 250}[cw]
    min_h = {1: 50, 2: 110, 3: 180}[ch]
    return (
        f'<?xml version="1.0" encoding="utf-8"?>\n<appwidget-provider {NS} android:minWidth="{min_w}dp" '
        f'android:minHeight="{min_h}dp" android:targetCellWidth="{cw}" android:targetCellHeight="{ch}" '
        f'android:updatePeriodMillis="0" android:initialLayout="@layout/{receiver_layout}" '
        f'android:previewImage="@drawable/{preview}" android:resizeMode="none" android:widgetCategory="home_screen" />\n'
    )
