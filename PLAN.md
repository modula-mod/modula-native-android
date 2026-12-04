# Modula Native — Android: Plan

Scaffold date: 2026-12-04. Status: scaffold only — no app code has been
built, and the skeleton under `android/` has not been compiled yet.

## Context — what is grounded

- **Modula** is a modular platform: the base is the shell, modules extend it
  without rebuilding the app (WordPress-with-plugins model). First module:
  Vault Notes.
- **`modula-native`** (iOS shell) is the reference. Verified 2026-12-04 via
  the GitHub API: root contains `ios/`, `runtime/`, `packages/`,
  `react-native.config.js`, `package.json` (npm workspaces `runtime` +
  `packages/*`, node `>=22.13.0 <23`). There is **no `android/` directory**.
  `react-native.config.js` is iOS-only
  (`project: {ios: {sourceDir: './ios'}}`). The TurboModule codegen
  (`ModulaHostSpec`, `packages/host-bridge/src/specs`) configures iOS only.
  Packages: `design-contracts`, `host-bridge`, `module-contracts`,
  `module-sdk`. Its README states the doctrine:
  > "SwiftUI first, Jetpack Compose later, React Native modules."
  > "Android, web, and N2 shell work are outside this phase."
  This repo is the "Jetpack Compose later".
- **`modula-latest`** is the Greenfield server — the API this app will talk
  to. Production is a separate concern; this app is a client only.
- **Standing decision (2026-12-03): Android comes after iOS is finished.**
  This repo is the start of that phase, not a diversion from iOS.
- **Licensing is inconsistent across the org** (verified 2026-12-04):
  `modula-latest` carries the MIT text with Expo's copyright line
  ("Copyright (c) 2015-present 650 Industries, Inc. (aka Expo)") — inherited
  from an Expo template, not Modula's own. `modula-native` has no LICENSE
  file at all. `modula-vault-notes` reports NOASSERTION. This repo ships a
  plain MIT license with "Copyright (c) 2026 Modula" as the holder; Andrei
  should confirm the holder wording (see Open decisions).

## The architecture decision — DECIDED 2026-12-04

**DECIDED by Andrei, 2026-12-04 10:53:49: native Kotlin — the Jetpack
Compose shell in this repo, the way iOS is native Swift.** The fork is
settled for Option B (separate repo, native Compose shell). React Native
shared-JS (Option A) is NOT the direction. The scaffold in this repo is
laid out for Option B, and work proceeds on that basis.

### Option A — Single-repo React Native: add `android/` to `modula-native` (NOT the direction)

Decided against, 2026-12-04 (Andrei: native Kotlin, the way iOS is native
Swift). Kept here for the record only — do not build on it.

Put the Android shell in the iOS repo, sharing `runtime/` and `packages/*`
in one codebase; extend `react-native.config.js` and the `ModulaHostSpec`
codegen with an `android` section.

- Pros: one JS codebase and one bridge; no cross-repo versioning; the
  module contract lives in exactly one place; one CI pipeline sees both
  platforms.
- Cons: `modula-native` becomes a two-platform repo (Xcode + Gradle CI in
  one place); it contradicts the separate-repo ask; the iOS repo grows
  while iOS is still being finished; Android work would land in the repo
  Andrei is currently testing on his phone.

### Option B — Separate repo, native Compose shell (DECIDED 2026-12-04, this repo)

Kotlin + Jetpack Compose shell in this repo, consuming the shared JS
packages (`@modula/runtime`, `host-bridge`, `module-sdk`,
`module-contracts`, `design-contracts`) as a versioned dependency, and
extending the TurboModule codegen to Android when the bridge lands.

