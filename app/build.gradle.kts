plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("org.jetbrains.kotlin.plugin.compose")
    // Generates a baseline profile from a real run on a device (see :baselineprofile).
    alias(libs.plugins.androidx.baselineprofile)
}

android {
    namespace = "com.majek.dabsh"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.majek.dabsh"
        // 24, not 21: Play's automatic protection refuses a bundle below 24.
        minSdk = 24
        targetSdk = 36
        // 7 / 1.5: the ads-off flavor. `noAds` carries no ad SDK, no consent SDK, no INTERNET
        // permission and no AdMob app id; `withAds` keeps the test banner.
        versionCode = 8
        versionName = "1.5.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    // Two flavors, one difference: whether the app carries an ad SDK at all.
    // `withAds` has Google Mobile Ads, the UMP consent SDK, the INTERNET permission and the
    // AdMob app id (src/withAds/AndroidManifest.xml). `noAds` has none of it: no dependency, no
    // permission, no manifest entry, and com.majek.dabsh.ui.AdsHost from src/noAds does nothing.
    flavorDimensions += "ads"
    productFlavors {
        create("withAds") { dimension = "ads" }
        create("noAds") { dimension = "ads" }
    }

    // The upload key never lives in the repository: the repo is public, and a committed
    // keystore lets anyone sign an update as him. CI writes it from a secret and points
    // DABSH_KEYSTORE at it; a local build without those variables produces an unsigned
    // bundle instead of failing.
    val keystorePath = System.getenv("DABSH_KEYSTORE")
    val storePasswordEnv = System.getenv("DABSH_STORE_PASSWORD")
    val keyAliasEnv = System.getenv("DABSH_KEY_ALIAS") ?: "dabsh-upload"
    val keyPasswordEnv = System.getenv("DABSH_KEY_PASSWORD") ?: storePasswordEnv
    val hasSigningKey = keystorePath != null && storePasswordEnv != null &&
        keyPasswordEnv != null && file(keystorePath).exists()

    signingConfigs {
        if (hasSigningKey) {
            create("release") {
                storeFile = file(keystorePath!!)
                storePassword = storePasswordEnv
                keyAlias = keyAliasEnv
                keyPassword = keyPasswordEnv
            }
        }
    }

    buildTypes {
        release {
            if (hasSigningKey) {
                signingConfig = signingConfigs.getByName("release")
            }
            // Enables code-related app optimization.
            isMinifyEnabled = true

            // Enables resource shrinking.
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }

    buildFeatures {
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.1"
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    // The module that walks the app on a device; without this line the generator has nothing to
    // run and silently produces an empty profile.
    baselineProfile(project(":baselineprofile"))

    // appcompat and material stay: the XML theme parents (Theme.Material3.DayNight) come from them.
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)

    // Compose
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.ui)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.runtime)
    implementation(libs.androidx.animation)

    // Ads: banners only, and only in the slot at the bottom of home and result. The noAds
    // flavor does not have these on its classpath at all.
    "withAdsImplementation"(libs.play.services.ads)
    // Google's consent SDK: the EEA/UK form AdMob requires before a personalized ad.
    "withAdsImplementation"(libs.user.messaging.platform)
    implementation(libs.androidx.foundation)
    // Installs the bundled baseline profile on phones that did not get it from Play.
    implementation(libs.androidx.profileinstaller)

    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    // Drives the real UI on the emulator: the walkthrough is evidence, not unit coverage.
    androidTestImplementation("androidx.compose.ui:ui-test-junit4:1.8.3")
    // Dismisses the emulator's own system dialogs before a screenshot.
    androidTestImplementation("androidx.test.uiautomator:uiautomator:2.3.0")
    debugImplementation("androidx.compose.ui:ui-test-manifest:1.8.3")
}
