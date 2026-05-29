# Spectrum

Spectrum is a native Android calendar + todo app built with Kotlin and Jetpack Compose. It is fully offline-first in this first version and uses local Room storage, seeded sample data, reminder scheduling with `AlarmManager`, periodic refresh with `WorkManager`, Hilt dependency injection, Navigation Compose, and a minimal Glance home-screen widget.

Package name: `com.owais.minimalcalendar`

## V1 Features

- Today agenda screen
- Calendar timeline screen
- Add/Edit event screen
- Add/Edit todo screen
- Spaces list and detail screens
- Settings screen
- Local sample data on first launch
- Offline Room persistence
- Basic recurring event support: none, daily, weekly, monthly
- Reminder scheduling for events and todos
- Glance home-screen widget scaffold

## Stack

- Kotlin
- Jetpack Compose
- Material 3
- Room
- Kotlin Coroutines + Flow
- Hilt
- WorkManager
- AlarmManager
- Navigation Compose
- Glance Widgets

## Project Structure

- `app/src/main/java/com/owais/minimalcalendar/data`: Room entities, DAO, database, repository implementations, seed data
- `app/src/main/java/com/owais/minimalcalendar/domain`: domain models, repository contracts, app use cases
- `app/src/main/java/com/owais/minimalcalendar/presentation`: Compose screens, navigation, theme
- `app/src/main/java/com/owais/minimalcalendar/reminders`: alarm + worker reminder scheduling
- `app/src/main/java/com/owais/minimalcalendar/widget`: Glance widget

## Requirements

- Android Studio Koala or newer
- Android SDK 35
- JDK 17

## Run In Android Studio

1. Open this folder in Android Studio.
2. Let Gradle sync using the included wrapper.
3. If Android Studio asks for an SDK path, install or point it to Android SDK 35.
4. Run the `app` configuration on an emulator with API 26+.

## Build From Terminal

```bash
./gradlew assembleDebug
```

The debug APK will be generated at:

`app/build/outputs/apk/debug/app-debug.apk`

## Notes

- The app seeds local sample spaces, events, and todos the first time the database is created.
- No backend is used.
- Google Calendar sync is intentionally not included yet; the architecture leaves room for a later read-only sync feature.
- Notifications on Android 13+ require the user to grant notification permission before reminders can appear.

## Verification Status In This Workspace

The repository has been scaffolded to be Android Studio-ready, but this environment does not currently have a Java runtime or Android SDK installed, so I could not execute `./gradlew assembleDebug` here. The missing local toolchain was:

- Java runtime
- Gradle/JDK-backed Android build environment

