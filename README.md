# Kotlin Weather API Automation

A Kotlin-based API test automation project for validating the [Weatherstack Current Weather API](https://weatherstack.com/).

The project demonstrates API automation with Kotlin, REST Assured, Spring Boot, Spock, JUnit 5, Jackson, JSON Schema validation, WireMock, and Allure reporting.

## Project overview

The project supports two ways to call the Weatherstack client:

- **Real Weatherstack API** — sends requests to `http://api.weatherstack.com/` and requires a private API access key.
- **WireMock integration tests** — Spock tests use a local WireMock server on a dynamically allocated port. These tests do not call Weatherstack and do not require a real API key.

The client sends a `GET` request to the `/current` endpoint. The response is checked for the expected HTTP status, validated against the JSON Schema, deserialized into Kotlin DTOs, and checked against the requested city.

The current Spock specification tests Berlin, London, Madrid, and Oslo.

## Technology stack

| Area | Technologies |
|---|---|
| Language | Kotlin 2.2.21, Groovy 4.0.22 |
| Runtime | Java 21 |
| Build | Gradle Kotlin DSL, Gradle Wrapper 8.14.3 |
| API testing | REST Assured 5.5.0 |
| Test frameworks | Spock 2.3, JUnit 5 |
| Application context / DI | Spring Boot 2.7.18 |
| Mock HTTP server | WireMock 2.35.1 |
| JSON mapping | Jackson, Jackson Kotlin module, Jackson Java Time module |
| Contract validation | REST Assured JSON Schema Validator |
| Reporting | Allure Gradle plugin 4.3.0, Allure 2.42.1, Allure REST Assured 2.33.0 |
| Logging | Kotlin Logging, Log4j2 |

## What is covered

### Weatherstack Current Weather API

`WeatherApiSpec` covers the Current Weather endpoint. It:

- sends a `GET` request to `/current`;
- passes `access_key` and `query` as query parameters through `ProcessService`;
- checks for HTTP `200 OK`;
- validates the response against `currentWeatherJsonSchema.json`;
- deserializes the response into `CurrentWeatherResponse`;
- verifies both `location.name` and `request.query` against the requested city.

The response for each WireMock test is generated from Kotlin DTOs by `getValidCityWeatherResponse(city)` and serialized with the project's configured Jackson `jsonObjectMapper`.

### Supporting test

A JUnit 5 test checks that timestamps representing the same instant with different UTC offsets are deserialized to equal `Instant` values.

### Reusable test infrastructure

- `ProcessService` encapsulates the Weatherstack request and response checks.
- `RestResponseProcessing` executes REST Assured requests, validates status and JSON Schema, and deserializes the response.
- `RestAssuredSpecifications` provides shared request and response specifications.
- `AllureRestAssuredFilter` attaches HTTP request and response details to Allure test results. The `access_key` query parameter is masked in the attached request URL.
- `WireMockService` creates test-specific stubs and generates response bodies from DTOs.
- `AbstractSpringSpec` starts and stops an individual WireMock server for each Spock test.
- `jsonObjectMapper` configures Jackson modules, UTC handling, null exclusion, date serialization, and indented (pretty-printed) JSON output.

## Project structure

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
│   │               ├── AllureRestAssuredFilter.kt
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
    │   ├── MainTest.kt
    │   ├── code
    │   │   ├── config/TestConfig.kt
    │   │   └── service/WireMockService.kt
    └── resources
        ├── SpockConfig.groovy
        ├── __files/current-weather-sevastopol.json
        └── currentWeatherJsonSchema.json
```

## Prerequisites

- JDK 21 (the Gradle build uses a Java 21 toolchain).
- No separately installed Gradle is required when using the supplied Gradle Wrapper.
- A Weatherstack account and API access key only when calling the real API.
- Network access to Weatherstack only when calling the real API.

## Configuration: real Weatherstack API key

The real API key is read from the `WEATHERSTACK_API_KEY` environment variable. In `src/main/resources/application.yaml`, the property is configured as:

```yaml
project:
  api:
    baseUri: http://api.weatherstack.com/
    appHeaderJson: application/json
    key: ${WEATHERSTACK_API_KEY:}
```

The default value is empty. `ProcessService.getCityWeatherWithKey()` checks that the key is not blank and throws an explanatory exception if it has not been configured.

### Linux

Set the variable in the terminal before running the application or a test that calls the real Weatherstack service:

```bash
export WEATHERSTACK_API_KEY="your-real-weatherstack-api-key"
```

Then run the required Gradle task from the same terminal session.

### IntelliJ IDEA

For a run configuration that calls the real Weatherstack service, add this entry under **Run/Debug Configurations → Environment variables**:

```text
WEATHERSTACK_API_KEY=your-real-weatherstack-api-key
```

Configure the variable only for the application or test run configuration that needs the real API.

### Optional local application configuration

`application.yaml` imports `application-local.yaml` from the project working directory:

```yaml
spring:
  config:
    import: optional:file:./application-local.yaml
```

This file can hold local-only Spring configuration, for example:

```yaml
project:
  api:
    key: your-real-weatherstack-api-key
```

`application-local.yaml` is listed in `.gitignore` and must remain local. Do not commit it or put a real key in a tracked configuration file.

### About `.env.example`

The repository contains `.env.example` as a reminder of the required variable:

```dotenv
WEATHERSTACK_API_KEY=your_api_key_here
```

Spring Boot does **not** automatically load `.env` files. Copying `.env.example` to `.env` is not sufficient to expose the variable to the application. Use an environment variable in the shell/IDEA, or the ignored `application-local.yaml` option described above.

### Security rules

- Never commit a real Weatherstack key.
- Never hardcode the key in Kotlin/Groovy source, tracked YAML files, or test fixtures.
- The Allure request attachment masks the `access_key` query parameter in the URL; do not assume this masks credentials placed in arbitrary headers or request bodies.
- If a real key was committed or exposed, revoke it in Weatherstack and create a replacement. Removing it from the latest commit does not remove it from Git history.

## WireMock integration tests

WireMock replaces the external Weatherstack API in the Spock integration tests. Each Spock test starts its **own WireMock server on a dynamically allocated port**. This avoids fixed-port conflicts and keeps mappings and request history isolated between tests.

### WireMock lifecycle

All Spock integration specifications should extend `AbstractSpringSpec`. The base class:

- creates a `WireMockServer` with `options().dynamicPort()` in `setup()`;
- starts the server before each test;
- stops that test's server in `cleanup()`;
- supplies the test-only API key `test-api-key` through `@TestPropertySource`.

The server URL is dynamic. Obtain it from `wireMockServer.baseUrl()` and pass it to `ProcessService`. The real `WEATHERSTACK_API_KEY` is not required for these WireMock tests.

### Registering a stub

`WeatherApiSpec` uses `WireMockService` to register a stub for the `/current` endpoint. Each request is matched using a unique `X-Test-Id` header. `WireMockService` creates the header with a UUID and uses the same header when registering the stub and sending the request.

The stub response body is generated from the DTO for the requested city:

```kotlin
jsonObjectMapper.writeValueAsString(getValidCityWeatherResponse(city))
```

This means the active test flow does not read `current-weather-sevastopol.json` through `withBodyFile`; it builds its response body programmatically. The JSON fixture remains in the test resources as a sample response file.

When adding scenarios, keep stubs test-specific and use unique request identifiers. Do not start, stop, or reset a shared WireMock server in individual test methods; let `AbstractSpringSpec` manage its lifecycle.

## Run the tests

Run all tests from the project root:

```bash
./gradlew clean test
```

`clean` removes previous build outputs before `test` executes. The test task uses JUnit Platform to run the JUnit 5 and Spock tests.

To run tests without cleaning first:

```bash
./gradlew test
```

The WireMock-based `WeatherApiSpec` does not need a real Weatherstack key. `AbstractSpringSpec` supplies the test key and each test passes its local WireMock base URL to `ProcessService`. Set `WEATHERSTACK_API_KEY` only when running the application or a test that is intended to call the real Weatherstack API.

## Allure test reports

The project uses the Allure Gradle plugin and the Allure REST Assured integration. The REST Assured filter attaches the HTTP request and response to the corresponding test result, making the exchange available from the Allure report.

### 1. Run tests and generate Allure results

First execute the tests:

```bash
./gradlew clean test
```

Allure test result files are written to:

```text
build/allure-results/
```

Generate test results before running either report task. If the test task has not run or no Allure result files were produced, there will be no meaningful report to display.

### 2. Generate the static Allure report — `allureReport`

Run:

```bash
./gradlew allureReport
```

The HTML report is generated at:

```text
build/reports/allure-report/allureReport/
```

Open the generated `index.html` in a browser. The report is static and can be inspected after the Gradle task has finished.

### 3. Generate and serve the report — `allureServe`

Run:

```bash
./gradlew allureServe
```

This task generates the report and starts a local web server so that the report opens in a browser. Keep the Gradle process running while viewing the served report. Stop the server with `Ctrl+C` in the terminal.

### Recommended workflow

```bash
./gradlew clean test
./gradlew allureReport
```

Or, when you want to open the report immediately through the local server:

```bash
./gradlew clean test
./gradlew allureServe
```

If you rerun tests and want a fresh report, run the report task again after the test run. The `clean` task removes the previous `build/` directory, including earlier Allure results and reports.

## Other test output

Gradle's HTML test report is available at:

```text
build/reports/tests/test/index.html
```

This is the standard Gradle test report; it is separate from the Allure report.

## Notes and current scope

This repository is a focused API automation example for the Weatherstack Current Weather endpoint. The current test suite should not be interpreted as broad coverage of all Weatherstack endpoints or all possible API scenarios.

## Author

**Andrey Shulga**

QA Automation Engineer | Kotlin | Java | REST Assured | API Testing

GitHub: [Andrey7Shulga](https://github.com/Andrey7Shulga)
