# MAGIC motion mode

MAGIC is an optional motion-navigation mode added by the anonymousik fork. The name describes this fork's feature and does not identify an official LG feature or product. This project is not affiliated with LG.

## Data flow

1. `AndroidRotationVectorSource` selects `TYPE_GAME_ROTATION_VECTOR`, falling back to `TYPE_ROTATION_VECTOR`. If neither is available, MAGIC cannot start; no raw-gyroscope integration is attempted.
2. Sensor rotation is converted to screen-relative yaw and pitch. The activity is portrait-locked; the sensor matrix is remapped for the display rotation.
3. `MagicMotionMapper` captures a neutral orientation on its first sample after start or calibration. It computes wrapped relative angles, applies configurable sensitivity and smoothing, ignores the configurable dead zone, and uses activation/release thresholds to prevent chatter.
4. In D-pad mode, a mapped cardinal direction is passed to the UI callback, converted to an existing `Remotemessage.RemoteKeyCode`, and forwarded to `TvRemoteViewModel.sendKey`. The existing Android TV `RemoteKeyInject` protocol sends a short key press and has no cursor movement message; D-pad repeats are limited to one per 180 ms.
5. In virtual-cursor mode, smoothed relative yaw/pitch changes become capped, rate-limited relative deltas. `TvRemoteViewModel` dispatches these only through the active `ConnectableDevice`'s existing `MouseControl` capability, and the Select button calls that capability's click operation. If the active service does not advertise `MouseControl`, the UI disables cursor mode and no pointer messages are sent.

Sensitivity (0.5–2.0) and dead zone (2–10 degrees) are stored in the app's existing private preferences. Sensor readings are processed on-device; only mapped key commands or supported mouse deltas/clicks go to the TV. Raw sensor readings are never sent. No sensor permission or new third-party dependency is required.

This local processing statement applies to the MAGIC sensor samples, not all app telemetry. The inherited app includes Firebase Analytics (screen views, connection outcomes, device names/error text, and cast-media type/outcome) and release Crashlytics logging. Firebase behavior depends on the app's Firebase project configuration; no production Firebase configuration is included in this repository.

## Lifecycle and safety

The Compose remote screen observes its lifecycle and only registers the listener when MAGIC is enabled, a TV is connected, and the screen is at least `STARTED`. The listener is unregistered on disable, disconnection, screen stop, and disposal. `VirtualCursorChannel` retains the exact advertised `MouseControl` used to open the cursor channel and closes it on those same transitions, before device teardown, on capability loss, and when the ViewModel is cleared. ConnectSDK calls are invoked in order rather than queued as independent IO jobs. Starting again establishes a fresh neutral position, preventing background movement from producing commands on return. If the connection is lost during a sample, the normal ViewModel connection guard remains responsible for rejecting the key action and presenting the existing discovery flow.

The regular remote and touchpad are not replaced. Turning MAGIC off immediately stops sensor delivery; the UI still provides the standard pad-mode switch. The app currently registers only ConnectSDK's Cast discovery service, so Android TV connections in this repository do not expose `MouseControl`; cursor output is available only if a future/current active service explicitly supplies that capability. The feature does not add or emulate a mouse protocol for Android TV.

## Limitations

- Android TV's protobuf remote path supports discrete D-pad navigation only, not a cursor, pointer, hover, or virtual mouse.
- Virtual cursor mode is conditional on a real ConnectSDK `MouseControl` capability; current Cast-only discovery does not expose one for Android TV devices.
- A compatible rotation vector sensor is required. There is no unsupported raw-gyroscope fallback.
- The remote UI is portrait-locked. Screen-coordinate remapping is applied, but landscape remote UI is not supported.
- Direction interpretation and resulting navigation depend on the TV's focused application and its D-pad behavior.
- The sensor path can be unit-tested without a TV; a physical device and a paired Android TV are needed to assess hardware-specific feel and command behavior.
