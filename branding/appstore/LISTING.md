# Amazon Appstore listing: Signage Player (draft for approval)

Paste these into the Amazon Developer Console (App Setup). Limits are Amazon's.

## General information

- **App title:** Signage Player
- **App SKU:** com.signage.player
- **Category:** Utilities (closest fit; "Productivity" is the alternative)
- **Customer support email:** support@apptoolz.dev (forwards to your inbox)
- **Customer support website:** https://signage.apptoolz.dev/
  (enter both under My Settings → Company Profile; phone is optional)

## Availability and pricing

- **Price:** Free
- **Devices:** Fire TV only (Fire OS). Untick tablets and phones.

## Store listing

**Display title:** Signage Player

**Short description** (Fire TV shows the first 200 characters; max about 1,200):

> Turn your Fire TV into a digital sign. Show any web page full-screen, all day: menus,
> timetables, notices, dashboards. Free, with no account, no ads and no tracking.

(That's 186 characters, so all of it shows on Fire TV.)

**Long description** (max 4,000 characters; not shown on Fire TV, shown on the Amazon website):

> Signage Player turns a Fire TV stick into a digital sign for your business. Give it the
> link to any web page and it shows that page full-screen on your TV, and keeps it there.
>
> Built for screens nobody stands next to:
> • Keeps the screen on, with no browser bars.
> • If the page won't load, it shows a message and tries again every 30 seconds.
> • Reloads when Wi-Fi comes back, and on a timer you choose (every 60 minutes by default).
> • Restarts itself if it ever crashes.
> • Tries to open itself when the TV is switched on.
> • One press of Back won't close it by accident. Press Back twice to leave.
>
> Set up with the remote: on first launch, enter your page's link, or choose
> "Use the demo sign" to try it. Press Menu (≡) any time to change the link, the reload
> timer, or to show the desktop version of your page.
>
> What can you show? Anything that's a web page: a café menu, a gym class timetable, a
> lobby welcome screen, opening hours, a queue or order board, a dashboard or a slideshow.
>
> Private and free: no account and no ads, and we don't add any tracking. The app only
> connects to the page you enter.
>
> Tip: for a sign that's on all day, set Settings → Display → Screensaver → Start Time →
> Never on your Fire TV.

**Product feature bullets** (3–5):

1. Shows any web page full-screen and keeps the TV screen on
2. Recovers by itself: retries failed pages, reloads when Wi-Fi returns, restarts after crashes
3. Set up entirely with the remote, with a built-in demo sign to try
4. Free, with no account, no ads and no tracking

**Keywords:** digital signage, signage, kiosk, menu board, display, web page, dashboard,
business, sign, screen

## Policies and compliance

- **Does your app collect user data or transfer it to third parties?** No.
  (The app stores the page link and two settings on the device only. It sends nothing to us.
  Amazon's own Appstore wrapper adds Amazon analytics to every app; that's Amazon's
  collection, covered by Amazon's notice, and the privacy page says so.)
  A privacy policy URL is therefore optional; one is ready at
  https://signage.apptoolz.dev/privacy/ once published.
- **Content rating questionnaire:** None for all subject matter (violence, drugs, nudity,
  sex, intolerance, profanity, academic). Additional information:
  - Account creation / personal data collection: No
  - Advertisements: No
  - Gambling: No
  - Location: No
  - User-generated content / user-to-user communication: **No** (the app shows a web page
    chosen by the owner; there's no sharing or messaging inside the app).
    If Amazon's reviewer disagrees because the app can show any web page, answer Yes and
    explain this.
- **Export compliance:** the app uses only standard HTTPS from Android; certify as normal.

## Testing instructions (for Amazon's reviewer)

> No login is needed. On first launch, choose "Use the demo sign" and then Save to see the
> app working. Press Menu (≡) on the remote to open settings. Press Back twice to leave.
> The demo sign updates live (clock, rotating notices).

## Release notes (first release)

> First release.

## Assets (in this folder)

| Asset | File | Status |
|---|---|---|
| Fire TV app icon, 1280×720 | `firetv-app-icon-1280x720.png` | Draft: awaiting approval |
| Fire TV background, 1920×1080 | `firetv-background-1920x1080.png` | Draft: awaiting approval |
| Small icon, 114×114 | `icon-114.png` | Draft: awaiting approval |
| Large icon, 512×512 | `icon-512.png` | Draft: awaiting approval |
| Screenshot 1: demo sign | `screenshot-1-demo-sign.png` | Draft: awaiting approval |
| Screenshot 2: welcome screen | `screenshot-2-welcome.png` | Draft: awaiting approval |
| Screenshot 3: set-up screen | `screenshot-3-setup.png` | Draft: awaiting approval (captured from a Fire TV) |

## App file

Upload the release APK. Amazon removes our signature and re-signs it with an Amazon key, so
the Appstore version and the Downloader version can't update each other: switching between
them means uninstalling first.
