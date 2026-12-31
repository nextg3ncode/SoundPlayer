# Quantum Browser (Android 14+)

Native Kotlin Android browser with:
- One SoundCloud workspace opened at `https://m.soundcloud.com/cvzwk`
- Three Suno workspaces
- Separate Chromium WebView data directories for SoundCloud and each Suno workspace
- Per-workspace Google account management and sign-out navigation
- User-started foreground service notification to improve background process priority
- HTTPS-only top-level navigation, safe browsing, blocked file/content access, and SSL error cancellation

## Build requirements
- Android Studio Ladybug or newer
- JDK 17
- Android SDK Platform 35
- Android Gradle Plugin 8.7.3 (Gradle 8.9)
- Android 14 (API 34) device or newer

## Build APK
1. Open this folder in Android Studio.
2. Allow Gradle sync and install the Android SDK Platform 35 if prompted.
3. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
4. Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`.

Or from a terminal with Gradle 8.9 installed:
```bash
gradle assembleDebug
```

## Session isolation
Android WebView requires `WebView.setDataDirectorySuffix()` to be called before creating any WebView in a process. This project starts:
- SoundCloud in process `:soundcloud`
- Suno workspace 1 in process `:suno1`
- Suno workspace 2 in process `:suno2`
- Suno workspace 3 in process `:suno3`

The application sets a unique Chromium data-directory suffix in each process. Cookies, local storage, and WebView cache are therefore separated by workspace. Android's app-private data remains protected by the OS.

## Google account management
Use **Google account** within a workspace to open `accounts.google.com`. Use **Sign out** to open Google's sign-out flow in that workspace. Google may change its sign-in UX or restrict embedded user-agent authentication. If Google refuses embedded sign-in, use the system browser / Chrome and the supported sign-in method; do not attempt to bypass Google's security controls.

## Background audio and battery
Tap **Enable background** in the SoundCloud workspace while the activity is visible. Android 14 requires a foreground-service type and permission; this app declares `mediaPlayback` and posts a persistent notification. Use its Stop action or **Stop background** to stop it.

Important limitations:
- A foreground service raises process priority; it cannot prevent Android or an OEM battery manager from killing the app.
- A foreground service does not override SoundCloud's own playback policy, WebView renderer lifecycle, media session behavior, or Android audio focus.
- WebView audio background behavior can vary by Android release, device firmware, and website. Test on the target device.
- The app intentionally does not use an always-on wake lock, polling loop, hidden audio, or battery-optimization exemption. Those approaches waste power and cannot guarantee survival.
- Android 13+ prompts for notification permission when background playback is enabled. Grant it to show the persistent notification.
- The service notification is a process-priority companion, not a native SoundCloud MediaSession integration. Media controls inside the notification are limited to Stop.

## Security boundaries
This app does not bypass CORS, same-origin policy, Google authentication protections, or iframe restrictions. Sites are opened directly in WebView. It does not inject code into Suno or SoundCloud and does not extract account credentials.

## Notes
This is a functional starter implementation. Test login and playback on a real device. Websites can block or limit embedded WebView user agents; if so, the safe fallback is opening that site in Chrome or another supported browser.
