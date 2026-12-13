plugins {
    alias(libs.plugins.android.test)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.androidx.baselineprofile)
}

/**
 * Generates Dabsh's baseline profile from a real run on a device.
 *
 * A com.android.test module: it instruments the app, walks the journey a person actually takes
 * (cold start, pick solo, name the players, set the target, play a round), and records what got
 * hot. The output replaces the hand-written app/src/main/baseline-prof.txt.
 *
 * Pattern: android/nowinandroid benchmarks/ + android/performance-samples MacrobenchmarkSample.
 */
android {
    namespace = "com.majek.dabsh.baselineprofile"
    compileSdk = 36

    defaultConfig {
        // Baseline profiles only matter from API 28 up; below that the app is fully AOT compiled.
        minSdk = 28
        targetSdk = 36
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // The same flavor dimension as the app, so the benchmark builds the variant that ships.
    flavorDimensions += "ads"
    productFlavors {
        create("withAds") { dimension = "ads" }
        create("noAds") { dimension = "ads" }
    }

    targetProjectPath = ":app"

    // The benchmark runs in its own process, not inside the app's.
    experimentalProperties["android.experimental.self-instrumenting"] = true

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

baselineProfile {
    // CI starts an emulator and hands it over; no managed device to download and provision here.
    useConnectedDevices = true
}

dependencies {
    implementation(libs.androidx.benchmark.macro.junit4)
    implementation(libs.androidx.junit)
    implementation(libs.androidx.espresso.core)
    implementation(libs.androidx.test.runner)
    implementation(libs.androidx.test.rules)
    implementation(libs.androidx.test.uiautomator.bench)
}
