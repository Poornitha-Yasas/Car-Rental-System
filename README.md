<h1 align="center">Xeno — Luxury Car Rental</h1>

<p align="center">
  <strong>Drive Luxury. Pay Less.</strong><br/>
  A sleek dark-and-gold Android car rental application powered by Firebase, supporting both Customer bookings and Admin fleet management.
</p>

## Screenshots

<p align="center">
  <img src="docs/screenshots/splash.png" alt="Xeno Splash Screen" width="240" />
  &nbsp;&nbsp;
  <img src="docs/screenshots/welcome.png" alt="Xeno Welcome Portal" width="240" />
  &nbsp;&nbsp;
  <img src="docs/screenshots/customer_login.png" alt="Xeno Customer Sign In" width="240" />
</p>

---

## Features

### Customer Portal
- **Email/Password Registration & Sign-In** backed by Firebase Authentication & Realtime Database.
- **Browse Rental Packages** with vehicle photos, destination info, duration badges, and formatted pricing.
- **Request & Manage Bookings** with native calendar date pickers, automatic rental-day calculation, profile auto-fill, edit dialog, and cancellation.
- **Customer Profile & Sign Out** dialog synced from Firebase.

### Admin Console
- **Demo Credentials:** Username `admin` / Password `admin`
- **Vehicles Fleet:** Add, edit, and delete vehicles with photo picker support (uses Firebase Storage when enabled, with automatic compressed Base64 fallback for free Firebase Spark projects).
- **Rental Packages:** Create, edit, and delete multi-day destination packages linked to fleet vehicles.
- **Drivers Directory:** Register, update, and remove chauffeurs with NIC, license, phone, and email validation.
- **Requested Bookings:** View, update, and manage customer booking requests.

---

## Tech Stack
- **Language/bytecode:** Java 8 (Android source and target compatibility remain Java 8)
- **Build runtime:** JDK 25 (Gradle daemon; pinned in `gradle/gradle-daemon-jvm.properties`)
- **UI:** AndroidX AppCompat, Material Components, custom SVG VectorDrawables, adaptive dark-gold launcher icon
- **Backend:** Firebase Authentication, Firebase Realtime Database, Firebase Storage (optional)
- **Image Loading:** Picasso 2.8 + `ImageLoader` Base64/placeholder helper
- **SDK:** `minSdk 21`, `compileSdk 32`, `targetSdk 32`

---

## Prerequisites
- **JDK 25** (the Gradle wrapper uses the pinned JDK 25 daemon runtime)
- **Android SDK** (`platform-tools` and `platforms/android-32`; Gradle downloads the Android build tools required by AGP) — via Android Studio **or** standalone Android CLI (no Android Studio required)
- **Firebase Project** with **Email/Password Authentication** and **Realtime Database** enabled

---

## Firebase Setup
1. Open the [Firebase Console](https://console.firebase.google.com/) and select (or create) your project.
2. Go to **Authentication → Sign-in method** and enable **Email/Password**.
3. Go to **Realtime Database → Create Database**, choose your region, and configure your rules (for local development/testing, allow read/write on `Vehicles`, `Packages`, `Drivers`, `Bookings`, and `User`, since Admin login runs locally without a Firebase Auth session).
4. In **Project settings → General → Your apps**, register Android package `com.example.carrentalsystem` and download `google-services.json`.
5. Place it at `app/google-services.json` and confirm `project_info.firebase_url` is set to your Realtime Database URL.

> **Free Spark Plan Note:** Firebase Cloud Storage is optional. If Storage is not enabled on your project, Xeno automatically falls back to saving resized JPEG image data directly in Realtime Database.

---

## Build & Run

### Option 1: Command Line (No Android Studio Required)
1. Ensure `local.properties` points to your Android SDK (or set `ANDROID_HOME`):
   ```properties
   sdk.dir=C\:\\Users\\<YourUser>\\AppData\\Local\\Android\\Sdk
   ```
2. Build the debug APK and run unit tests:
   ```powershell
   .\gradlew.bat testDebugUnitTest assembleDebug
   ```
3. Start an Android Virtual Device (or connect a physical Android phone with USB Debugging enabled):
   ```powershell
   # Start emulator (created via `android emulator create medium_phone`)
   C:\Users\<YourUser>\AppData\Local\Android\Sdk\emulator\emulator.exe -avd medium_phone
   ```
4. Install and launch the APK via `adb`:
   ```powershell
   adb install -r "app\build\outputs\apk\debug\app-debug.apk"
   adb shell am start -n com.example.carrentalsystem/.MainActivity
   ```

### Option 2: Android Studio
1. Open this folder in Android Studio.
2. Let Gradle sync with JDK 25. The app continues to compile to Java 8 bytecode for Android compatibility.
3. Select an emulator or connected device and click **Run**.

---

## License
Copyright © 2026. All rights reserved.

This project and its source code are proprietary. Unauthorized copying, modification, distribution, or commercial use of this software, via any medium, is strictly prohibited without prior written permission.

