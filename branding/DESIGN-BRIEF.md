# Design brief: Signage Player

## The product

**Signage Player** (working name, may change) is a free app that turns an Amazon Fire TV stick
into a digital sign. You give it the link to any web page, and it shows that page full-screen
on the TV, all day, without anyone touching it.

- **Who it's for:** small businesses and organisations without IT staff: cafés, gyms, salons,
  offices, churches, schools, shop counters, waiting areas. Not technical people.
- **What it does:** keeps the screen awake, hides all browser bars, retries if the page won't
  load, reloads when Wi-Fi comes back, reloads on a timer, restarts itself after a crash, and
  opens itself when the TV powers on. The Back button can't close it by accident.
- **How it's set up:** entirely with the TV remote. Press the remote's Menu (≡) button to enter
  or change the page link.
- **Price and privacy:** completely free. No account, no ads, no tracking or analytics in the
  app or on the website.
- **Works on:** Fire TV sticks running **Fire OS** (e.g. Fire TV Stick 4K Max). It does **not**
  work on newer sticks running **Vega OS** (e.g. Fire TV Stick 4K Select), which only install
  apps from the Amazon Appstore.
- **Not affiliated with Amazon.** Must not use Amazon's logos, fonts, colours or product imagery.

## The feel we want

Modern, confident, clean and trustworthy, like a well-made product from a good small software
company. Simple enough that a café owner feels "I can do this in five minutes".

The current design was rejected as cheap and dated. Avoid:

- Clip-art or flat-rectangle icons; "monitor with a document on it" literalism
- Old-fashioned serif/"printed notice" styling, paper textures, retro looks
- Generic AI-template landing pages: gradient blobs, pill badges, a 3×2 grid of identical
  icon cards, stock slogans, emoji
- Any medical/hospital example content

## What to design

### 1. Website (download page)

One page, hosted as a static site on GitHub Pages. The app file is downloaded from GitHub
Releases (the button links there).

**Sections, in order:**

1. **Header:** logo + name; links to Install, Set up, Questions.
2. **Hero:** headline, one-sentence explanation, a big **Download for Fire TV** button, a small
   line under it ("Version 0.2.1 · 0.6 MB" is filled in automatically), and "Free. No account,
   no ads, no tracking." A visual of a TV showing an example sign (e.g. a café menu board or a
   gym timetable) would help.
3. **What it does:** the features above, in plain words.
4. **Check your stick first:** Fire OS works, Vega OS doesn't. How to check:
   Settings → My Fire TV → About.
5. **Install (4 steps):**
   1. Install the free **Downloader** app from the Appstore.
   2. Settings → My Fire TV → About → click the device name 7 times. Then Developer Options →
      Install unknown apps → turn on Downloader.
   3. In Downloader, type this site's address and press Go, then select **Download for Fire TV**.
      (The Fire TV's own Internet app can't download apps.)
   4. Choose Install, then Done.
6. **Set up (4 steps):**
   1. Open Signage Player from Your Apps & Channels.
   2. Enter your page's link (or choose **Use the demo sign** to try it).
      Press Menu (≡) any time to change it.
   3. Settings → Display → Screensaver → Start Time → Never.
   4. Unplug the stick and plug it back in: the sign should return on its own. If not, install
      the free Launch on Boot app.
7. **Questions:** Does it cost anything? What can I show? It doesn't start by itself after a
   restart. How do I leave the sign? (Home button.) My page looks like the phone version.
   (Turn on desktop mode.) Does it collect any data? Will it work on my new Fire TV stick?
8. **Footer:** "Free to use. Not affiliated with Amazon. Fire TV is a trademark of Amazon.com,
   Inc." and a link to releases and source code.

**Website requirements:**

- **Must work inside the Fire TV "Downloader" app's built-in browser, driven by a TV remote
  (arrow keys).** Every link and button needs a very visible focus state, large targets, and the
  download button near the top.
- Responsive from phones (360px) to 1080p TVs. Light and dark mode.
- **No third-party requests:** no external fonts, CDNs, analytics or images. Fonts must be
  bundled with the site (free licences are fine, e.g. Inter, Geist, Manrope).
- Plain HTML/CSS with a tiny bit of JavaScript; no framework or build step.
- Accessible: WCAG AA contrast, reduced-motion support.
- Small and fast.

### 2. App icon and Fire TV banner

- **Fire TV home-screen banner:** 320×180 (also 640×360). This is what people mostly see on the
  TV home screen, on a dark background. Should include the name.
- **App icon:** square, master at 512×512 (exported to 48, 72, 96, 144, 192). Must stay
  recognisable at 48px.
- The same mark is used as the website's logo and favicon.
- Deliver as SVG (vector) plus PNG exports.

### 3. On-TV screens (1920×1080, viewed from a couch, controlled by a remote)

- **Welcome screen:** shown when no page has been set yet. Must tell people to press
  **Menu (≡)** on the remote to set their page, and mention **Use the demo sign**.
- **Set-up screen:** title ("Set up this sign" on first run, "Sign settings" later), a field for
  the page link, a **Use the demo sign** button, a "Reload every … minutes (0 = never)" field,
  a "Show the desktop version of the page" on/off toggle, **Save** and **Not now / Cancel**
  buttons, and a hint: "Open this screen any time with the remote's Menu (≡) button."
  Very visible focus state for remote navigation; large text.
- **Error screen:** "Can't load the page (reason). Trying again in 30 seconds…"
- **Demo sign:** an example sign people can try (currently a café menu board with a live clock,
  a time-of-day menu and rotating notices). Should look like something a real business would
  be proud to put on a TV.

## Practical notes

- The name may change; keep it easy to swap.
- The icon, banner and website should feel like one brand.
- Text sizes on TV screens need to be readable from about 3 metres (10 feet).
