# Eligo Android

Eligo is an Android client for a community activity and social platform designed to help older adults discover and join local activities. The app is built with Kotlin, Jetpack Compose, and Material 3, with large, clear controls and an activity-first experience.

## Features

- Discover local activities and browse activity details.
- Browse a community feed and create posts.
- View profiles, discover friends, and manage favorites and activity participations.
- Browse conversations and open chat screens.
- Edit profile and account settings.

The app connects to the Eligo backend for data and network features. A running backend is required to use those features; the Android client can be built without one.

## Technology

- Kotlin 2.0.21
- Jetpack Compose and Material 3
- Android Gradle Plugin 8.5.2
- Gradle 8.14
- Android SDK 34 (minimum Android API level 24)
- Retrofit, OkHttp, and Moshi

## Requirements

- Android Studio with Android SDK Platform 34 installed.
- JDK 17.
- An Android emulator or a USB-connected Android device to run the app.
- The Eligo backend on `http://localhost:8080` for emulator API access.

## Build and run

1. Clone this repository and open its root directory in Android Studio.
2. Install Android SDK Platform 34 when prompted, then sync the Gradle project.
3. Start the Eligo backend and make its API available at `http://localhost:8080/api/v1/`.
4. Start an emulator, or connect an Android device with USB debugging enabled.
5. Select the `app` run configuration in Android Studio and click **Run**.

The debug build uses `http://10.0.2.2:8080/api/v1/` as its API base URL. The `10.0.2.2` address lets the Android emulator reach the host computer's `localhost`. On a physical device, change the debug `API_BASE_URL` in `app/build.gradle.kts` to the host computer's LAN address, for example `http://192.168.1.10:8080/api/v1/`. Make sure the device and computer are on the same network and that the backend accepts connections from the device.

To build a debug APK on Windows from PowerShell:

```powershell
.\gradlew.bat :app:assembleDebug
```

The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

## Project layout

```text
.
|-- app/
|   |-- src/main/java/     # Kotlin application, UI, data, and repositories
|   |-- src/main/res/      # Android resources
|   `-- build.gradle.kts   # Android app configuration and dependencies
|-- gradle/wrapper/        # Pinned Gradle wrapper configuration
|-- business-plan.md       # Product and business plan
|-- ppt/                   # Project presentation materials
|-- build.gradle.kts       # Root Gradle plugin configuration
`-- settings.gradle.kts    # Project and dependency repository settings
```

## Managing project files

- Keep application code and Android resources under `app/src/main/`; keep build and dependency configuration in the Gradle files.
- Keep the Gradle wrapper and its version configuration in version control so contributors use a consistent Gradle version.
- Do not commit generated output such as `.gradle/`, `build/`, `app/build/`, APKs, or AABs. These are covered by `.gitignore`.
- `local.properties` contains a machine-specific Android SDK path. Keep it local and out of version control; Android Studio can create it for each developer.
- Keep credentials and machine-specific service settings out of source control. Use a documented local configuration approach for any future secrets.
- Keep backend source in its own repository or clearly separated project, and maintain an API contract so client and server changes stay compatible.
- Commit related changes in small, descriptive commits, and use feature branches for work that needs review.

## License

This project is licensed under the Apache License, Version 2.0. See [LICENSE](LICENSE) for the full text.
