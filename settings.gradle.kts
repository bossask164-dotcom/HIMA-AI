pluginManagement {
    repositories {
        google()
maven { url = uri("https://jitpack.io") }
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
maven { url = uri("https://jitpack.io") }
        mavenCentral()
}

rootProject.name = "HIMA-AI"
include(":app")
