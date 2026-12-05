# Signage Player for Vega OS

The version of Signage Player for newer Fire TV sticks that run **Vega OS**
(Fire TV Stick 4K Select, 2026 Fire TV Stick 4K / HD). Older **Fire OS** sticks use the
Android app in the folder above.

It shows one web page full-screen with Amazon's WebView.

## What it does

- **First run:** opens a set-up screen asking for the page link.
- **Menu (≡) on the remote:** opens settings (link, reload timer, desktop mode).
- **Page fails to load:** shows "Can't load the page" and tries again every 30 seconds.
  That also covers Wi-Fi dropping and coming back.
- **Timed reload:** every 60 minutes by default; 0 turns it off.
- **Back:** ignored, so the sign can't be closed by accident. Pressing Back three times
  quickly closes the app.
- Settings are saved on the stick.

## Limits compared with the Fire OS app

| | Fire OS app | Vega app |
|---|---|---|
| Opens by itself at power-on | Yes (or with Launch on Boot) | **No.** Vega has no way for apps to start at boot. Open it again after a power cut. |
| Keeps the screen awake | Yes | **Not yet.** Set **Settings → Display → Screensaver → Never** on the stick. Doing it in the app needs a native module using Amazon's User Engagement API. |
| Restarts after a crash | Yes | No |
| Install without the Appstore | Yes (Downloader) | Only for developers (Developer Mode), or through Amazon's Live App Testing |

## Tools

Installed with Amazon's Vega SDK (in `~/vega`; the installer added `source ~/vega/env` to
your shell start-up files). Telemetry is turned off in `~/vega/telemetry/config.json`.

```
source ~/vega/env
npm install
npm test               # unit tests
npm run lint
npm run build          # release build → build/*-release/*.vpkg
```

Builds:

- `build/aarch64-release/signageplayer_aarch64.vpkg`: for Fire TV sticks (most are 64-bit ARM)
- `build/armv7-release/signageplayer_armv7.vpkg`: for 32-bit ARM devices
- `build/x86_64-release/signageplayer_x86_64.vpkg`: for the Vega Virtual Device

**The Vega Virtual Device can't run this app**: it doesn't include Amazon's WebView
module ("Module dependency not found: /com.amazon.kepler.webview_4"), so testing needs a
real Vega stick. On this machine the virtual device also only starts with
`vega virtual-device start --no-gl-accel`.

## Testing on a real Vega stick

1. Create a free Amazon Developer account at https://developer.amazon.com.
2. On the stick: **Settings → My Fire TV → About**, press the centre button 7 times, then
   **Developer options → Developer Mode → Continue**. Note the 6-character code.
3. On this computer:
   ```
   source ~/vega/env
   vega devmode login
   vega devmode enable-device --code <6-character code>
   ```
   The stick restarts. Check it with `vega device list`.
4. Install and open the app:
   ```
   vega run-app build/aarch64-release/signageplayer_aarch64.vpkg com.signage.player.main
   ```

Things to check on the stick: first-run set-up and typing a link with the on-screen
keyboard, the Menu button, Back being ignored (and three quick presses closing it),
the retry screen when Wi-Fi is off, whether the screensaver still appears, and what
happens after unplugging the stick.

## Publishing to the Amazon Appstore

1. Add an app icon (`[package.icon]` in `manifest.toml`; the build warns it's missing).
2. Raise `build-number` in `manifest.toml` for every upload.
3. Upload the `.vpkg` files in the Amazon Developer Console. Live App Testing lets you
   install it on your own sticks before it's public.
4. In the listing, say clearly that the app must be reopened after the TV loses power.
