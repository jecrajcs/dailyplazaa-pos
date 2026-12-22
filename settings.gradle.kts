pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "DailyPlazaaPOS"

include(":app")
include(":core:domain")
include(":core:database")
include(":core:platform")
include(":core:designsystem")
include(":feature:billing")
include(":feature:billbook")
include(":feature:customers")
include(":feature:hisaab")
include(":feature:shop")
include(":feature:settings")
