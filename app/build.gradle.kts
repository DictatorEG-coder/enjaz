plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.enjaz.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.enjaz.app"
        minSdk = 24
        targetSdk = 34
        versionCode = 5
        versionName = "0.5.0"
    }

    signingConfigs {
        getByName("debug") {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
        create("release") {
            // Supplied only by GitHub Actions; never committed or packaged.
            storeFile = file(System.getenv("ENJAZ_KEYSTORE_PATH") ?: "missing-release.keystore")
            storePassword = System.getenv("ENJAZ_KEYSTORE_PASSWORD") ?: ""
            keyAlias = System.getenv("ENJAZ_KEY_ALIAS") ?: ""
            keyPassword = System.getenv("ENJAZ_KEY_PASSWORD") ?: ""
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.09.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.work:work-runtime:2.9.1")
}
