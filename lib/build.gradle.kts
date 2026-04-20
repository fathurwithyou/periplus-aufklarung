plugins {
    `java-library`
}

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(libs.selenium.java)
    testImplementation(libs.testng)
    testImplementation(libs.slf4j.api)
    testRuntimeOnly(libs.slf4j.simple)
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

val suiteFile = layout.projectDirectory.file("src/test/resources/testng.xml")

tasks.named<Test>("test") {
    useTestNG {
        suites(suiteFile.asFile)
    }

    // Pass-through for CLI overrides:
    //   ./gradlew test -Pperiplus.email=qa@example.com -Pperiplus.password=secret
    listOf(
        "periplus.baseUrl",
        "periplus.email",
        "periplus.password",
        "periplus.searchKeyword",
        "periplus.browser",
        "periplus.headless",
    ).forEach { key ->
        (project.findProperty(key) as String?)?.let { systemProperty(key, it) }
    }

    testLogging {
        events("started", "passed", "failed", "skipped")
        showStandardStreams = true
    }
}
