# TimeCraft

TimeCraft is a Kotlin + Jetpack Compose time-management and watch-customization app prototype. The existing Android app has been redesigned in place; this is not a second app or a separate repository.

## Current interface

- Dark premium dashboard with bright lime, coral, cyan and violet accent cards.
- Bottom navigation for Home, Faces, Tasks and Settings.
- Watch-face style gallery with Digital Sport, Industrial, Luxury Minimal, Travel Mode, Fitness Pulse and Photo Face concepts.
- Selectable face styles and accent colours saved locally.
- Task creation, completion and deletion in the app session.
- Important dates with countdowns, local persistence and scheduled 9:00 AM reminders.
- Settings UI for music, activity, heart-rate and notification preferences.
- Honest empty states where live account, media and health integrations are not connected.

## Not yet implemented / not production-ready

- Native installable Wear OS Watch Face Format (WFF) packages. The face gallery is currently a visual customization preview, not an installed system watch face.
- Live music playback controls and media-session integration.
- Health Services integration for real steps, heart rate, calories, distance and workout sessions.
- Account authentication, cloud sync and multi-device backup.
- Full watch-to-phone connection and synchronization.
- Hardware testing and release signing.

## Build

- Android Gradle Plugin 8.7.3
- Kotlin 2.0.21 with Compose compiler plugin
- Gradle 8.9
- Java 17
- compileSdk 35 / minSdk 30

Open the repository root in Android Studio, select JDK 17, sync Gradle and run the `app` configuration on an Android emulator or device. GitHub Actions builds `:app:assembleDebug` on pushes to `main` and uploads `timecraft-debug-apk` when successful.

## Design principles

TimeCraft uses original visual concepts and its own branding. It does not reproduce third-party logos or exact proprietary watch-face designs.
