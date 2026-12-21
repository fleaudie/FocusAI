pluginManagement {
    includeBuild("build-logic")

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
    repositoriesMode.set(
        RepositoriesMode.FAIL_ON_PROJECT_REPOS
    )

    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "FocusAI"

// Application
include(":app")

// Core Modules
include(":core:common")
include(":core:model")
include(":core:designsystem")
include(":core:ui")

// Architecture Modules
include(":domain")
include(":data")

// Feature modules
include(":feature:today")
include(":feature:tasks")
include(":feature:planner")
include(":feature:habits")
include(":feature:focus")
include(":feature:goals")
include(":feature:insights")
include(":feature:assistant")
include(":feature:settings")
include(":feature:onboarding")
