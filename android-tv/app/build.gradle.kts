plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val ksPath: String? = System.getenv("GARYFLIX_KEYSTORE")
val hasKeystore = !ksPath.isNullOrBlank() &&
    !System.getenv("GARYFLIX_KEYSTORE_PASSWORD").isNullOrBlank() &&
    !System.getenv("GARYFLIX_KEY_ALIAS").isNullOrBlank() &&
    !System.getenv("GARYFLIX_KEY_PASSWORD").isNullOrBlank()

android {
    namespace = "com.garyflix.tv"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.garyflix.tv"
        minSdk = 23
        targetSdk = 35
        versionCode = 2
        versionName = "2.0.0"
        // URL de tu API (docker compose). Se puede cambiar dentro de la app (Ajustes / Login).
        val api = System.getenv("GARYFLIX_API_BASE_URL") ?: ""
        buildConfigField("String", "DEFAULT_API", "\"$api\"")
    }

    signingConfigs {
        if (hasKeystore) {
            create("release") {
                storeFile = file(ksPath as String)
                storePassword = System.getenv("GARYFLIX_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("GARYFLIX_KEY_ALIAS")
                keyPassword = System.getenv("GARYFLIX_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            isShrinkResources = false
            // Sin keystore propia se firma con la de depuración: el APK se puede instalar igualmente.
            signingConfig = if (hasKeystore) signingConfigs.getByName("release") else signingConfigs.getByName("debug")
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
    packaging { resources.excludes += "/META-INF/{AL2.0,LGPL2.1}" }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.media3:media3-exoplayer:1.5.1")
    implementation("androidx.media3:media3-exoplayer-hls:1.5.1")
    implementation("androidx.media3:media3-ui:1.5.1")
    implementation("io.coil-kt:coil-compose:2.7.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
}
