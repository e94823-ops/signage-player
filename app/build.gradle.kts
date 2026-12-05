plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// ---------------------------------------------------------------------------
// Page shown on first run. Leave it empty for the public app: the stick then
// opens the set-up screen and asks for a link. Set it only for your own builds
// if you want sticks to start on your page with no set-up.
// ---------------------------------------------------------------------------
val defaultSignageUrl = ""
// Offered on the set-up screen as "Use the demo sign".
val demoSignageUrl = "https://e94823-ops.github.io/signage-player/demo/"

android {
    namespace = "com.signage.player"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.signage.player"
        minSdk = 22          // Fire OS 5 (oldest Fire TV sticks still in use)
        targetSdk = 30       // Fire OS 8 is API 30; keeps background behaviour predictable
        versionCode = 4
        versionName = "0.3.0"

        buildConfigField("String", "DEFAULT_URL", "\"$defaultSignageUrl\"")
        buildConfigField("String", "DEMO_URL", "\"$demoSignageUrl\"")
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
