plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.gms.google-services")
}

android {
    namespace = "id.ncpulsa.admin"
    compileSdk = 35
    defaultConfig {
        applicationId = "id.ncpulsa.admin"
        minSdk = 24
        targetSdk = 35
        // Baseline for local builds. The manual APK workflow injects a unique
        // version for each workflow run/attempt.
        versionCode = providers.environmentVariable("NCPULSA_VERSION_CODE").orElse("2").get().toInt()
        versionName = providers.environmentVariable("NCPULSA_VERSION_NAME").orElse("0.1.1-design").get()
    }
    buildFeatures {
        compose = true
        // Required by the profile screen to display the installed app version.
        buildConfig = true
    }

    // Release signing material is injected only by the protected GitHub Actions
    // workflow. Never commit the keystore or passwords to the repository.
    signingConfigs {
        create("release") {
            storeFile = file(
                providers.environmentVariable("NCPULSA_ADMIN_KEYSTORE_PATH").get()
            )
            storeType = "PKCS12"
            storePassword = providers.environmentVariable("NCPULSA_ADMIN_STORE_PASSWORD").get()
            keyAlias = providers.environmentVariable("NCPULSA_ADMIN_KEY_ALIAS").get()
            keyPassword = providers.environmentVariable("NCPULSA_ADMIN_KEY_PASSWORD").get()
        }
    }

    // Keep the delivered APK lean with R8 and resource shrinking.
    buildTypes {
        debug {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation(platform("com.google.firebase:firebase-bom:35.3.0"))
    implementation("com.google.firebase:firebase-messaging")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.9.0")
    debugImplementation("androidx.compose.ui:ui-tooling")
    testImplementation("junit:junit:4.13.2")
}
