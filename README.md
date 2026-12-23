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
- The Exercise tab now has a real start / pause / resume / end timer. Completed sessions persist to Room with actual start time, end time and elapsed duration; the session history is read back from Room.
- The phone Home screen reads the device's hardware step-counter sensor when available, with the Android Activity Recognition permission. The daily count starts from the first reading captured that day; it is not a retroactive midnight total.
- The Wear OS workout screen reads the watch's hardware heart-rate and step-counter sensors when present and after the user grants BODY_SENSORS / ACTIVITY_RECOGNITION. Unsupported sensors or denied permissions remain blank; no synthetic values are shown.
- Calories, distance, GPS routes and automatic exercise detection are still not implemented. Wear OS Health Services exercise-session tracking is the next integration stage.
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


## Native phone + Wear OS build

The project now contains two native Android application modules:

- `:app` — Android phone app (application ID `com.digitaltrade.timecraft`).
- `:wear` — Wear OS companion app (same application ID and package signing identity when built by the same CI workflow).

Both debug APKs are produced by GitHub Actions. The artifact bundle contains the phone APK and Wear OS APK. Install each APK on its matching device; the two packages are intended for separate devices.

### Current implementation stage

- Five phone navigation destinations: Home, Music, Exercise, Smartwatch and Profile.
- Room database foundation for profile, workout sessions, exercise sets, calendar items, playlists and watch-face preferences.
- Profile fields for name, email, age, gender, height and weight; profile save writes to Room on-device.
- Wear OS companion module with native Compose for Wear OS workout timer UI and a separate face-preview screen.
- Wearable Data Layer listener on the watch to receive face preferences.
- GitHub Actions builds both phone and watch debug APKs.

### Not yet complete

This is an incremental native build, not yet the finished fitness product. Health Services live sensor capture, offline watch workout persistence and replay sync, Watch Face Format packages / Watch Face Push, local background audio service, Spotify App Remote SDK authorization, media-to-workout automation, export/delete flows, profile photo picker, permission rationale screens and device-level QA remain future implementation steps.

No live sensor values are fabricated. A dash means no real reading is available. Spotify's official App Remote SDK must be supplied/configured with the developer app credentials and SDK distribution; do not commit secrets or SDK binaries to the repository.
