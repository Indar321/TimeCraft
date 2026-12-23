# TimeCraft

TimeCraft is the existing Kotlin + Jetpack Compose project in this repository. The latest update expands the original app in place; it does not create a second project.

## Current app sections

- **Home:** daily overview, current watch-face preview, tasks, activity summaries and upcoming dates.
- **Watch Studio:** 11 original watch-face concepts, digital / analog / hybrid preview modes, six accent colours, and configurable seconds, date, steps, heart-rate, battery and weather complications.
- **Activity Lab:** walking, running, cycling, strength, yoga, swimming, hiking, HIIT, dance and other activity categories. Users can save manual workout sessions and review or delete their local history.
- **Daily Planner:** weekly date strip, task creation/completion/deletion, important dates, countdowns and local reminders.
- **Music Space:** favourite-track details and a music profile area prepared for future media-session controls.
- **Profile:** local profile details, personal watch-face preview, activity highlights and a phone ↔ Wear OS connection panel.
- **Device sync foundation:** Google Play services Wearable Data Layer discovers paired nodes and syncs the selected face, accent, display preferences, local profile, saved calendar events, workout history and favourite track. The transport is managed by Wear OS and can use Bluetooth or Wi-Fi.

## Important integration status

The app clearly distinguishes saved demo data from live device data:

- The profile screen currently saves a **local profile only**. Device Data Layer sync is a transport foundation, not an online account or cloud backup. It is not secure online authentication; a backend/auth provider is still required for real login, recovery and cloud sync.
- Workout entries are **manual logs**. Real steps, heart rate, calories, distance, GPS routes and automatic exercise detection require Wear Health Services / Health Services integration and runtime permissions.
- Music track details are saved manually. Playback controls, listening history and workout-to-music integration require Android media-session access and supported player integration.
- Watch Studio customizes an **in-app preview**. A native selectable Wear OS watch face still requires a Watch Face Format (WFF) module, watch-side installation and testing.
- Weather values and health complications are reserved preview slots; they do not display fabricated live readings.

## Build

- Android Gradle Plugin 8.7.3
- Kotlin 2.0.21 with Compose compiler plugin
- Gradle 8.9
- Java 17
- compileSdk 35 / minSdk 30

Open the repository root in Android Studio, select JDK 17, sync Gradle and run the `app` configuration on a compatible emulator/device. GitHub Actions builds `:app:assembleDebug` on pushes to `main` and uploads `timecraft-debug-apk` when successful.

## Design principles

TimeCraft uses original watch-face concepts inspired by the visual references supplied by the user. It does not reproduce third-party logos or exact proprietary watch-face designs.
