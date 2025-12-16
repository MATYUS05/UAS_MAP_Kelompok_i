// Top-level build file
plugins {
    // Kita kunci versinya biar ga bentrok
    id("com.android.application") version "8.2.0" apply false
    id("com.android.library") version "8.2.0" apply false

    // INI KUNCINYA: Kotlin & Compose Compiler harus versi 2.0.0
    id("org.jetbrains.kotlin.android") version "2.0.0" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.0" apply false

    // Google Services
    id("com.google.gms.google-services") version "4.4.1" apply false
}