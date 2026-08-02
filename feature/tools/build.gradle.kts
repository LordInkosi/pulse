plugins {
    id("musicplayer.android.feature")
}

android {
    namespace = "com.musicplayer.premium.feature.tools"
    compileSdk = 35

    defaultConfig {
        minSdk = 29
    }

    kotlinOptions {
        jvmTarget = "17"
        freeCompilerArgs = freeCompilerArgs + listOf("-Xcontext-receivers", "-opt-in=kotlin.RequiresOptIn")
    }
}

dependencies {
    implementation(project(":core:audio"))
    implementation(project(":core:metadata"))
    implementation(project(":core:common"))

    implementation(libs.coil.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.coroutines.core)
    implementation(libs.coroutines.android)

    testImplementation(libs.junit)
    testImplementation(libs.turbine)
    testImplementation(libs.truth)
    testImplementation(libs.mockk)
    testImplementation(libs.coroutines.test)
}
