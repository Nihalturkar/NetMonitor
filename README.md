# NetMonitor

A modern Android app for real-time network speed monitoring, per-app data usage tracking, and analytics — built with Jetpack Compose, Hilt, and Room.

## Features

- **Real-time Speed Monitor** — Live upload/download speed tracking with a foreground service
- **Per-App Data Usage** — See which apps are consuming the most data
- **Daily Usage Analytics** — Charts and trends for your daily/weekly data consumption
- **Data Limits & Alerts** — Set custom data limits and get notified when you're close
- **App Detail View** — Drill down into individual app usage statistics
- **Floating Speed Widget** — Overlay speed indicator on top of other apps
- **Auto-start on Boot** — Monitoring resumes automatically after device restart
- **Dark/Light Theme** — Material 3 dynamic theming support

## Tech Stack

| Layer | Technology |
|-------|-----------|
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM + Clean Architecture |
| DI | Hilt (Dagger) |
| Database | Room |
| Background | WorkManager + Foreground Service |
| Charts | Vico Compose Charts |
| Image Loading | Coil |

## Requirements

- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17
- Android SDK 35 (compileSdk)
- Min SDK 26 (Android 8.0)

## Setup & Build

### Clone the repository

```bash
git clone https://github.com/Nihalturkar/NetMonitor.git
cd NetMonitor
```

### Open in Android Studio

1. Open Android Studio
2. Select **File > Open** and choose the `NetMonitor` folder
3. Wait for Gradle sync to complete

### Build Debug APK

```bash
# Linux/macOS
./gradlew assembleDebug

# Windows
gradlew.bat assembleDebug
```

The debug APK will be at: `app/build/outputs/apk/debug/app-debug.apk`

### Build Release APK

```bash
# Linux/macOS
./gradlew assembleRelease

# Windows
gradlew.bat assembleRelease
```

The release APK will be at: `app/build/outputs/apk/release/app-release.apk`

### Install on Device

```bash
# Install debug build directly on connected device
./gradlew installDebug

# Or use adb
adb install app/build/outputs/apk/debug/app-debug.apk
```

## Permissions

The app requires the following permissions:

| Permission | Purpose |
|-----------|---------|
| `ACCESS_NETWORK_STATE` | Monitor network connectivity and speed |
| `READ_PHONE_STATE` | Read mobile network info |
| `INTERNET` | Network access |
| `PACKAGE_USAGE_STATS` | Track per-app data usage (granted via Settings) |
| `FOREGROUND_SERVICE` | Persistent speed monitoring |
| `POST_NOTIFICATIONS` | Data limit alerts (Android 13+) |
| `RECEIVE_BOOT_COMPLETED` | Auto-restart monitoring on boot |
| `QUERY_ALL_PACKAGES` | Resolve app names from network stats |

## Project Structure

```
app/src/main/java/com/netmonitor/
├── data/                  # Data layer
│   ├── local/             # Room database, DAOs, entities
│   └── repository/        # Repository implementations
├── di/                    # Hilt dependency injection modules
├── domain/                # Domain layer
│   ├── model/             # Domain models
│   ├── repository/        # Repository interfaces
│   └── usecase/           # Use cases
├── presentation/          # UI layer
│   ├── navigation/        # Navigation graph & routes
│   ├── ui/
│   │   ├── components/    # Reusable composables
│   │   ├── screens/       # Screen composables
│   │   └── theme/         # Material theme, colors, typography
│   └── viewmodel/         # ViewModels
├── receiver/              # Boot receiver
├── service/               # Foreground services
├── util/                  # Utility classes
└── worker/                # WorkManager workers
```

## License

This project is for personal/educational use.
