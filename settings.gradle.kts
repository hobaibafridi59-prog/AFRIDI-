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

rootProject.name = "AFRIDI"

include(":app")
include(":core:common")
include(":core:design")
include(":core:network")
include(":core:database")
include(":core:security")
include(":feature:ai-orchestrator")
include(":feature:local-ai")
include(":feature:cloud-ai")
include(":feature:voice-agent")
include(":feature:visual-ai")
include(":feature:phone-control")
include(":feature:settings")
