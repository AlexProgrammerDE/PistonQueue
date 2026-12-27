plugins {
    id("pq.platform-conventions")
    id("xyz.jpenilla.run-velocity") version "3.2.0"
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

val velocityApiVersion = "4.4.1"

dependencies {
    implementation(projects.pistonqueueShared)
    compileOnly(projects.pistonqueueBuildData)

    implementation("net.pistonmaster:PistonUtils:1.4.0")
    implementation("org.bstats:bstats-velocity:3.2.1")

    val velocityApi = "com.velocitypowered:velocity-api:$velocityApiVersion"
    compileOnly(velocityApi)
    testImplementation(velocityApi)
    compileOnly("com.github.spotbugs:spotbugs-annotations:4.10.5")
}

tasks {
  runVelocity {
    velocityVersion(velocityApiVersion)
  }
}
