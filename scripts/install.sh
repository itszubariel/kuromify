#!/bin/bash
set -e
cd "$(dirname "$0")/.."
for apk in build/apks/*.apk; do
    adb install -r "$apk"
done
adb shell pm grant com.kuromi.live android.permission.ACTIVITY_RECOGNITION
adb shell pm grant com.kuromi.live android.permission.READ_MEDIA_IMAGES
adb shell pm grant com.kuromi.live android.permission.BLUETOOTH_CONNECT
adb shell appops set com.kuromi.live GET_USAGE_STATS allow
adb shell appops set com.kuromi.live SCHEDULE_EXACT_ALARM allow
adb shell cmd notification allow_listener com.kuromi.live/com.kuromi.live.MediaListener
