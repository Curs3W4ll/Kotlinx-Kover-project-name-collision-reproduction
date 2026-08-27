plugins {
  kotlin("jvm") version "2.3.21" apply false
  id("org.jetbrains.kotlinx.kover") version "0.9.9"
}

// IMPORTANT: this is what actually triggers the bug. Left unset, Gradle's default per-project
// group already differs by parent ("<root>.a" vs "<root>.b"), which keeps :a:core and :b:core
// naturally distinct and masks the collision. Forcing every project onto the SAME group (as any
// real multi-module repo publishing everything under one Maven group typically does) is what
// collapses both "core" modules onto the identical default capability `group:project.name`.
allprojects {
  group = "com.example"
}

// Root is the "merging module": it collects coverage from both :a:core and :b:core.
// This is exactly the documented multi-module merge setup from the Kover docs:
// https://kotlin.github.io/kotlinx-kover/gradle-plugin/#merging-reports-from-different-modules
dependencies {
  kover(project(":a:core"))
  kover(project(":b:core"))
}

kover {
  reports {
    total {
      xml {
        xmlFile = layout.buildDirectory.file("reports/kover/merged.xml")
      }
    }
  }
}
