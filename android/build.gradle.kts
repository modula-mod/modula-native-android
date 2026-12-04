// Top-level build file. Versions pinned 2026-12-04 (see PLAN.md — Versions);
// M1 re-validates them against the current stable before the first build.
//
// Note: no `org.jetbrains.kotlin.android` plugin here. AGP 9.x has Kotlin
// support built in (per the AGP 9.1/9.2 release notes); the Compose
// compiler plugin is still applied explicitly, in lockstep with Kotlin.
plugins {
    id("com.android.application") version "9.5.3" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.21" apply false
}
