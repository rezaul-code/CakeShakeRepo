// Project-level build.gradle.kts (CakeShake)

buildscript {
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        // Firebase Google Services Gradle plugin
        classpath("com.google.gms:google-services:4.4.2")
    }
}

/*
 * IMPORTANT:
 * - Keep the Android Gradle Plugin version that YOUR project already had.
 * - If you remember the old version, put it below.
 * - If you don’t remember, Android Studio usually created something like 8.x.x.
 */
// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    // Downgrade these versions from 8.2.0 (or 8.7.0) to 8.1.2 to match your Android Studio
    id("com.android.application") version "8.1.2" apply false
    id("com.android.library") version "8.1.2" apply false

    // Kotlin version is usually fine, but 1.9.0 is standard for this AGP
    id("org.jetbrains.kotlin.android") version "1.9.0" apply false

    // Google Services
    id("com.google.gms.google-services") version "4.4.2" apply false
}