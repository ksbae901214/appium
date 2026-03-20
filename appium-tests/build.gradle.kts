plugins {
    kotlin("jvm") version "1.9.25"
}

group = "com.example.appium"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
    }
}

dependencies {
    testImplementation("io.appium:java-client:9.3.0")
    testImplementation("org.seleniumhq.selenium:selenium-java:4.27.0")
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test> {
    useJUnitPlatform()

    systemProperty("server.url", System.getProperty("server.url") ?: "http://localhost:8080")
    systemProperty("appium.url", System.getProperty("appium.url") ?: "http://localhost:4723")
}
