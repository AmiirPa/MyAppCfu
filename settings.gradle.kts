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

plugins { id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0" }

dependencyResolutionManagement {
  repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
  repositories {
    google()
    mavenCentral()
  }
}

rootProject.name = "Sefr Ta Farhangian"

include(":app")
// Konkur planner merged into this app: :engine = planning engine (ir.konkur.engine), :planner = its screens, widgets,
// notifications, alarms, Room database and settings (ir.konkur.planner). One app, one launcher icon (MainActivity).
include(":engine")
include(":planner")
