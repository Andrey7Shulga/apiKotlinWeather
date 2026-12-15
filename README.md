# Kotlin Weather API Automation

A Kotlin-based API test automation project for validating the [Weatherstack Current Weather API](https://weatherstack.com/).

The project demonstrates a layered approach to API test automation using REST Assured, Spring Boot, Spock, JUnit 5, and JSON Schema validation.

## Project Overview

The tests send requests to the Weatherstack `current` endpoint, validate the HTTP response and response structure, deserialize the JSON payload into Kotlin DTOs, and verify that the returned location matches the requested city.

The repository also contains reusable request/response utilities and a custom Jackson deserializer for `java.time.Instant`.

## Technology Stack

| Area | Technologies |
|---|---|
| Language | Kotlin 1.7.21, Groovy 4 |
| Runtime | Java 11 |
| Build | Gradle Kotlin DSL |
| API testing | REST Assured 5.x |
| Test frameworks | Spock 2.x, JUnit 5 |
| Application context / DI | Spring Boot 2.7.7 |
| JSON mapping | Jackson, Jackson Kotlin module |
| Contract / structure validation | JSON Schema Validator |
| Logging | Kotlin Logging, Log4j2 |
| Reporting dependencies | Allure libraries |

## What Is Covered

### API test

The Spock specification currently covers the Weatherstack Current Weather endpoint:

- Sends a `GET` request to the `current` endpoint.
- Supplies the API access key and city as query parameters.
- Checks for HTTP `200 OK`.
- Validates the response against `currentWeatherJsonSchema.json`.
- Deserializes the response into `CurrentWeatherResponse`.
- Verifies the returned city name and request query.

The current example uses **Sevastopol** as its test city.

### Supporting test

A JUnit 5 test verifies that timestamps representing the same instant with different UTC offsets are deserialized to equal `Instant` values.

### Reusable test infrastructure

- Centralized REST Assured request and response specifications.
- A reusable request-processing component supporting HTTP method, headers, body, query parameters, and path parameters.
- Typed Kotlin DTOs for the Weatherstack response.
- Jackson configuration for Kotlin and Java time types.
- JSON Schema validation before response deserialization.

## Project Structure

```text
src
├── main
│   ├── kotlin
│   │   ├── Main.kt
│   │   └── code
│   │       ├── config
│   │       │   ├── LibConfig.kt
│   │       │   └── MainProperties.kt
│   │       ├── dto
│   │       │   ├── Request.kt
│   │       │   └── Response.kt
│   │       ├── service
│   │       │   └── ProcessService.kt
│   │       └── util
│   │           ├── Generator.kt
│   │           ├── InstantDeserializer.kt
│   │           ├── Json.kt
│   │           └── restAssured
│   │               ├── RestAssuredSpecifications.kt
│   │               └── RestResponseProcessing.kt
│   └── resources
│       ├── application.yaml
│       └── logback.xml
└── test
    ├── groovy
    │   ├── AbstractSpringSpec.groovy
    │   └── WeatherApiSpec.groovy
    ├── kotlin
    │   └── MainTest.kt
    └── resources
        └── currentWeatherJsonSchema.json
```

## Prerequisites

- JDK 11
- A Weatherstack API account and API access key
- Network access to the Weatherstack API

## Configuration

The application reads the API base URI, JSON accept header, and access key from the `project.api` properties in:

```text
src/main/resources/application.yaml
```

Before running the tests, configure your own Weatherstack API key locally.

**Security:** never commit a real API key, credentials, or other secrets to source control. The repository's configuration should be changed to read secrets from environment variables or another secret-management mechanism before sharing it publicly. If a key has already been committed, rotate it and remove it from Git history; deleting it from the latest version alone is not sufficient.

## Run the Tests

The ZIP archive supplied for review contains the Gradle wrapper scripts but does not include the wrapper JAR or wrapper configuration directory. Until the complete Gradle Wrapper is added to the repository, use an installed Gradle version:

```bash
gradle test
```

Alternatively, restore the complete Gradle Wrapper files and then run:

On macOS / Linux:

```bash
./gradlew test
```

On Windows:

```bat
gradlew.bat test
```

The Gradle `test` task is configured to use the JUnit Platform, which supports the JUnit 5 and Spock tests in this project.

## Notes and Current Scope

This repository is a focused API automation example for the Weatherstack Current Weather endpoint. The checked-in test suite is intentionally described according to the tests currently present in the source code; it should not be interpreted as broad coverage of all Weatherstack endpoints or all API test scenarios.

Allure libraries are declared as dependencies, but a complete Allure reporting workflow is not demonstrated by the current test sources and build configuration.

## Author

**Andrey Shulga**

QA Automation Engineer | Kotlin | Java | REST Assured | API Testing

GitHub: [Andrey7Shulga](https://github.com/Andrey7Shulga)
