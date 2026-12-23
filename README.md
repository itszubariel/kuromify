# Kuromify

My setup for turning my Nothing Phone (3a) into a Kuromi phone: dot-matrix widgets in the style of Nothing's own, a matching wallpaper, lock screen and keyboard. It's a personal project and I'm just hosting it here, so don't expect support or releases, but feel free to borrow anything. The widgets are plain APKs built with the Android command line tools, with no Android Studio or Gradle.

Project page: https://github.com/itszubariel/kuromify

Three are generated pictures (one of them a live analog clock) and eleven are live widgets drawn by one small Java app.

| | Widget | Size | What it does | Source |
|---|---|---|---|---|
| <img src="previews/dot-clock.png" width="170"> | **Dot Clock** | 2x2 | Live analog clock with dotted hands. | [`widgets/art/dot_clock.py`](widgets/art/dot_clock.py) |
| <img src="previews/dot-star.png" width="170"> | **Dot Star** | 2x2 | Sparkle burst. | [`widgets/art/dot_star.py`](widgets/art/dot_star.py) |
| <img src="previews/dot-frame.png" width="170"> | **Dot Frame** | 2x2 | Heart ring around Kuromi. | [`widgets/art/dot_frame.py`](widgets/art/dot_frame.py) |
| <img src="previews/dot-photos.png" width="170"> | **Dot Photos** | 2x2 | Framed photos picked from your gallery favourites (shuffled daily, changes every 20 minutes). Tap the right half for the next one, the left half for the previous one. | [`widgets/live/PhotosW.java`](widgets/live/PhotosW.java) |
| <img src="previews/weather.png" width="170"> | **Kuromi Weather** | 3x2 | Current temperature, condition and the next four days from Open-Meteo. Swipe up or down to switch between the cities in `places.json`; tap to open the weather app. | [`widgets/live/WeatherW.java`](widgets/live/WeatherW.java) |
| <img src="previews/battery.png" width="170"> | **Kuromi Battery** | 3x2 | Battery level, charging bolt and a cute status line. | [`widgets/live/BatteryW.java`](widgets/live/BatteryW.java) |
| <img src="previews/calendar.png" width="170"> | **Kuromi Calendar** | 3x2 | Current month grid with today highlighted. | [`widgets/live/CalendarW.java`](widgets/live/CalendarW.java) |
| <img src="previews/moon-phase.png" width="170"> | **Kuromi Moon Phase** | 2x2 | Moon phase and percentage lit, computed from the date. | [`widgets/live/MoonW.java`](widgets/live/MoonW.java) |
| <img src="previews/world-clock.png" width="170"> | **Kuromi World Clock** | 2x2 | Big dot-matrix time and date (drawn by a live text clock, so it never needs a refresh). Swipe up or down to switch between the two time zones in `places.json`; tap to open the clock app. | [`widgets/live/ClockW.java`](widgets/live/ClockW.java) |
| <img src="previews/steps.png" width="170"> | **Kuromi Steps** | 2x2 | Steps counted since the widget first ran today, with a progress row. | [`widgets/live/StepsW.java`](widgets/live/StepsW.java) |
| <img src="previews/music.png" width="170"> | **Kuromi Music** | 2x2 | Last played track and artist from your music app (system sounds are ignored) with previous, play/pause and next. Tapping the rest of the widget opens the music app. | [`widgets/live/MusicW.java`](widgets/live/MusicW.java) |
| <img src="previews/earbuds.png" width="170"> | **Kuromi Earbuds** | 2x2 | Shows LISTEN, and when Bluetooth earbuds connect it shows their name and battery level if the earbuds report one. | [`widgets/live/EarbudsW.java`](widgets/live/EarbudsW.java) |
| <img src="previews/screen-time.png" width="170"> | **Kuromi Screen Time** | 2x2 | Time spent in apps today, with a row of dots filling toward eight hours. | [`widgets/live/ScreenTimeW.java`](widgets/live/ScreenTimeW.java) |
| <img src="previews/next-alarm.png" width="170"> | **Kuromi Next Alarm** | 2x1 | Time and day of your next alarm, or a cosy message when none is set. Tap to open your alarms. | [`widgets/live/AlarmW.java`](widgets/live/AlarmW.java) |

