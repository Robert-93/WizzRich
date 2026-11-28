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

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "WizzRich"

include(":app")
include(":core:common")
include(":core:designsystem")
include(":core:database")
include(":data")
include(":domain")
include(":feature:onboarding")
include(":feature:home")
include(":feature:transactions")
include(":feature:budget")
include(":feature:debts")
include(":feature:savings")
include(":feature:wealth")
include(":feature:coach")
include(":feature:investments")
include(":feature:settings")
