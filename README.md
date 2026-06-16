<div align="center">

# 🏃 FitCore

### Your Health, Your Data — a fully offline health & fitness tracker for Android

[![Platform](https://img.shields.io/badge/platform-Android-3DDC84.svg)](https://www.android.com/)
[![Language](https://img.shields.io/badge/language-Kotlin-7F52FF.svg)](https://kotlinlang.org/)
[![UI](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4.svg)](https://developer.android.com/jetpack/compose)
[![Min SDK](https://img.shields.io/badge/minSdk-26-orange.svg)]()
[![License](https://img.shields.io/badge/license-MIT-green.svg)](LICENSE)

*Made with Aurix · by Bhavik A Sen*

</div>

---

## 📖 Overview

**FitCore** is a privacy-first health and fitness tracker that runs **100% offline** — no accounts, no cloud, no data ever leaving your device. It tracks your daily steps using your phone's hardware step sensor (even in the background), calculates key health metrics, and visualizes your progress over time.

Built entirely with modern Android tooling: **Kotlin**, **Jetpack Compose**, **Material 3**, **MVVM**, **Hilt**, and **Room**.

## ✨ Features

- 👟 **Background step tracking** — a foreground service keeps counting even when the app is closed or your screen is off, with a live progress notification
- 🏆 **Milestone alerts** — celebratory notifications at 25%, 50%, 75% and 100% of your daily goal
- 📊 **Health analysis** — BMI, BMR, TDEE, ideal weight range, body-fat estimate, calorie goals and health-risk indicators
- 📈 **Progress charts** — visual step / weight / BMI trends over 7, 30 or 90 days
- 💧 **Water intake tracking** — log your daily hydration against a personalized goal
- 🎯 **Personalized onboarding** — tailors goals to your age, gender, height, weight and activity level
- 🌗 **Light / Dark / System theme**
- 🔒 **Completely offline** — all data stored locally in an encrypted-at-rest Room database

## 🛠️ Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Kotlin 1.9.20 |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM + Clean-ish layering (data / domain / presentation) |
| DI | Hilt 2.48 |
| Persistence | Room (DB) + DataStore (prefs/baseline) |
| Async | Kotlin Coroutines + Flow |
| Sensors | `STEP_COUNTER` with `STEP_DETECTOR` fallback |
| Build | Gradle 8.4, AGP, KSP |

## 🏗️ Architecture

```
app/src/main/java/aurix/fitcore/
├── data/
│   ├── local/         # Room DB, DAOs, DataStore managers
│   ├── model/         # Entities & enums
│   └── repository/    # Repositories (single source of truth)
├── domain/
│   └── calculator/    # Pure health calculators (BMI, BMR, TDEE, etc.) — unit tested
├── presentation/
│   └── viewmodel/     # Hilt ViewModels, UI state
├── sensor/            # Step sensor manager, foreground tracking service, milestones
└── ui/
    ├── components/    # Reusable composables (charts, cards, chips)
    ├── navigation/    # NavGraph + startup gating
    ├── screens/       # Onboarding, Dashboard, Health Analysis, Progress, Settings
    └── theme/         # Color, Type, Theme
```

## 🚀 Build & Run

**Requirements:** Android Studio (Hedgehog+), JDK 17, Android SDK 34.

```bash
git clone https://github.com/<your-username>/FitCore.git
cd FitCore
./gradlew assembleDebug
```

The debug APK lands in `app/build/outputs/apk/debug/app-debug.apk`.

To run unit tests:

```bash
./gradlew testDebugUnitTest
```

## 📱 Permissions

| Permission | Why |
|-----------|-----|
| `ACTIVITY_RECOGNITION` | Read the hardware step sensor |
| `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_HEALTH` | Keep step tracking alive in the background |
| `POST_NOTIFICATIONS` | Show the live step + milestone notifications (Android 13+) |
| `RECEIVE_BOOT_COMPLETED` | Resume tracking after a reboot |
| `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` | Prevent the OS from killing background tracking |

## 🔐 Privacy

FitCore never connects to the internet. There is no analytics, no telemetry, no account system. Every byte of your data stays in the app's private storage on your device.

## 📄 License

MIT — see [LICENSE](LICENSE).

---

<div align="center">

**FitCore v1.0.0** · Built 2026 · Made with Aurix by Bhavik A Sen

</div>
