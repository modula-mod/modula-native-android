# android/ — the shell skeleton

A minimal Gradle project for the Modula Android shell: one `:app` module,
Kotlin + Jetpack Compose, `applicationId` `digital.modula.app.android`
(proposed — see PLAN.md, Andrei confirms).

## What is here

- `settings.gradle.kts` — project name `modula-android`, includes `:app`.
- `build.gradle.kts` — root plugin versions (AGP 9.5.3, Kotlin 2.4.21,
  Compose compiler plugin in lockstep with Kotlin).
- `gradle.properties` — JVM args, AndroidX, Kotlin code style.
- `app/build.gradle.kts` — `compileSdk` 37, `targetSdk` 36, `minSdk` 26,
  Compose BOM 2026.11.01.
- `app/src/main/AndroidManifest.xml` — `MainActivity` as launcher,
  `INTERNET` permission.
- `app/src/main/java/digital/modula/app/android/MainActivity.kt` — a
  placeholder Compose screen ("Modula for Android — scaffold"). This is
  not product UI; M2 replaces it with real data from the Greenfield API.
- `app/src/main/res/` — minimal theme, strings, and a placeholder launcher
  icon (dark square, white M).

## What is NOT here (and why)

- **No Gradle wrapper.** Do not hand-write `gradlew` — M1 generates it on
  a machine with Gradle: `gradle wrapper --gradle-version 9.6.0`. The CI
  `android-build` job is gated on `android/gradlew` existing, so it stays
  skipped until then.
- **No compiled proof.** This skeleton has not been compiled — no Android
  SDK was available when it was written. M1's first job is
  `./gradlew :app:assembleDebug` on a machine with Android Studio + SDK.
- **No API client, no bridge, no modules.** Those are M2/M3 (see PLAN.md).

## M1 checklist

1. Install Android Studio + SDK (JDK 17).
2. `gradle wrapper --gradle-version 9.6.0` in this directory.
3. Re-validate every pinned version against the current stable
   (AGP, Kotlin, Compose BOM, and the three AndroidX pins in
   `app/build.gradle.kts` — those are best-effort and may need bumping).
4. Verify the AGP 9.x Kotlin handling: this skeleton does **not** apply
   `org.jetbrains.kotlin.android` (AGP 9.x has Kotlin support built in,
   per the AGP 9.1/9.2 notes). If the build disagrees, re-add the plugin
   and note it in PLAN.md.
5. `./gradlew :app:assembleDebug` green → CI `android-build` goes live.
6. Confirm `applicationId` with Andrei before any Play listing exists.
