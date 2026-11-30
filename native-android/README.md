# Lab Browser — Native Android app

This is the first native Android client for Lab Browser. Unlike the Telegram Mini App, it loads websites as top-level pages in Android System WebView, so websites that reject iframe embedding can render normally.

## Open and build

1. Install Android Studio and Android SDK API 35.
2. Open this `native-android` folder as a project.
3. Use JDK 17 and allow Gradle sync to finish.
4. Run the `app` configuration on an Android device or emulator.

The project uses Android Gradle Plugin 8.7.3 and Kotlin 2.0.21. If the Gradle wrapper is absent, generate it from Android Studio or with Gradle 8.9.

## Included in this first native foundation

- Top-level Android WebView navigation (not an iframe)
- Address/search field with Google search fallback
- Multiple independent WebView tabs and tab picker
- Back, forward, reload and home controls
- Android DownloadManager integration
- Safe Browsing callback, strict TLS error handling and mixed-content blocking
- File access restrictions and third-party cookies disabled

## Security and product boundaries

- HTTPS is required; cleartext HTTP is disabled at application level.
- SSL certificate errors are always cancelled. Never add a "proceed anyway" bypass.
- JavaScript and DOM storage are enabled for modern sites. Do not add a JavaScript bridge to untrusted pages.
- This is Android System WebView, not a separately bundled Chromium build. Some sites may still detect WebView or require extra compatibility work.
- The first build does not claim private/incognito mode, synced bookmarks/history, desktop extensions, or full Chrome feature parity.
- Downloads use Android DownloadManager and appear in the device Downloads UI.

## Telegram Mini App relationship

The existing website remains the Telegram Mini App. Telegram Mini Apps run inside Telegram's WebView and cannot replace it with an independent browser engine or bypass sites' frame restrictions. The Mini App should focus on app navigation, search, bookmarks and history, and open incompatible destinations using Telegram's supported external-link flow. The native Android app is the full-page browsing surface.
