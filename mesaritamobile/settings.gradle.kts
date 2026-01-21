pluginManagement {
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

        // WAJIB untuk MPAndroidChart
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "MesaritaMobile"
include(":app")
