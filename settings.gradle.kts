pluginManagement {
  repositories {
    google {
      content {
        includeGroupByRegex("com\\.android.*")
        includeGroupByRegex("com\\.google.*")
        includeGroupByRegex("androidx.*")
      }
    }
    // Google's mirror of Maven Central first: runners get HTTP 429 from repo.maven.apache.org (runs 49658909165,
    // 49825443778); Maven Central stays as the fallback
    maven("https://maven-central.storage-download.googleapis.com/maven2/")
    mavenCentral()
    gradlePluginPortal()
  }
}

plugins { id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0" }

dependencyResolutionManagement {
  repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
  repositories {
    google()
    // Google's mirror of Maven Central first: runners get HTTP 429 from repo.maven.apache.org (runs 49658909165,
    // 49825443778); Maven Central stays as the fallback
    maven("https://maven-central.storage-download.googleapis.com/maven2/")
    mavenCentral()
  }
}

rootProject.name = "Sefr Ta Farhangian"

include(":app")
// Konkur planner merged into this app: :engine = planning engine (ir.konkur.engine), :planner = its screens, widgets,
// notifications, alarms, Room database and settings (ir.konkur.planner). One app, one launcher icon (MainActivity).
include(":engine")
include(":planner")
