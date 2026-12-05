# Signage Player (Fire OS)

A small Android app for Fire TV sticks that run **Fire OS** (the older, Android-based sticks).
It shows one web page full-screen, keeps the screen on, and keeps that page showing on its own.

It does **not** run on sticks with **Vega OS** (Fire TV Stick 4K Select, 2026 Fire TV Stick HD).
Check a stick under **Settings → My Fire TV → About**.

## What it does

- Opens your page full-screen with no browser bars.
- Keeps the screen awake.
- If the page can't load, shows a message and tries again every 30 seconds.
- Reloads as soon as Wi-Fi comes back after a drop.
- Reloads on a timer (every 60 minutes by default; 0 turns it off).
- Rebuilds the page if the browser engine crashes or runs out of memory.
- Restarts itself a few seconds after an app crash (stops after 3 crashes in 10 minutes,
  so a broken build can't loop forever).
- Lets video players on the page go full-screen; Back returns to the page.
- Allows protected (DRM) video on the page; camera and microphone requests are always refused.
- Opens by itself when the stick starts up (see "Starting at boot" below).
- "Desktop mode" (on by default) asks sites for their desktop layout, like Fully Kiosk's setting.
- One Back press can't close it by accident; pressing Back twice within 3 seconds closes it.
  The Home button still leaves the app.

## Setting your link

On first run the app opens a **Set up this sign** screen (with a **Use the demo sign**
button). If someone skips it, the TV shows a built-in screen telling them to press Menu.

To set or change the link, pick any one of these:

1. **Before building (your own builds only):** set `defaultSignageUrl` in `app/build.gradle.kts`
   so sticks start on your page with no set-up. Leave it empty for the public app.
2. **On the stick:** press the remote's **Menu (≡)** button while the player is showing.
   Change the link, reload time or desktop mode and choose **Save**.
3. **Over ADB from your computer:**
   ```
   adb shell am start -n com.signage.player/.MainActivity --es url "https://your-page.example"
   ```

## Building

You need JDK 17 and the Android SDK (Android Studio installs both).

```
./gradlew assembleRelease
```

The app file is written to `app/build/outputs/apk/release/app-release.apk`.

If `gradlew` is missing, run `gradle wrapper --gradle-version 8.10.2` once
(or open the folder in Android Studio, which creates it).

Release builds are signed with the permanent key when `signing.properties` exists
(create both once with `bash tools/make-signing-key.sh`; neither is ever committed).
Without it they fall back to your computer's debug key, which is fine for testing only.
Keep the key file and its password backed up: Android refuses an update signed with a
different key, so a lost key means everyone has to uninstall and reinstall.

## Installing on a stick

On the stick: **Settings → My Fire TV → About**, click the device name 7 times, then in
**Developer Options** turn on **ADB debugging** (and **Install unknown apps** for Downloader
if you use option B).

**A. ADB over Wi-Fi (best while testing)**

Find the stick's IP address under **Settings → My Fire TV → About → Network**, then:
```
adb connect 192.168.x.x
adb install -r app/build/outputs/apk/release/app-release.apk
```
Accept the "Allow USB debugging?" prompt on the TV the first time.

**B. Downloader (no computer next to the stick)**

Put `app-release.apk` on your website, then type that link into the Downloader app
and choose **Install**.

## Starting at boot

The app asks to be opened when the stick finishes starting up.
On Fire OS 8 sticks, Android's rules may block that. Test it once per stick model:
unplug the stick, plug it back in, and see whether the player comes up.
If it doesn't, install the free **Launch on Boot** app and pick **Signage Player** in it
(only the top option turned on), as in the original Fully Kiosk guide.

Also set **Settings → Display → Screensaver → Start Time → Never**.

## Project layout

| File | What it is |
|---|---|
| `app/src/main/java/com/signage/player/MainActivity.kt` | The full-screen player |
| `app/src/main/java/com/signage/player/SettingsActivity.kt` | The Menu-button settings screen |
| `app/src/main/java/com/signage/player/BootReceiver.kt` | Opens the player at start-up |
| `app/src/main/java/com/signage/player/Prefs.kt` | Saved settings and their defaults |
| `app/build.gradle.kts` | Default link, reload time, desktop mode |
