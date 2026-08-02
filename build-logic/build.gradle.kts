plugins {
    `kotlin-dsl`
}

group = "com.musicplayer.premium.buildlogic"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    compileOnly("com.android.tools.build:gradle:8.7.2")
    compileOnly("org.jetbrains.kotlin:kotlin-gradle-plugin:2.0.21")
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = "musicplayer.android.application"
            implementationClass = "com.musicplayer.premium.gradle.AndroidApplicationConventionPlugin"
        }
        register("androidLibrary") {
            id = "musicplayer.android.library"
            implementationClass = "com.musicplayer.premium.gradle.AndroidLibraryConventionPlugin"
        }
        register("androidFeature") {
            id = "musicplayer.android.feature"
            implementationClass = "com.musicplayer.premium.gradle.AndroidFeatureConventionPlugin"
        }
        register("compose") {
            id = "musicplayer.compose"
            implementationClass = "com.musicplayer.premium.gradle.ComposeConventionPlugin"
        }
        register("hilt") {
            id = "musicplayer.hilt"
            implementationClass = "com.musicplayer.premium.gradle.HiltConventionPlugin"
        }
        register("room") {
            id = "musicplayer.room"
            implementationClass = "com.musicplayer.premium.gradle.RoomConventionPlugin"
        }
    }
}
