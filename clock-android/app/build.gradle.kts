plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.example.clock"
    compileSdk = 34
    defaultConfig {
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }
    flavorDimensions += "pkg"
    productFlavors {
        // Normal install: own package name, coexists with the stock Samsung Clock.
        create("standard") {
            dimension = "pkg"
            applicationId = "com.example.musicplayer"
        }
        // Takeover: uses Samsung Clock's package name so the system's hard-wired
        // clock shortcuts resolve to this app. Requires Samsung Clock to be
        // uninstalled/disabled first (signature conflict otherwise).
        create("takeover") {
            dimension = "pkg"
            applicationId = "com.sec.android.app.clockpackage"
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
