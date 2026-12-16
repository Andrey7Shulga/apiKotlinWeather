# Kotlin Weather API Automation

A Kotlin-based API test automation project for validating the [Weatherstack Current Weather API](https://weatherstack.com/).

The project demonstrates API test automation using Kotlin, REST Assured, Spring Boot, Spock, JUnit 5, JSON Schema validation, and WireMock.

## Project Overview

The project has two ways to configure the Weatherstack client:

- **Real Weatherstack API:** the application sends requests to `http://api.weatherstack.com/` and uses a private API access key.
- **WireMock integration test:** Spock tests redirect the client to a local WireMock server and use a test-only key. No real Weatherstack key or external API request is required for these tests.

The API client sends a `GET` request to the `current` endpoint. The response is checked for HTTP status, validated against the JSON Schema, deserialized into Kotlin DTOs, and checked against the requested city.

The current Spock example uses **Sevastopol** as its test city.

## Technology Stack

| Area | Technologies |
|---|---|
| Language | Kotlin 1.7.21, Groovy 4 |
| Runtime | Java 11 |
| Build | Gradle Kotlin DSL |
| API testing | REST Assured 5.x |
| Test frameworks | Spock 2.x, JUnit 5 |
| Application context / DI | Spring Boot 2.7.7 |
| Mock HTTP server | WireMock 2.35.1 |
| JSON mapping | Jackson, Jackson Kotlin module |
| Contract / structure validation | JSON Schema Validator |
| Logging | Kotlin Logging, Log4j2 |
| Reporting dependencies | Allure libraries |

## What Is Covered

### Weatherstack Current Weather API

The `WeatherApiSpec` Spock specification covers the Current Weather endpoint:

- Sends a `GET` request to `/current`.
- Supplies `access_key` and `query` as query parameters through `ProcessService`.
- Checks for HTTP `200 OK`.
- Validates the response against `currentWeatherJsonSchema.json`.
- Deserializes the response into `CurrentWeatherResponse`.
- Verifies the returned city name and request query.

### Supporting test

A JUnit 5 test verifies that timestamps representing the same instant with different UTC offsets are deserialized to equal `Instant` values.

### Reusable test infrastructure

- `ProcessService` encapsulates the Weatherstack request and response checks.
- `RestResponseProcessing` builds and executes REST Assured requests and validates responses.
- Kotlin DTOs model the Weatherstack response.
- Jackson is configured for Kotlin and Java time types.
- JSON Schema validation runs before response deserialization.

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
        ├── __files
        │   └── current-weather-sevastopol.json
        └── currentWeatherJsonSchema.json
```

## Prerequisites

- JDK 11
- Gradle (or a complete Gradle Wrapper)
- A Weatherstack account and API access key only when calling the real API
- Network access to Weatherstack only when calling the real API

## Configuration: real Weatherstack API key

The real API key is read by Spring Boot from the `WEATHERSTACK_API_KEY` environment variable. In `src/main/resources/application.yaml`, the property is configured as:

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

For a run configuration that calls the real Weatherstack service, add this entry to **Run/Debug Configurations → Environment variables**:

```text
WEATHERSTACK_API_KEY=your-real-weatherstack-api-key
```

The variable must be configured for the specific application or test run configuration that needs the real API.

### Optional local application configuration

`application.yaml` imports `application-local.yaml` from the project working directory:

```yaml
spring:
  config:
    import: optional:file:./application-local.yaml
```

This file can be used for local-only Spring configuration. For example:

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
- Do not print the key in logs or share screenshots containing it.
- If a real key was committed or exposed, revoke it in Weatherstack and create a replacement. Removing it from the latest commit does not remove it from Git history.

## Using WireMock stubs

WireMock replaces the external Weatherstack API in Spock integration tests. Each test instance gets its **own WireMock server on a dynamically allocated port**. This avoids sharing mappings and request history between tests and allows tests to run without consuming the Weatherstack API quota.

### 1. WireMock lifecycle in `AbstractSpringSpec`

All Spock integration specifications should extend `AbstractSpringSpec`.

The base class:

- Creates a new `WireMockServer` with `options().dynamicPort()` in `setup()`.
- Starts the server before each test.
- Stops that test's server in `cleanup()`.
- Supplies the test-only API key `test-api-key` through `@TestPropertySource`.

The server's URL is therefore not a fixed value. Obtain it from `wireMockServer.baseUrl()` in the test and pass it to `ProcessService`. The real `WEATHERSTACK_API_KEY` is not required for these WireMock tests.

### 2. Register a test-specific stub

Register each stub in the test that uses it. The current `WeatherApiSpec` adds a unique `X-Test-Id` header to the stub matcher and to the outgoing request:

```groovy
def testId = "weather-api-${UUID.randomUUID()}".toString()

wireMockServer.stubFor(get(urlPathEqualTo("/current"))
    .withHeader("X-Test-Id", equalTo(testId))
    .willReturn(aResponse()
        .withStatus(200)
        .withHeader("Content-Type", "application/json")
        .withBodyFile("current-weather-sevastopol.json"))
)

ValidatableResponse response = processService.getCityWeatherWithKey(
    city,
    Endpoints.CURRENT,
    wireMockServer.baseUrl() + "/",
    ["X-Test-Id": testId]
)
```

The `.toString()` call is intentional: Groovy string interpolation produces a `GString`, while the Kotlin method expects a Java `String`. Converting it explicitly prevents a `GStringImpl`/`String` `ClassCastException` when the value crosses the Groovy–Kotlin boundary.

The unique header makes the stub/request association explicit. Keep using a distinct test identifier when adding further test scenarios; do not reuse a test ID between concurrently executing tests.

`ProcessService.getCityWeatherWithKey()` accepts an optional base URI and additional headers. Production calls can continue using the defaults; the test supplies its own dynamic WireMock base URL and `X-Test-Id` header.

### 3. Store the response JSON fixture

`withBodyFile("current-weather-sevastopol.json")` expects the response fixture under:

```text
src/test/resources/__files/current-weather-sevastopol.json
```

Create the `__files` directory if it does not exist. The fixture must contain a valid Weatherstack-shaped response and satisfy `currentWeatherJsonSchema.json`. At minimum, the test expects:

- `location.name` to be `Sevastopol`;
- `request.query` to contain `Sevastopol`;
- the required fields in the JSON Schema to be present.

For example, the following is an illustrative fixture structure (the values are test data, not live weather information):

```json
{
  "request": {
    "type": "City",
    "query": "Sevastopol, Ukraine",
    "language": "en",
    "unit": "m"
  },
  "location": {
    "name": "Sevastopol",
    "country": "Ukraine",
    "region": "Sevastopol",
    "lat": "44.6000",
    "lon": "33.5",
    "timezone_id": "Europe/Simferopol",
    "localtime": "2026-01-01 12:00",
    "localtime_epoch": 1767268800,
    "utc_offset": "3.0"
  },
  "current": {
    "observation_time": "09:00 AM",
    "temperature": 10,
    "weather_code": 113,
    "weather_icons": ["https://example.com/weather.png"],
    "weather_descriptions": ["Sunny"],
    "wind_speed": 5,
    "wind_degree": 180,
    "wind_dir": "S",
    "pressure": 1015,
    "humidity": 50,
    "cloudcover": 0,
    "feelslike": 10,
    "uv_index": 3,
    "visibility": 10,
    "is_day": "yes"
  }
}
```

The fixture is not an API key store. Do not put a real credential in it. The test-only key is supplied by `AbstractSpringSpec`.

### 4. Add more scenarios

Other tests can register their own responses, for example:

- a successful response with a different fixture;
- a `400` or `401` response;
- an empty or malformed response;
- a delayed response to exercise timeout handling.

Keep each stub in the test that needs it, use a unique test identifier/header, and let `AbstractSpringSpec` manage that test's WireMock server lifecycle. Do not start, stop, or reset a shared server in individual test methods.

## Run the Tests

Run the full test suite using an installed Gradle version:

```bash
gradle test
```

The Gradle `test` task is configured with `useJUnitPlatform()`, which runs the JUnit 5 and Spock tests.

The supplied project archive includes `gradlew` and `gradlew.bat`, but does not include `gradle/wrapper/gradle-wrapper.jar` or `gradle/wrapper/gradle-wrapper.properties`. Therefore, the wrapper cannot be used from this archive as-is. After restoring the complete Gradle Wrapper files, the commands are:

Linux / macOS:

```bash
./gradlew test
```

Windows:

```bat
gradlew.bat test
```

**The WireMock-based `WeatherApiSpec` does not need a real Weatherstack key.** `AbstractSpringSpec` overrides the base URI and key for the test context, so the test calls the local WireMock server with `test-api-key`. Set `WEATHERSTACK_API_KEY` only when running the application or a test that is intended to call the real Weatherstack API.

## Notes and Current Scope

This repository is a focused API automation example for the Weatherstack Current Weather endpoint. The test suite should not be interpreted as broad coverage of all Weatherstack endpoints or all possible API scenarios.

Allure libraries are declared as dependencies, but a complete Allure reporting workflow is not demonstrated by the current test sources and build configuration.

## Author

**Andrey Shulga**

QA Automation Engineer | Kotlin | Java | REST Assured | API Testing

GitHub: [Andrey7Shulga](https://github.com/Andrey7Shulga)