Art widget previews are rendered by the build. The live widget previews are screenshots from a real phone (the music title is replaced with a neutral one).

## Layout

```
widgets/art/        one Python file per art widget: label, package, size and render()
widgets/live/       one Java class per live widget, plus widgets.json (label, size, preview)
android/java/       K.java (base class), PagedW.java (tap to page) and MediaListener.java
android/            APK packaging and the two builders (art widgets, live app)
kuromi/             drawing library: Kuromi face, glyphs, dot-matrix rendering, dot font, photo frames
previews/           one image per widget
wallpaper/          wallpaper generator and the generated wallpaper
scripts/            setup, install and the edge margin checker
build.py            builds every APK into build/apks/
```

## Build and install

Needs Python 3, a JDK, adb and the Android SDK command line tools (build-tools 36.1.0 and platform android-36 under `~/Android/Sdk`; set `ANDROID_SDK`, `ANDROID_BUILD_TOOLS` or `ANDROID_PLATFORM` to override).

```
./scripts/setup.sh
.venv/bin/python build.py
./scripts/install.sh
```

`build.py previews` redraws the previews of the art widgets. `install.sh` also grants the permissions the live widgets need: activity recognition (steps), photo access (Dot Photos), Bluetooth (earbuds), usage access (screen time), exact alarms and notification access (music). `scripts/check_margins.py` flags art that sits too close to a widget's edge.

APKs are signed with a throwaway debug key made by `setup.sh`. Reinstalling over a build signed with a different key fails; uninstall first.

## Adding a widget

Art widget: copy a file in `widgets/art/` and edit `LABEL`, `PACKAGE`, `CELLS` and `render()`, which returns a PIL image.

Live widget: add a Java class in `widgets/live/` extending `K` (implement `cells()`, `every()` and `draw()`) or `PagedW` for tap-to-page widgets, then add it to `widgets/live/widgets.json` with a preview image.

## Notes

- Cities and the two clock time zones come from `places.json`. Copy `places.example.json` to `places.json` and edit it; that file is git-ignored so your own places stay private.
- Widgets cannot receive horizontal swipes, because Android uses them to change home screen pages. Weather and the clock are stack widgets (`StackW`) that swipe vertically one card at a time. Android draws the next cards peeking out behind the stack, so the stack is made larger than the widget (negative margins in `widgets.json`) and the peeking cards fall outside and get clipped. Dot Photos uses taps on the left and right half instead.
- The dots use Nothing's `NDot57` system font, which only exists on Nothing phones.
- `MediaListener` is a notification listener that also acts as a heartbeat: it triggers the clock every minute and the battery on charge changes.
- Phone settings used: wallpaper set on lock and home screens with Atmosphere off, then Customisation > Theme & Style > Dynamic, dark theme, third (purple and pink) colour swatch.
- Keyboard: HeliBoard 4.2 (open source, set as the input method). Appearance > Style: Rounded, key borders on, Colours (night) > User-Defined: keyboard background `ff12081f`, key background `ff271236`, space bar `ff3a1d52`, and `wallpaper/kuromi_keyboard.png` as the night background image.
- Lock screen: `wallpaper/kuromi_lockscreen.png` (the wallpaper plus a small Kuromi and hearts to the right of the clock; the lock screen editor zooms the image by about 1.14, which the script corrects for), set for the lock screen only. Nothing OS only allows its own widgets and clock on the lock screen.
- `wallpaper/make_wallpaper.py` writes the wallpaper, the lock screen image and the keyboard image into `wallpaper/`.
