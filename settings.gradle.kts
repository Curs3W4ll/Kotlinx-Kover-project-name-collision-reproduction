rootProject.name = "kover-merge-capability-bug"

pluginManagement {
  repositories {
    gradlePluginPortal()
    mavenCentral()
  }
}

@Suppress("UnstableApiUsage")
dependencyResolutionManagement {
  repositories {
    mavenCentral()
  }
}

// Two modules with different Gradle paths but the SAME leaf/project name ("core"),
// nested under different parents — this is the trigger for the bug.
include(":a:core", ":b:core")
