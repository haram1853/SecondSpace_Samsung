# Second Space — Samsung Galaxy

No-root Android app that provides a separate **in-app workspace** inspired by alternative Android interfaces.

## Current prototype
- Separate workspace screen inside the app (it does not replace Samsung One UI).
- App drawer with installed launchable apps, search, and app launching.
- Visual presets inspired by HyperOS, Nothing OS, ColorOS, Pixel UI, One UI, and OriginOS.
- Local theme persistence and animated screen transitions.
- The bottom **S** control opens the device's default Home app (normally Samsung One UI Home).

## No-root boundaries
This project is an application-level environment, not a second Android installation or Android user profile. Without privileged system access, it cannot isolate other apps' data, boot a second OS, replace the system notification shade/status bar/lock screen, or provide a truly separate Android user. Apps launched from this workspace still run in the normal Android environment.

## Build
Open in Android Studio and run **Build → Build APK(s)**, or use the GitHub Actions workflow.

Minimum Android version: 8.0 (API 26).
