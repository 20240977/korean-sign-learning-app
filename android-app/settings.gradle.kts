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

rootProject.name = "FeelingKoreanSigns"

include(":app")
include(":core:domain")
include(":core:data")
include(":core:ui")
if (providers.gradleProperty("performanceTests").isPresent) include(":benchmark")
