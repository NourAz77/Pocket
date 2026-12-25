# Pocket — Money Tracker

A personal money tracker for **Android and iPhone**, built with [Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform.html) and [Compose Multiplatform](https://www.jetbrains.com/compose-multiplatform/). Almost all of the code (UI, database, logic) is shared between the two apps.

Amounts are in Tunisian dinar (DT), stored as millimes so the three decimal places stay exact.

## Features

- Multiple accounts (cash, bank, meal tickets), each with its own color
- Income and expense tracking with categories and payment methods
- Meal-ticket accounts with denominations and per-merchant reductions
- Transfers between your own accounts
- History with filters, and stats by day, week, month or a custom range
- Planning: try out future transactions without touching your real balances
- PIN lock with fingerprint / Face ID unlock
- JSON backup export and import

## Project structure

```
composeApp/
  src/commonMain/   shared code: UI (Compose), Room database, repositories, ViewModels
  src/androidMain/  Android entry point + Android versions of platform features
  src/iosMain/      iOS entry point + iOS versions of platform features
iosApp/             Xcode project that hosts the shared UI on iPhone
```

Platform-specific features (secure storage, biometrics, backup file pickers, date formatting) are defined as small interfaces in `commonMain/.../platform/` and implemented once per platform.

## Building

Requirements: JDK 17+, Android Studio (or the Android SDK), and on a Mac, Xcode for the iPhone app.

**Android**

```sh
./gradlew :composeApp:assembleDebug
```

Or open the project in Android Studio and run the `composeApp` configuration.

**iPhone**

Open `iosApp/iosApp.xcodeproj` in Xcode, pick a simulator or your iPhone, and press Run. The build step compiles the shared Kotlin code automatically. To install on a real device, set your team in *Signing & Capabilities* (or set `TEAM_ID` in `iosApp/Configuration/Config.xcconfig`).

## Tech

Kotlin 2.2 · Compose Multiplatform 1.9 · Material 3 · Room (KMP) with bundled SQLite · Navigation Compose · kotlinx-datetime · kotlinx-serialization
