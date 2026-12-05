plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// ---------------------------------------------------------------------------
// Change this to your signage page. It is only the first-run default:
// the link can also be changed on the stick (press the Menu ≡ button) or
// over ADB (see README.md) without rebuilding.
// ---------------------------------------------------------------------------
val defaultSignageUrl = "https://example.com"

android {
    namespace = "com.signage.player"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.signage.player"
        minSdk = 22          // Fire OS 5 (oldest Fire TV sticks still in use)
        targetSdk = 30       // Fire OS 8 is API 30; keeps background behaviour predictable
        versionCode = 1
        versionName = "1.0"

        buildConfigField("String", "DEFAULT_URL", "\"$defaultSignageUrl\"")
        buildConfigField("int", "DEFAULT_RELOAD_MINUTES", "60")
        buildConfigField("boolean", "DEFAULT_DESKTOP_MODE", "true")
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            // Signs the release with the debug key so it installs without extra setup.
            // Swap in your own signing config before you hand the APK to anyone else.
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    lint {
        // targetSdk is deliberately below Play Store minimums; this app is sideloaded.
        disable += "ExpiredTargetSdkVersion"
        abortOnError = false
    }
}
