# Remote for Android TV - anonymousik fork

This repository is an independent fork of [TV Remote for Android TV](https://github.com/harimoradiya/TV-Remote-for-Android-TV), originally created by **Hari Moradiya**. Upstream project history, attribution, Apache License 2.0 terms, and applicable third-party notices are retained. New work in this fork is identified in the changelog and source-file notices.

This fork adds **MAGIC mode**, an optional, locally processed motion-control mode. It uses the phone's rotation sensor for D-pad navigation and can use a virtual cursor only when the active ConnectSDK device advertises actual mouse-control support. The Android TV protocol implementation itself does **not** support relative mouse movement. MAGIC is a functional inspiration only: this project is not affiliated with, endorsed by, or sponsored by LG, and the MAGIC implementation does not copy LG code or use LG logos or assets.

[![Android CI](https://github.com/harimoradiya/TV-Remote-for-Android-TV/actions/workflows/android.yml/badge.svg)](https://github.com/harimoradiya/TV-Remote-for-Android-TV/actions/workflows/android.yml)
[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](https://opensource.org/licenses/Apache-2.0)
[![App Model](https://img.shields.io/badge/App--Model-100%25_Free-brightgreen.svg)]()
[![Ads](https://img.shields.io/badge/Ads-None-brightgreen.svg)]()
[![Google Play](https://img.shields.io/badge/Google_Play-Get_it_on-green?logo=googleplay&logoColor=white)](https://play.google.com/store/apps/details?id=com.hari.androidtvremote)

A fast, privacy-focused, and completely free Android TV remote control app that lets users control Android TV and compatible Smart TVs over the same Wi-Fi network.

No ads. No subscriptions. No premium locks. Just a simple and reliable TV remote experience.

<p align="center">
  <a href="https://play.google.com/store/apps/details?id=com.hari.androidtvremote">
    <img src="https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png" width="200" alt="Get it on Google Play" />
  </a>
</p>

---

## Why I Built This

I built TV Remote for Android TV to make everyday TV control simpler when a physical remote is missing, out of battery, or inconvenient to use. My goal is to provide a fast, clean, and reliable remote experience without advertisements, subscriptions, or feature restrictions.

This project is designed for people who want a practical TV remote that respects their time and privacy.

---

## Feel the Remote

TV Remote for Android TV is designed to feel familiar from the first tap. The interface focuses on the controls people use most: navigation, select, back, home, volume, power, and keyboard input.

The goal is simple: pick up your phone, connect to your TV, and control it naturally.

---

## Features

- **Local Network Auto-Discovery**: Automatic discovery of compatible Android TVs on the same local Wi-Fi network using **ConnectSDK** (Chromecast, Cast services).
- **Smooth Navigation**: D-pad control and gesture touchpad controls.
- **MAGIC motion mode (this fork)**: Tilt the phone to send rate-limited D-pad directions, or select virtual-cursor output when the connected service advertises ConnectSDK mouse control. Recalibrate and adjust sensitivity/dead zone in Remote Controls settings.
- **Universal Input controls**: Select, Back, Home, and TV Menu buttons.
- **Volume and Power Controls**: Control your TV volume and trigger power-off/standby (on supported TVs).
- **IME Keyboard Sync**: Sync typing from your mobile device directly to your Android TV search fields and text boxes.
- **Customizable App Strip**: Reorder quick-launch applications shown at the top strip of the remote (fully unlocked for all users).
- **Appearance Customization**: Dynamically extract wallpaper colors (Material You) and customize basic color themes.
- **Zero Monetization**: Free of AdMob SDK, billing client integrations, tracking libraries, and paywalls.

---

## Screenshots

<p align="center">
  <img src="docs/images/discovery.png" width="260" alt="TV discovery screen" />
  <img src="docs/images/home.png" width="260" alt="Home screen" />
  <img src="docs/images/remote.png" width="260" alt="Remote control screen" />
 
</p>

---

## Technology Stack

- **Kotlin**: Language of choice for clean, modern Android development.
- **Jetpack Compose**: Modern declarative toolkit for building high-performance UIs.
- **Material Design 3**: Google's latest design system for fluid, responsive components and colors.
- **Coroutines & Flow**: Async programming and reactive data streams.
- **Jetpack DataStore**: Safe, async preference storage.
- **ConnectSDK**: Service discovery library supporting Chromecast/Cast protocol.
- **Protobuf**: Android TV pairing and messaging protocol parsing.
- **BouncyCastle**: Encryption provider for SSL/TLS pairing certificates.
- **Java-WebSocket**: Communication layer for remote commands.
- **Retrofit & OkHttp**: Rest client for APIs and backend configurations.
- **NanoHTTPD**: Lightweight embedded HTTP server to support media casting.

---

## Architecture Overview

The project uses clean architectural design patterns with structured separation of concerns:
- **UI & Presentation**: Jetpack Compose screens and themes. State management is driven by a single unified `TvRemoteViewModel` exposed as `StateFlow`.
- **Navigation**: Structured graph defined in `AppNavGraph.kt`.
- **Low-Level Android TV Lib**: Pairing, certificate generation, connection handshake, and protocol message delivery are managed in `app/src/main/java/com/hari/androidtvremote/androidLib/`.
- **Services**: `CastService` and `KeepAliveService` ensure background connection stability and notifications are handled cleanly without memory leaks.
- **MAGIC (this fork)**: `magic/` keeps orientation sensor registration and pure motion mapping separate from protocol delivery. The UI uses the existing `TvRemoteViewModel.sendKey` path for D-pad output and capability-gated ConnectSDK `MouseControl` for virtual-cursor output.

---

## Requirements

- Android SDK version 24 (Android 7.0) or higher.
- Java Development Kit (JDK) 21 to run the configured Gradle daemon; app source and target compatibility remain Java 17.
- A physical Android TV or Android TV emulator.
- Both devices (Phone and TV) must be connected to the exact same Wi-Fi subnet.
- MAGIC mode requires a device with a game rotation vector or rotation vector sensor. Devices without either sensor can continue using the regular D-pad and touchpad.

---

## Installation and Build Instructions

To build the project yourself:

1. Clone this fork and check out the feature branch:
   ```bash
   git clone https://github.com/anonymousik/androidtvremote-magicmod.git
   cd androidtvremote-magicmod
   git checkout feature/magic-gyroscope
   ```
2. Install Android SDK platform/build tools for compile SDK 36 and JDK 21, then open the project in **Android Studio** or use the Gradle wrapper.
3. The Google Services Gradle plugin requires a `google-services.json` in `app/`. Use a Firebase configuration for package `com.hari.androidtvremote`; this ignored local file is not part of the repository. Do not commit credentials or production configuration.
4. Run tests and build the debug APK:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ./gradlew :app:assembleDebug
   ```
5. Install the generated APK on a connected device/emulator from Android Studio or with `adb install -r app/build/outputs/apk/debug/app-debug.apk`.

---

## How to Connect to an Android TV

1. Ensure your phone's Wi-Fi is enabled and connected to the same network as your TV.
2. Open **TV Remote for Android TV**.
3. Tap on the **Cast/Discover** icon in the top right.
4. Select your Android TV from the discovered device list.
5. If pairing for the first time, a pairing code will appear on the TV screen. Enter it in the app's pairing dialog to establish a secure SSL/TLS connection.
6. Once connected, use the remote pad, touchpad, volume keys, and keyboard. On Android TV, accept the pairing request/code if prompted.

## MAGIC motion mode

On the remote screen, enable **MAGIC direction mode**, hold the phone in the desired neutral position, and tap **Calibrate neutral position** whenever you want to reset that reference. Tilt the phone to navigate; switch MAGIC off at any time to return to the regular D-pad or touchpad. In **Settings → Remote Controls**, choose D-pad or virtual-cursor output and adjust **Sensitivity** and **Dead zone**. Motion is smoothed and output is rate-limited.

MAGIC uses the game rotation vector when available, otherwise the rotation vector. It requires one of those sensors; it does not fall back to integrating raw gyroscope readings. The remote screen is locked to portrait, and sensor axes are remapped to the display orientation. D-pad output sends standard Android TV key commands. Virtual-cursor output uses the existing ConnectSDK `MouseControl` only when the active device actually advertises that capability; the Android TV Remote protobuf path itself has no cursor movement messages. The current app discovery setup registers the Cast service only, so normal Android TV connections do not offer cursor support and the option remains disabled. The regular touchpad and standard remote controls remain available.

---

## Project Structure

```text
app/
  src/main/java/com/hari/androidtvremote/
    androidLib/       # Lower-level TV pairing protocol & SSL handshakes
    navigation/       # AppNavGraph and screen routing definitions
    preference/       # Material You theme preference DataStore
    services/         # Foreground Services (CastService, KeepAliveService)
    ui/               # UI Layer (Screens, Theme, ViewModel)
    utils/            # Logging, Analytics, Web Server, and constants
  src/main/res/       # Vector drawables, strings, and app configurations
docs/
  images/             # App screenshots
.github/
  workflows/
    android.yml       # GitHub Actions Continuous Integration (CI)
README.md
LICENSE
CONTRIBUTING.md
CODE_OF_CONDUCT.md
SECURITY.md
CHANGELOG.md
.gitignore
```

---

## Privacy and Security

- **Sensor data stays on the device**: MAGIC orientation samples are processed locally and are never uploaded. The TV receives mapped D-pad commands or, only with an advertised `MouseControl` capability, relative cursor movement/clicks; raw sensor readings are never sent.
- **Local network**: TV discovery and pairing/control use the existing local network mechanisms. Other features and upstream integrations remain as documented in the original project.
- **No Monetization Identifiers**: We have removed all ad-tracking tags and identifiers.
- **Secure Transport**: Pairing and remote messaging occur over encrypted SSL sockets.

---

## Open-Source Contributions

We welcome forks and pull requests! Please read our [CONTRIBUTING.md](CONTRIBUTING.md) and respect the [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md).

Do **not** commit credentials, signing assets, or production configuration variables in pull requests.

---

## Roadmap

- [ ] Support gesture swipe zones in the touchpad mode.
- [ ] Add quick-settings tile support to lock/unlock TV from the notification drawer.
- [ ] Enhance TV auto-reconnect flow after network wake events.

---

## Support / Optional Donations

Optional donations to the developer, Hari Moradiya, help support ongoing maintenance and new features. Donations are fully voluntary and **never** unlock extra functionality. Every feature in this application remains 100% free and open to everyone.

---

## Disclaimer

This application is an independent project and is not affiliated with, endorsed by, or sponsored by Google LLC, Android TV, Google TV, LG, or any television manufacturer. “MAGIC” is only the name of this fork's motion-navigation mode and does not indicate an official LG feature or product.

---

## License

This project is licensed under the Apache License 2.0. See the [LICENSE](LICENSE) file for details.

---

## Author and Contact

**Hari Moradiya**  
Email: harimoradiya123@gmail.com  
GitHub: [harimoradiya](https://github.com/harimoradiya)

**Fork and MAGIC mode:** [anonymousik/androidtvremote-magicmod](https://github.com/anonymousik/androidtvremote-magicmod). Report reproducible fork-specific issues in this repository's issue tracker; report upstream issues to the original repository.
