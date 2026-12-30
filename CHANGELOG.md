# Changelog

All notable changes to the **TV Remote for Android TV** project will be documented in this file.

## [Unreleased] - 2026-12-30

### Added
- **MAGIC motion modes (anonymousik fork)**: Added local rotation-vector mapping to rate-limited D-pad commands and ConnectSDK virtual-cursor movement when the active device advertises mouse control, with calibration, adjustable sensitivity, and dead zone.
- **MAGIC technical documentation and tests**: Documented sensor/protocol/lifecycle limitations and added unit coverage for direction mapping, smoothing, sensitivity, rate limiting, sensor absence, listener cleanup, and ConnectSDK cursor-channel teardown.

### Changed
- **Fork documentation**: Clarified upstream attribution, fork-specific changes, privacy, build setup, and the lack of pointer/mouse protocol support. Upstream changelog history is retained.

## [1.4.0] - 2026-06-25

### Added
- **Initial Public Open-Source Release**: Main repository created for community contributions.
- **Apache License 2.0**: Added open-source license.
- **Project Documentation**: Added comprehensive `README.md`, `CONTRIBUTING.md`, `CODE_OF_CONDUCT.md`, `SECURITY.md`, and CI build scripts.

### Changed
- **100% Free & Ad-Free Model**: Removed all monetization, AdMob SDK, billing client integrations, paywalls, and "Go Premium" options.
- **Performance Optimizations**: Simplified app splash screen startup time, removed unused dependencies, and cleaned up background work.
- **Refactoring & Reorganization**: Cleaned up the codebase structure for easier maintenance.
