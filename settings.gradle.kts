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
    }
}

rootProject.name = "KashishWorld"
include(":app", ":admin-app")
project(":app").projectDir = file("android-app/app")
project(":admin-app").projectDir = file("android-app/admin-app")
