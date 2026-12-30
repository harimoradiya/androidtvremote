# Android TV Remote — English guide

This repository is an **independent fork** of **TV Remote for Android TV** by **Hari Moradiya**:

- upstream: https://github.com/harimoradiya/androidtvremote
- this fork: https://github.com/anonymousik/androidtvremote-magicmod
- development branch: `feature/magic-gyroscope`
- license: [Apache License 2.0](LICENSE)

The fork retains upstream history, licensing, and attribution. It is not officially affiliated with LG, Google, or any television manufacturer. “MAGIC” names this fork’s motion mode only.

**Polish:** [README.md](README.md)

## What the app does

Android TV Remote is a native Android app that connects to compatible TVs over a local Wi-Fi network. It provides:

- D-pad, touchpad, keyboard, and system controls;
- device discovery and pairing;
- media and volume controls;
- native phone-motion **MAGIC** mode;
- motion-mapped D-pad navigation;
- optional virtual cursor only for a device that really exposes ConnectSDK `MouseControl`.

## MAGIC and protocol limitations

The Android TV Remote Protocol implementation supports `RemoteKeyInject`, not relative cursor movement.

- **D-pad:** the supported default path. Phone motion is mapped to D-pad directions through the existing `TvRemoteViewModel.sendKey`.
- **Virtual cursor:** available only on an active device that advertises a real ConnectSDK `MouseControl`.
- **Cast discovery:** discovering a Cast device does not prove MouseControl support. Ordinary Android TV connections should show cursor mode unavailable.
- **Select:** only calls a real `MouseControl.click()`.
- **No emulation:** the app does not send unsupported cursor messages or pretend that cursor mode works.

Cursor steps and update frequency are limited. The mouse channel closes on MAGIC disable, disconnect, screen stop, and screen disposal.

## Sensor and calibration

MAGIC prefers `TYPE_GAME_ROTATION_VECTOR`, then `TYPE_ROTATION_VECTOR`. Raw gyroscope integration is intentionally not used.

1. Enable MAGIC on the remote screen.
2. Hold the phone in a comfortable neutral position.
3. Tap **Calibrate neutral position**.
4. Adjust sensitivity and dead zone in **Settings → Remote Controls**.
5. Disable MAGIC to stop sensor delivery and return to the standard D-pad or touchpad.

The remote screen is portrait-locked. Sensor data is processed locally and is not sent to the TV.

## Requirements

- Android 7.0+ / `minSdk 24`;
- JDK 21 for the Gradle Wrapper;
- Java 17 source/target compatibility;
- Android SDK 36 and Build Tools 36.0.0;
- phone and TV on the same Wi-Fi network;
- a rotation-vector or game-rotation-vector sensor;
- a real paired TV connection.

## Installation and build

```bash
git clone https://github.com/anonymousik/androidtvremote-magicmod.git
cd androidtvremote-magicmod
git checkout feature/magic-gyroscope
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
export PATH="$JAVA_HOME/bin:$PATH"

./gradlew :app:testDebugUnitTest --stacktrace
./gradlew :app:lintDebug --stacktrace
./gradlew :app:assembleDebug --stacktrace
```

The app requires a local, ignored `app/google-services.json`. Do not commit real Firebase credentials. CI can use the `GOOGLE_SERVICES_JSON` secret; otherwise it may create only a non-production placeholder for debug validation.

## Pairing and first use

1. Connect the phone and TV to the same network.
2. Open the app and choose **Discover**.
3. Select the TV.
4. Enter a pairing code if the TV requests one.
5. Use the standard remote, touchpad, or D-pad.
6. To use MAGIC, enable it, calibrate the position, and choose D-pad.
7. Virtual Cursor appears only when a real `MouseControl` capability is exposed.

## APK download and release status

GitHub Actions verified a debug APK from commit `d182a0a6ba88fc71e62000e99d44c9fbdc1dd220`: [Actions run 52861808754](https://github.com/anonymousik/androidtvremote-magicmod/actions/runs/52861808754). The artifact is named `android-debug-non-production-d182a0a…`, is 36,446,483 bytes, and has SHA-256 `3874af2ae1f5d000e8dfd802912a30be8f98e18fb33bb5b975c56ffdd3c50b8c`. It uses the standard Android Debug signer and a non-production Google Services configuration; it is neither a stable nor production release.

There is currently no stable release, prerelease, or tag for the MAGIC branch. The inherited base-branch APK must not be downloaded or presented as the new branch artifact. Check:

- [Actions](https://github.com/anonymousik/androidtvremote-magicmod/actions)
- [Releases](https://github.com/anonymousik/androidtvremote-magicmod/releases)

A debug APK is not a production release and may use non-production Firebase configuration.

## Privacy and telemetry

- MAGIC orientation samples are processed on the phone.
- Raw sensor readings are not sent to the TV or a server.
- The TV receives only mapped D-pad commands or a verified MouseControl operation.
- The app retains upstream Firebase Analytics and Crashlytics integrations.
- Analytics may record screen views, connection outcomes, device names, error text, and cast-media type/outcome.
- Crashlytics may record logs and non-fatal exceptions in release builds.
- The static project website has no backend, analytics, or TV controls.

## Project website

[`site/`](site/) is a static, responsive documentation site. It is not a browser remote and sends no TV messages. The default language is Polish; the English version is [`en.html`](site/en.html).

GitHub Pages is not announced as live until a successful CI run and repository Pages deployment are confirmed.

## Documentation and support

- [MAGIC technical documentation](docs/MAGIC_MODE.md)
- [Changelog](CHANGELOG.md)
- [Apache License 2.0](LICENSE)
- [Fork issue tracker](https://github.com/anonymousik/androidtvremote-magicmod/issues)
- [Upstream project](https://github.com/harimoradiya/androidtvremote)

## Known limitations

- Android TV Remote Protocol has no cursor movement;
- Virtual Cursor requires real ConnectSDK `MouseControl`;
- Cast-only discovery does not prove MouseControl support;
- a rotation-vector sensor is required;
- the remote UI is portrait-locked;
- physical pairing is required to verify hardware behavior;
- no verified production release exists yet;
- local builds depend on Google Maven and Android SDK availability.

## Authorship and license

Upstream author: **Hari Moradiya**

Upstream: https://github.com/harimoradiya/androidtvremote

MAGIC fork: https://github.com/anonymousik/androidtvremote-magicmod

The code remains under Apache License 2.0, preserving upstream license and project notices.
