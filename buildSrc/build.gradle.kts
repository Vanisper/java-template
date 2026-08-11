plugins {
    `kotlin-dsl`
}

repositories {
    mavenCentral()
    gradlePluginPortal()
}

dependencies {
    implementation("io.freefair.lombok:io.freefair.lombok.gradle.plugin:8.11")
    implementation("org.springframework.boot:org.springframework.boot.gradle.plugin:4.1.0")
    implementation("io.spring.dependency-management:io.spring.dependency-management.gradle.plugin:1.1.7")
}
