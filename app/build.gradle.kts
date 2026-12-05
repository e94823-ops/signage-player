import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Permanent release key, created once with tools/make-signing-key.sh.
// signing.properties is never committed. Without it, release builds fall back to the
// debug key (fine for testing; such builds can't update copies signed with the real key).
val signingProps = Properties().apply {
    val f = rootProject.file("signing.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
val hasReleaseKey = signingProps.getProperty("storeFile") != null

// ---------------------------------------------------------------------------
// Page shown on first run. Leave it empty for the public app: the stick then
// opens the set-up screen and asks for a link. Set it only for your own builds
// if you want sticks to start on your page with no set-up.
// ---------------------------------------------------------------------------
val defaultSignageUrl = ""
// Offered on the set-up screen as "Use the demo sign".
val demoSignageUrl = "https://signage.apptoolz.dev/demo/"

android {
    namespace = "com.signage.player"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.signage.player"
        minSdk = 22          // Fire OS 5 (oldest Fire TV sticks still in use)
        targetSdk = 30       // Fire OS 8 is API 30; keeps background behaviour predictable
        versionCode = 7
        versionName = "0.3.3"

        buildConfigField("String", "DEFAULT_URL", "\"$defaultSignageUrl\"")
        buildConfigField("String", "DEMO_URL", "\"$demoSignageUrl\"")
        buildConfigField("int", "DEFAULT_RELOAD_MINUTES", "60")
        buildConfigField("boolean", "DEFAULT_DESKTOP_MODE", "true")
    }

    buildFeatures {
        buildConfig = true
    }

    signingConfigs {
        if (hasReleaseKey) {
            create("release") {
                storeFile = file(signingProps.getProperty("storeFile"))
                storePassword = signingProps.getProperty("storePassword")
                keyAlias = signingProps.getProperty("keyAlias")
                keyPassword = signingProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = if (hasReleaseKey) {
                signingConfigs.getByName("release")
            } else {
                logger.warn("signing.properties not found: signing the release with the DEBUG key.")
                signingConfigs.getByName("debug")
            }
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
