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

rootProject.name = "blokudoku"

include(":app")
include(":core:domain")
include(":core:data")
include(":core:ui")
include(":feature:game")
include(":feature:settings")
include(":feature:results")
