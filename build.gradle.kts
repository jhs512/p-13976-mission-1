plugins {
    kotlin("jvm") version "2.1.20"
}

group = "com"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
    implementation("org.json:json:20230227")
}

tasks.test {
    useJUnitPlatform()
}
kotlin {
    jvmToolchain(21)
}