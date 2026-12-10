// Top-level build.gradle.kts
//
// Version matrix (all officially compatible with each other):
//   Android Gradle Plugin 8.13.2  ->  Gradle 8.13, JDK 17, supports compileSdk up to 36.1
//   Kotlin 2.3.10                 ->  supports AGP 8.2.2 - 9.0.0 and Gradle up to 9.0.0
plugins {
    id("com.android.application") version "8.13.2" apply false
    id("org.jetbrains.kotlin.android") version "2.3.10" apply false
    // Since Kotlin 2.0 the Compose compiler ships with Kotlin itself (same version number).
    id("org.jetbrains.kotlin.plugin.compose") version "2.3.10" apply false
}
