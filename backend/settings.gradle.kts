plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "sift"

include("common", "api-service", "ingestion-worker")
