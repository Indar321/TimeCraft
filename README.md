# TimeCraft

A Kotlin Wear OS companion-app prototype for original watch-face concepts, personal event reminders and activity integrations.

## Implemented in this repository

- Wear OS Compose companion interface with Faces, Events and Fitness sections.
- Four style concepts: Digital Sport, Industrial, Luxury Minimal and Photo Face.
- On-watch style preview and five selectable accent colours.
- Selected style and accent colour saved locally with SharedPreferences.
- Add and delete birthdays, anniversaries and other dates.
- Persist event list locally and calculate a real days-to-go countdown.
- Schedule a local 9:00 AM reminder for a future event date and post a notification when permission is granted.
- GitHub Actions workflow to compile a debug APK and upload it as an artifact.

## Not yet implemented / not production-ready

- **Native installable Watch Face Format (WFF) watch-face packages.** The style preview in the companion app is not itself an installable watch face.
- Health Services integration for live steps, heart rate, calories, distance and exercise sessions. The Fitness screen intentionally shows connection status rather than fabricated readings.
- Photo picker and applying user photos as watch-face backgrounds.
- Watch/phone companion synchronization, cloud backup and a full editor for complications, fonts and layouts.
- Hardware testing on physical Wear OS watches and release signing.

## Build

- Android Gradle Plugin 8.7.3
- Kotlin 2.0.21 with the Compose compiler plugin
- Gradle 8.9
- Java 17
- compileSdk 35 / minSdk 30

Open the repository root in Android Studio, select JDK 17, sync Gradle and run the `app` configuration on a Wear OS emulator or watch. GitHub Actions builds ` :app:assembleDebug ` on pushes to `main`; the resulting APK is uploaded as the `timecraft-debug-apk` workflow artifact when the build succeeds.

## Design principles

Watch-face collections use broad visual directions such as retro digital, rugged industrial and luxury minimal, with original TimeCraft designs rather than third-party logos or exact copies of proprietary watch faces.
