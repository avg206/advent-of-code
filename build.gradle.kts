plugins {
  kotlin("jvm") version "2.4.21"
}

repositories {
  mavenCentral()
}

dependencies {
  implementation("io.strikt:strikt-core:0.35.1")
  implementation("tools.aqua:z3-turnkey:5.3.3")
}

sourceSets {
  main {
    kotlin.srcDir("src")
  }
}

tasks {
  wrapper {
    gradleVersion = "9.7.1"
  }

  // Runs the top-level main() of any file: ./gradlew runFile -PmainClass=_2025_01Kt
  register<JavaExec>("runFile") {
    group = "application"
    description = "Runs main() of the class given by -PmainClass"
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass = providers.gradleProperty("mainClass")
    workingDir = rootDir
    standardInput = System.`in`
  }
}