- Pros: matches the README doctrine ("SwiftUI first, Jetpack Compose
  later") — each platform gets its own native shell; shells diverge
  cleanly (SwiftUI vs Compose); build toolchains and CI stay separate;
  the iOS repo stays focused while iOS is being finished; matches the
  separate-repo ask.
- Cons: the shared JS must be consumed cross-repo (versioning, and the
  risk of the two shells drifting from the module contract); the bridge
  codegen has to be extended to Android; two repos to keep in sync at the
  module-contract boundary.
- The cost is contained by pinning the shared packages to a version and by
  the boundary checks `modula-native` already runs (`verify:boundary`,
  `verify:design`) — this repo should run the same checks against the
  pinned version.

### Considered and not recommended

- **Compose Multiplatform for shared UI**: the iOS shell is SwiftUI, not
  Compose, so shared Compose UI buys nothing on iOS. Revisit only if the
  iOS shell ever moves to Compose.

**DECIDED: Option B, 2026-12-04 (Andrei).** Native Kotlin, the Jetpack
Compose shell in this repo — the way iOS is native Swift. The deciding
factors were the stated doctrine (Compose shell, not a second RN app), the
standing rule that Android waits until iOS is finished (a separate repo
keeps the iOS repo clean while it is), and Andrei's explicit ask for a
separate repo.

## What this repo will contain

- `android/` — the Kotlin + Jetpack Compose shell (Gradle project, one
  `:app` module to start; feature modules only when a feature earns one).
- The Greenfield API client (auth, `/v1/status`, feeds, modules) — built
  in M2, against the same API the iOS app uses.
- The module host bridge — the Android side of `ModulaHostSpec`, built in
  M3; it hosts React Native modules the same way the iOS shell does.
- CI in the org's style (see `.github/workflows/ci.yml`): push to `main` +
  pull requests, `ubuntu-latest`, `actions/checkout@v4`. The Gradle build
  job activates once the wrapper lands (M1).
- Docs: this plan; `android/README.md` for the skeleton.

## Milestones

- **M0 — Scaffold (done, 2026-12-04).** Repo created, README / LICENSE /
  `.gitignore` / CI / PLAN.md, Android skeleton (uncompiled).
- **M1 — Skeleton compiles.** Machine with Android Studio + SDK;
  `gradle wrapper --gradle-version 9.6.0`; re-validate every pinned version
  against the current stable; verify the AGP 9.x Kotlin handling (no
  explicit `org.jetbrains.kotlin.android` plugin — built into AGP 9.x per
  the AGP 9.1/9.2 notes; re-add it if the build says otherwise); first
  `./gradlew :app:assembleDebug` green; CI `android-build` job goes live
  (it is gated on `android/gradlew` existing). Confirm `applicationId`.
- **M2 — Shell boots + talks to Greenfield.** App launches; API client
  against the Greenfield server (`/v1/status`, auth); first screen is real
  data, not the scaffold placeholder.
- **M3 — Module hosting.** Android side of the `ModulaHostSpec` bridge;
  first React Native module renders inside the Compose shell; boundary
  checks run against the pinned shared-package version.
- **M4 — Feature parity (scoped later).** Feeds, chat, modules, settings —
  in the order iOS proved them; scope is set when M3 lands, not now.
- **M5 — Play Store internal track.** Signing, release build, internal
  testing. Needs the Play account + `applicationId` decisions below.

## Versions (pinned 2026-12-04, M1 re-validates)

| Component | Pinned | Source |
| --- | --- | --- |
| Android Gradle Plugin | 9.5.3 | developer.android.com API reference, current stable, updated 2026-12-03 |
| Gradle | 9.6.0 | AGP 9.5.0 release notes (minimum + default) |
| Kotlin | 2.4.21 | Latest 2.4.x bug-fix release, 8 Oct 2026 |
| Compose BOM | 2026.11.01 | Maps to Compose 1.13.0 (18 Nov 2026) |
| compileSdk | 37 | Compose 1.12+ requires API 37 |
| targetSdk | 36 | Google Play floor since 31 Aug 2026 |
| minSdk | 26 | Matches the 2026 baseline; ~99% reach |
| JDK | 17 | AGP 9.x default |

The three AndroidX versions in `android/app/build.gradle.kts`
(`core-ktx`, `activity-compose`, `lifecycle-runtime-compose`) are
best-effort pins — M1 confirms them against Maven Central.

## Open decisions for Andrei

1. **Architecture: DECIDED 2026-12-04 — Option B (native Kotlin, Jetpack Compose shell).** Option A is not the direction. (Was open; settled by Andrei 10:53:49.)
2. **`applicationId`: `digital.modula.app.android`?** Proposed — it mirrors
   the iOS `digital.modula.app.native` seen in the AASA setup. Confirm
   before M1, it is painful to change after the Play listing exists.
3. **License holder wording.** "Copyright (c) 2026 Modula" is the
   placeholder. Confirm the legal holder name (Modula as a trading name
   vs a registered entity), and whether the org's repos should be
   normalised to the same license.
4. **minSdk 26?** Proposed. Lower widens reach; higher drops old devices.
5. **Play Store account + timing.** M5 needs the account; no work is
   started on it now.

## Next steps (in order)

1. ~~Andrei decides Option A vs Option B~~ — DECIDED 2026-12-04: Option B (native Kotlin).
2. Confirm `applicationId` + license holder wording.
3. M1: a machine with Android Studio + SDK runs the wrapper + first build.
4. M2 planning starts once M1 is green (API client scope against the
   Greenfield server as it stands then).

## Decided vs proposed

| Item | State |
| --- | --- |
| Repo exists, public, `main` | Decided + done (Andrei asked for it) |
| Scaffold contents (README, LICENSE, CI, skeleton) | Decided + done |
| Kotlin + Jetpack Compose shell | DECIDED 2026-12-04 (Andrei: native Kotlin, the way iOS is native Swift) |
| Separate repo vs `android/` in `modula-native` | DECIDED — separate repo (Option B) |
| `applicationId` `digital.modula.app.android` | Proposed; Andrei confirms |
| License holder "Copyright (c) 2026 Modula" | Proposed; Andrei confirms |
| Versions in the table above | Proposed pins; M1 re-validates |
| Milestones M2–M5 | Proposed scope; set when M1 lands |
