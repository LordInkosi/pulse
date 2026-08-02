pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}
rootProject.name = "MusicPlayer"
include(":app")

include(":core:common")
include(":core:data")
include(":core:domain")
include(":core:media")
include(":core:ui")
include(":core:audio")
include(":core:metadata")
include(":core:backup")

include(":feature:library")
include(":feature:player")
include(":feature:playlist")
include(":feature:search")
include(":feature:settings")
include(":feature:tools")
