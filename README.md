# UVLD Android WebView app

This is an Android Studio project for a small in-app browser with a video-link detector.

## What it does

- Opens websites inside an Android WebView.
- Uses `WebViewClient.shouldInterceptRequest` to observe requests whose URL ends in common video/manifest extensions (MP4, M4V, WebM, MOV, OGG, M3U8, MPD).
- Scans the loaded page DOM for `<video>`, `<source>`, `currentSrc`, and `src`.
- Lists discovered URLs and allows copying them.
- No video files are downloaded or uploaded.

## Build the APK

1. Install Android Studio on a computer.
2. Open this project folder (`UVLD_WebView_Android`) in Android Studio.
3. Allow Gradle sync and install the Android SDK Platform 35 if prompted.
4. Choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. Find the APK under `app/build/outputs/apk/debug/app-debug.apk`.
6. Transfer it to your Android phone and install it. Android may ask you to allow installation from that file manager.

You need a computer with Android Studio to build this project as provided. The ZIP is source code, not an already-built APK.

## Important limitations

- WebView request interception observes many resource requests but is not a complete packet/network inspector. Some media requests, range requests, service-worker paths, Media Source Extensions (MSE), and player-internal streams may not expose a reusable direct URL.
- DOM scanning finds URLs exposed through video/source elements.
- `blob:` URLs are temporary and tied to the page context; copying one does not make it a standalone downloadable file.
- M3U8 and MPD are streaming manifests, not single MP4 files.
- DRM-protected streams are not decrypted, bypassed, or extracted.
- Some sites may not work in Android WebView due to browser compatibility, login, anti-bot checks, or unsupported codecs.
- The app does not inject a JavaScript bridge into remote websites. It uses native WebView callbacks and `evaluateJavascript` for page inspection.
- HTTPS is enforced for navigation; cleartext HTTP is disabled at the app level, though the address bar accepts only http/https URLs.
