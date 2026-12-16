import org.jetbrains.kotlin.gradle.tasks.KotlinCompile
import org.gradle.api.tasks.compile.GroovyCompile
import java.net.URI

plugins {
    id("org.springframework.boot") version "2.7.18"
    id("io.spring.dependency-management") version "1.1.0"
    id("io.qameta.allure") version "2.8.1"
    kotlin("jvm") version "2.2.21"
    kotlin("plugin.spring") version "2.2.21"
    application
    groovy
}

group = "org.example"
version = "1.0-SNAPSHOT"
extra["rest-assured.version"] = "5.5.0"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

repositories {
    mavenCentral()
    gradlePluginPortal()
    // Spock's snapshots are available from the Sonatype OSS snapshot repository
    maven {  url  = URI.create("https://oss.sonatype.org/content/repositories/snapshots/")}
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter")
    developmentOnly("org.springframework.boot:spring-boot-devtools")
    implementation("org.springframework.boot:spring-boot-starter-log4j2")
    annotationProcessor("org.springframework.boot:spring-boot-configuration-processor")
    testImplementation("org.springframework.boot:spring-boot-starter-test")

    //Jackson
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")
    //REST Assured
    implementation("io.rest-assured:rest-assured:5.5.0")
    implementation("io.rest-assured:rest-assured-all:5.5.0")
    implementation("io.rest-assured:json-path:5.5.0")
    implementation("io.rest-assured:xml-path:5.5.0")
    implementation("io.rest-assured:json-schema-validator:5.5.0")
    //Logs
    implementation("io.github.microutils:kotlin-logging:2.1.23")
    implementation("io.github.microutils:kotlin-logging-jvm:2.1.23")
    //Allure
    implementation("io.qameta.allure:allure-model:2.20.0")
    implementation("io.qameta.allure:allure-generator:2.20.0")
    implementation("io.qameta.allure:allure-java-commons:2.20.0")
    implementation("io.qameta.allure:allure-attachments:2.20.0")
    implementation("ru.yandex.qatools.allure:allure-java-adaptor-api:1.5.4")
    //Groovy
    implementation(platform("org.apache.groovy:groovy-bom:4.0.5"))
    implementation("org.apache.groovy:groovy")
    //Spock
    testImplementation(platform("org.spockframework:spock-bom:2.3-groovy-4.0"))
    testImplementation("org.spockframework:spock-spring")
    testImplementation("org.spockframework:spock-core")
    //WireMock
    testImplementation("com.github.tomakehurst:wiremock-jre8:2.35.1")

    testImplementation("org.hamcrest:hamcrest-core:2.2") // only necessary if Hamcrest matchers are used
    testRuntimeOnly("net.bytebuddy:byte-buddy:1.12.17") // allows mocking of classes (in addition to interfaces)
    testRuntimeOnly("org.objenesis:objenesis:3.3") // allows mocking of classes without default constructor (together with ByteBuddy or CGLIB)

    //JUnit
    implementation("org.junit.jupiter:junit-jupiter:5.7.1")
    implementation("org.junit.platform:junit-platform-launcher")
}

configurations {
    all {
        exclude( group = "org.springframework.boot", module = "spring-boot-starter-logging")
    }
}

tasks.withType<KotlinCompile>().configureEach {
    compilerOptions.jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
}

tasks.named<GroovyCompile>("compileTestGroovy") {
    dependsOn(tasks.named("compileTestKotlin"))
    classpath += files(
        tasks.named<KotlinCompile>("compileTestKotlin")
            .get()
            .destinationDirectory
    )
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        events("passed", "skipped", "failed")
        showExceptions = true
        exceptionFormat =  org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
        showCauses = true
        showStackTraces = true
        showStandardStreams = false
    }
}

application {
    mainClass.set("MainKt")
}