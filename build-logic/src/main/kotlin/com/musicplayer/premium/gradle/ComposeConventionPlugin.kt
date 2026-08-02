package com.musicplayer.premium.gradle

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

class ComposeConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("org.jetbrains.kotlin.plugin.compose")
            }

            dependencies {
                add("implementation", "androidx.compose.ui:ui:1.7.5")
                add("implementation", "androidx.compose.ui:ui-graphics:1.7.5")
                add("implementation", "androidx.compose.material3:material3:1.3.1")
                add("implementation", "androidx.compose.material:material-icons-extended:1.7.5")
                add("implementation", "androidx.compose.animation:animation:1.7.5")
                add("implementation", "androidx.compose.foundation:foundation:1.7.5")
                add("implementation", "androidx.compose.runtime:runtime:1.7.5")
                add("debugImplementation", "androidx.compose.ui:ui-tooling:1.7.5")
                add("debugImplementation", "androidx.compose.ui:ui-test-manifest:1.7.5")
                add("androidTestImplementation", "androidx.compose.ui:ui-test-junit4:1.7.5")
            }
        }
    }
}
