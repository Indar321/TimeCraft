# TimeCraft

A native Wear OS companion app project for personalized watch-face discovery, activity insights and important-date reminders.

## Current status — prototype 0.1.0

This first commit creates the Android Studio project and a Wear OS Compose prototype with:
- Watch-face style selector: Digital Sport, Industrial, Luxury Minimal and Photo Face.
- A simple on-watch preview concept.
- Fitness and important-date sections clearly marked as planned integrations.

**Important:** these screens are an early companion-app prototype. They do not yet install native watch faces, read health data, save custom designs or schedule reminders.

## Tech
- Kotlin
- Android Gradle Plugin 8.7.3
- Kotlin Android plugin 2.0.21
- Jetpack Compose and Compose for Wear OS
- Java 17
- Minimum SDK 30 (Wear OS 3+)

## Open in Android Studio
1. Clone this repository.
2. Open the project root in Android Studio.
3. Use JDK 17 and allow Gradle sync.
4. Run the `app` configuration on a Wear OS emulator or supported watch.

## Roadmap
1. Native Watch Face Format (WFF) watch-face packages for Wear OS 4+.
2. Persisted customization: colour, typography, complications and saved presets.
3. Photo picker and user-selected backgrounds.
4. Fitness data through Wear Health Services, with permission handling.
5. Birthday, anniversary and countdown reminders.
6. Companion-phone support and watch/phone data sync.
7. Automated build and release workflow.

## Design note
Collections may take inspiration from broad categories such as retro digital, rugged industrial and luxury minimal. TimeCraft will use original artwork and branding rather than copying third-party logos or proprietary watch-face designs.
