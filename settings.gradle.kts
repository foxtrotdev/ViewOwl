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

rootProject.name = "ViewOwl"

include(":app")
include(":core:model")
include(":core:data")
include(":core:inspection")
include(":core:designsystem")
include(":feature:home")
include(":feature:inspector")
include(":service")
