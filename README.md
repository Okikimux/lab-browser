# Lab Browser

A lightweight, responsive browser-style web app with an embedded browsing view where sites allow it.

## Run locally
Serve this folder from a local web server (recommended for service-worker support), or deploy it to a static HTTPS host such as GitHub Pages or Vercel. Opening `index.html` directly also works for the core UI, but offline installation requires HTTPS or localhost.

## Features
- Multiple tabs with independent URL and back/forward stacks
- Embedded website view with external-browser fallback for sites that block framing
- Bookmarks with folders, editing, deletion, bookmarks bar and new-tab shortcuts
- Local browsing history with clear-history control
- Private-session toggle that suppresses Lab Browser local history writes
- Download link tracker (actual file transfer is handled by the device/browser)
- Google, Bing and DuckDuckGo search options
- Light, dark and system themes
- PWA manifest and service-worker caching for the app shell

## Important limitations
Lab Browser is a web app, not a standalone Chromium/WebKit browser engine. Websites can block iframe embedding, and browser security rules prevent this app from controlling cross-origin page navigation or downloads like a native browser. The downloads page tracks links; it does not manage the device's download queue. Private mode only suppresses local history inside this app and does not provide network anonymity or erase browser/network logs. Data is stored locally in the browser profile and is not synced between devices.

## Telegram Mini App

Lab Browser can also be opened inside Telegram as a Mini App. The optional `telegram.js` integration detects Telegram's WebApp SDK and enables Telegram theme matching, viewport expansion, the native Back button, and Telegram-aware external links. Outside Telegram, the regular web app continues to work normally.

### Connect the bot

1. Open [@BotFather](https://t.me/BotFather) and select your bot.
2. Use `/setmenubutton` and select `@LabBrowserBot`.
3. Set the button title to `Open Lab Browser` and the Web App URL to `https://lab-browser.vercel.app/`.
4. For a profile-level **Launch app** button, use BotFather's Mini App settings to configure the Main Mini App with the same HTTPS URL.

No bot token is required for this client-side launch setup. Do not put a bot token in frontend code.

## Native Android browser

A separate Android application project is now maintained in [`native-android/`](native-android/). It uses Android System WebView to load websites as top-level pages rather than embedding them in an iframe. This is the route for websites that refuse iframe embedding.

### Build the Android app

Open `native-android/` in Android Studio with JDK 17 and Android SDK 35, sync Gradle, then run the `app` configuration on a device or emulator. See [native Android setup and security notes](native-android/README.md).

### Two complementary clients

- **Telegram Mini App:** quick access to Lab Browser's web interface, saved launchpad and browser tools. Telegram controls the underlying WebView; incompatible sites open using Telegram's supported external-link flow.
- **Native Android app:** full-page navigation using Android System WebView, with independent tabs, back/forward, downloads through Android DownloadManager and Safe Browsing/TLS protections.

The native app is a separate Android build; it is not installed into Telegram. Android WebView is more compatible with normal top-level browsing than an iframe, but it is not a separately bundled Chromium browser and cannot guarantee compatibility with every website.
