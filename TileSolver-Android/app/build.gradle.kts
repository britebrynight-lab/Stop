plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.tilesolver.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.tilesolver.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0-phase1"
    }

    buildFeatures {
        compose = true
    }
}