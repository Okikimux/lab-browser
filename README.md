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
