pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
        // ✅ Repositorio JitPack
        maven(url = "https://jitpack.io")
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // ✅ También aquí el repositorio JitPack
        maven(url = "https://jitpack.io")
    }
}

rootProject.name = "Acerolometro"
include(":app")
