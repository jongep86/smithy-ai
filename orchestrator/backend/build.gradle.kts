import org.springframework.boot.gradle.plugin.SpringBootPlugin

plugins {
    java
    id("org.springframework.boot") version "4.0.10"
    id("com.diffplug.spotless") version "7.0.3"
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

dependencies {
    implementation(platform(SpringBootPlugin.BOM_COORDINATES))

    compileOnly("org.projectlombok:lombok:1.18.42")
    annotationProcessor("org.projectlombok:lombok:1.18.42")

    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.boot:spring-boot-starter-jdbc")
    implementation("org.xerial:sqlite-jdbc")
    implementation("org.flywaydb:flyway-core")
    // Spring Boot 4 moved integration auto-config out of spring-boot-autoconfigure
    // into per-technology modules; without this Flyway silently never runs.
    implementation("org.springframework.boot:spring-boot-flyway")
    implementation("com.hubspot.jinjava:jinjava:2.8.5")
    implementation("com.fasterxml.jackson.core:jackson-databind")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")
    implementation("com.fasterxml.jackson.dataformat:jackson-dataformat-yaml")
    implementation("dev.smithy-ai:forgejo-client:14.0.3")
    implementation("com.github.victools:jsonschema-generator:4.38.0")
    implementation("com.github.victools:jsonschema-module-jackson:4.38.0")
    // Jira renders wiki markup, not markdown; this converts comment bodies on the way out.
    implementation("com.vladsch.flexmark:flexmark-jira-converter:0.64.8")
    // Kubernetes runtime. The JDK HTTP client avoids Vert.x, whose Netty 4.1
    // clashes with the Netty 4.2 that Spring Boot manages.
    implementation("io.fabric8:kubernetes-client:7.9.0") {
        exclude(group = "io.fabric8", module = "kubernetes-httpclient-vertx")
    }
    implementation("io.fabric8:kubernetes-httpclient-jdk:7.9.0")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("io.fabric8:kubernetes-server-mock:7.9.0")

    constraints {
        // jinjava 2.8.5 still pulls guava 33.3.1-jre, which has a HIGH CVE fixed in 33.7.2.
        implementation("com.google.guava:guava:33.7.2-jre")
    }
}

spotless {
    java {
        toggleOffOn()
        removeUnusedImports()
        trimTrailingWhitespace()
        endWithNewline()
        prettier(mapOf("prettier" to "3.5.3", "prettier-plugin-java" to "2.8.1"))
            .config(mapOf(
                "tabWidth" to 4,
                "useTabs" to false,
                "printWidth" to 120,
                "plugins" to listOf("prettier-plugin-java")
            ))
    }
}

tasks.named<ProcessResources>("processResources") {
    dependsOn(":frontend:assembleFrontend")
    from(project(":frontend").layout.buildDirectory.dir("dist")) {
        into("static")
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}
