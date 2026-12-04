# Modula Native — Android

The Modula native app for Android.

Modula is a modular platform: the base is the shell, and modules extend it
without rebuilding the app (the WordPress-with-plugins model). The first
module is Vault Notes. This repository is the Android shell — the native
application that hosts modules on Android, talking to the Greenfield backend
(`modula-mod/modula-latest`).

## Relationship to the other repos

- `modula-native` — the iOS shell (SwiftUI first, React Native modules).
  iOS-only today: there is no `android/` target, `react-native.config.js`
  and the TurboModule codegen (`ModulaHostSpec`) are iOS-only. Its README
  states the doctrine: "SwiftUI first, Jetpack Compose later, React Native
  modules" — this repo is the "Jetpack Compose later".
- `modula-latest` — the Greenfield server (the API this app talks to).
- `modula-native-web` — the web shell (separate repo, same platform).

## Tech direction

Kotlin + Jetpack Compose shell, hosting React Native modules through the
shared module runtime. See [PLAN.md](PLAN.md) for the architecture decision
this scaffold proposes — a native Compose shell in this repo, consuming the
shared JS packages as a versioned dependency. The decision itself is
Andrei's; the scaffold is laid out so it can be re-pointed if he chooses the
single-repo route instead.

## Status

Scaffold only (2026-12-04). The Android project under `android/` is a
skeleton: it has not been compiled yet (no Android SDK was available when it
was written). Milestone M1 is to get it building — see [PLAN.md](PLAN.md).
