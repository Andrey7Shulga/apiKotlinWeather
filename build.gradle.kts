import org.jetbrains.kotlin.gradle.tasks.KotlinCompile
import java.net.URI

plugins {
    id("org.springframework.boot") version "2.7.7"
    id("io.spring.dependency-management") version "1.1.0"
    id("io.qameta.allure") version "2.8.1"
    kotlin("jvm") version "1.7.21"
    application
    groovy
}

group = "org.example"
version = "1.0-SNAPSHOT"
java.sourceCompatibility = JavaVersion.VERSION_11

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
//    {
//        exclude(
//            "spring-boot-starter-logging",
//            "logback-classic"
//        )
//    }

    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")
    implementation("io.github.microutils:kotlin-logging-jvm:3.0.4")
//    implementation(group = "ch.qos.logback", name = "logback-classic", version = "1.4.5")
    //REST Assured
    implementation("io.rest-assured:rest-assured:5.3.0")
    implementation("io.rest-assured:json-path:5.3.0")
    implementation("io.rest-assured:xml-path:5.3.0")
    implementation("io.rest-assured:json-schema-validator:5.3.0")
    //Logs
//    implementation("org.apache.logging.log4j:log4j-api:2.19.0")
//    implementation("org.apache.logging.log4j:log4j-core:2.19.0")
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
    testImplementation("org.spockframework:spock-spring:2.4-M1-groovy-4.0")
    testImplementation("org.spockframework:spock-core")

    testImplementation("org.hamcrest:hamcrest-core:2.2") // only necessary if Hamcrest matchers are used
    testRuntimeOnly("net.bytebuddy:byte-buddy:1.12.17") // allows mocking of classes (in addition to interfaces)
    testRuntimeOnly("org.objenesis:objenesis:3.3") // allows mocking of classes without default constructor (together with ByteBuddy or CGLIB)

    testImplementation(kotlin("test-junit5"))
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine")
}

configurations {
    all {
        exclude( group = "org.springframework.boot", module = "spring-boot-starter-logging")
    }
}

tasks {
    withType<KotlinCompile> {
        kotlinOptions.jvmTarget = "11"
    }
    withType<Test> {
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
}

application {
    mainClass.set("MainKt")
}