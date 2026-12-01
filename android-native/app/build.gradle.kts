plugins {
    id("com.android.application")
    kotlin("android")
}

android {
    namespace = "com.sakib.mymoviehouse"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.sakib.mymoviehouse"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"
        vectorDrawables { useSupportLibrary = true }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
    composeOptions { kotlinCompilerExtensionVersion = "1.5.10" }
    packaging { resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" } }

    // Per-ABI APKs only: no universal APK
    splits {
        abi {
            enabled.set(true)
            reset()
            include("arm64-v8a", "armeabi-v7a")
            universalApk.set(false)
        }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    implementation("androidx.activity:activity-compose:1.8.2")

    // Jetpack Compose (MVVM UI)
    implementation(platform("androidx.compose:compose-bom:2024.02.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.7.0")
    implementation("androidx.navigation:navigation-compose:2.7.7")
    debugImplementation("androidx.compose.ui:ui-tooling")

    // ---- Networking (OkHttp + Gson; NO backend, NO Retrofit base API) ----
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.google.code.gson:gson:2.10.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    implementation("io.coil-kt:coil-compose:2.6.0")

    // ---- Native video: LibVLC (AC3/DTS/HEVC/MKV + FTP + HLS); no backend, no server transcode ----
    implementation("org.videolan.android:libvlc-all:3.5.1")
    // ---- HTML directory listing parsing (custom FTP/file servers) ----
    implementation("org.jsoup:jsoup:1.17.2")
    // NOTE: NOT Capacitor, NOT React, NO backend. Native Kotlin. (Media3 removed; LibVLC used.)
}
