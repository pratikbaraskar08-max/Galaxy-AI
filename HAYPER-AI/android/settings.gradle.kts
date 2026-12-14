pluginManagement {
    repositories {
        google()
        // Reduce transient Maven Central rate-limit failures in CI; keep Central as fallback.
        maven {
            name = "Google Cloud Storage Maven Central mirror"
            url = uri("https://maven-central.storage-download.googleapis.com/maven2/")
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        // Primary mirror for Central artifacts, with Maven Central retained as fallback.
        maven {
            name = "Google Cloud Storage Maven Central mirror"
            url = uri("https://maven-central.storage-download.googleapis.com/maven2/")
        }
        mavenCentral()
    }
}
rootProject.name = "HAYPER-AI"
include(":app")
