plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("org.jetbrains.kotlin.plugin.compose")
}

// The ad SDK is a build-time choice, not a runtime flag: `-PdabshAds=false` compiles the app
// without the ads source set, without the Google Mobile Ads and consent dependencies, and
// without their manifest entries, so there is nothing to initialise and no permission to ask
// for. The default keeps the current build unchanged.
val withAds: Boolean = (findProperty("dabshAds") as String?)?.toBoolean() ?: true

android {
    namespace = "com.majek.dabsh"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.majek.dabsh"
        minSdk = 21
        targetSdk = 36
        // 7 / 1.5: the ads-off build. `-PdabshAds=false` removes the ad SDK, its consent SDK
        // and their manifest entries entirely; the default build keeps the test banner.
        versionCode = 7
        versionName = "1.5"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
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

    sourceSets {
        getByName("main") {
            // Exactly one of these defines com.majek.dabsh.ui.AdsHost.
            java.srcDir(if (withAds) "src/ads/java" else "src/noads/java")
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

    // Ads: banners only, and only in the slot at the bottom of home and result. Absent from the
    // ads-off build, where the code that would use them is not compiled either.
    if (withAds) {
        implementation(libs.play.services.ads)
        // Google's consent SDK: the EEA/UK form AdMob requires before a personalized ad.
        implementation(libs.user.messaging.platform)
    }
    implementation(libs.androidx.foundation)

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
