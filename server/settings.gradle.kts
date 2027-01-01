import com.github.benmanes.gradle.versions.updates.DependencyUpdatesTask

dependencyResolutionManagement {
    @Suppress("UnstableApiUsage")
    repositories {
        mavenCentral()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
    id("org.jetbrains.kotlinx.kover.aggregation") version "0.9.11"
    id("io.github.ben-manes.versions.settings") version "0.67.0"
}

kover {
    enableCoverage()

    reports {
        excludedClasses.add("*ServiceApplicationKt")
    }
}

gradle.rootProject {
    val testReportsDir = layout.projectDirectory.dir("tests-coverage/reports/test")
    tasks.matching { it.name == "koverHtmlReport" }.configureEach {
        (javaClass.getMethod("getHtmlDir").invoke(this) as DirectoryProperty)
            .set(testReportsDir)
    }
    tasks.matching { it.name == "koverXmlReport" }.configureEach {
        (javaClass.getMethod("getReportFile\$kover_gradle_plugin").invoke(this) as RegularFileProperty)
            .set(testReportsDir.file("report.xml"))
    }
}

gradle.rootProject {
    tasks.withType<DependencyUpdatesTask>().configureEach {
        revision = "release"
        rejectPreReleases = true
    }
}

include(":common")
include(":gateway-service")
include(":users-service")
include(":categories-service")
include(":defining-themes-service")
include(":statements-service")

rootProject.name = "server"