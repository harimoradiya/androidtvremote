# Changelog

All notable changes to the **TV Remote for Android TV** project will be documented in this file.

## [Unreleased] - 2026-12-30

### Added
- **MAGIC motion modes (anonymousik fork)**: Added local rotation-vector mapping to rate-limited D-pad commands and ConnectSDK virtual-cursor movement when the active device advertises mouse control, with calibration, adjustable sensitivity, and dead zone.
- **MAGIC technical documentation and tests**: Documented sensor/protocol/lifecycle limitations and added unit coverage for direction mapping, smoothing, sensitivity, rate limiting, sensor absence, listener cleanup, and ConnectSDK cursor-channel teardown.

### Changed
- **Fork documentation**: Clarified upstream attribution, fork-specific changes, privacy, build setup, and the lack of pointer/mouse protocol support. Upstream changelog history is retained.
- **Project site and CI**: Added an accessible static documentation site, CI for tests/lint/debug APK, and a Pages deployment job gated on successful Android CI. CI uses an optional Firebase configuration or non-production placeholder and produces no release APK.
- **Lokalizacja**: Uzupełniono polski fallback jako domyślny zasób Androida oraz pełną wersję angielską. Dodano `localeConfig`, polski README i dwujęzyczną stronę projektu. Dalsze ekrany z etykietami starszymi wymagają ręcznej migracji pozostałych tekstów twardych.
- **Weryfikacja CI**: GitHub Actions run 52861808754 zweryfikował testy, lint i build debug dla commita d182a0a; APK jest nieprodukcyjnym artefaktem Android Debug, podpisanym debugowym kluczem, o rozmiarze 36 446 483 bajtów i SHA-256 3874af2ae1f5d000e8dfd802912a30be8f98e18fb33bb5b975c56ffdd3c50b8c. Nie utworzono release ani tagu.

## [1.4.0] - 2026-06-25

### Added
- **Initial Public Open-Source Release**: Main repository created for community contributions.
- **Apache License 2.0**: Added open-source license.
- **Project Documentation**: Added comprehensive `README.md`, `CONTRIBUTING.md`, `CODE_OF_CONDUCT.md`, `SECURITY.md`, and CI build scripts.

### Changed
- **100% Free & Ad-Free Model**: Removed all monetization, AdMob SDK, billing client integrations, paywalls, and "Go Premium" options.
- **Performance Optimizations**: Simplified app splash screen startup time, removed unused dependencies, and cleaned up background work.
- **Refactoring & Reorganization**: Cleaned up the codebase structure for easier maintenance.
