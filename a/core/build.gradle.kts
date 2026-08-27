plugins {
  kotlin("jvm")
  id("org.jetbrains.kotlinx.kover")
  `java-library`
}

dependencies {
  testImplementation(kotlin("test"))
}

tasks.test {
  useJUnitPlatform()
}
