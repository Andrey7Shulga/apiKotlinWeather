
package code.service

import code.config.ApiProperties
import code.dto.CurrentWeatherResponse
import code.util.restAssured.RestAssuredSpecifications.baseRequestSpec
import code.util.restAssured.RestResponseProcessing
import io.restassured.http.ContentType
import io.restassured.http.Header
import io.restassured.http.Headers
import io.restassured.http.Method
import io.restassured.response.ValidatableResponse
import mu.KotlinLogging
import org.apache.http.HttpStatus
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.assertAll
import org.springframework.stereotype.Service

private val logger = KotlinLogging.logger {}

object Endpoints {
    const val CURRENT = "current"
}

object MapKeys {
    const val ACCESS_KEY = "access_key"
    const val QUERY = "query"
}

object FilePath {
    const val CURRENT_WEATHER = "currentWeatherJsonSchema.json"
}

@Service
class ProcessService(
    private val properties: ApiProperties,
    private val restResponseProcessing: RestResponseProcessing
) {

    private fun getRequestWithQueryParams(
        endpoint: String,
        queryParams: Map<String, Any>,
        baseUrl: String,
        additionalHeaders: Map<String, String>
    ): ValidatableResponse {
        val acceptHeader = Header("accept", properties.appHeaderJson)
        val headers = Headers(
            (listOf(acceptHeader) + additionalHeaders.map { (name, value) -> Header(name, value) })
                .toMutableList()
        )
        logger.debug { "Headers: $headers" }
        logger.debug { "Base url: $baseUrl" }

        return restResponseProcessing.createBaseRequest(
            method = Method.GET,
            requestSpecification = baseRequestSpec(),
            contentType = ContentType.JSON,
            headers = headers,
            body = null,
            params = null,
            queryParams = queryParams,
            baseUrl = baseUrl,
            endpoint = endpoint
        )
    }

    @JvmOverloads
    fun getCityWeatherWithKey(
        city: String,
        endpoint: String,
        baseUri: String = properties.baseUri,
        additionalHeaders: Map<String, String> = emptyMap()
    ): ValidatableResponse {
        val key = properties.key
        require(key.isNotBlank()) {
            "Weatherstack API key is not configured. Set the WEATHERSTACK_API_KEY environment variable."
        }

        val query = mapOf(MapKeys.ACCESS_KEY to key, MapKeys.QUERY to city)
        logger.info { "City: $city" }
        logger.info { "Endpoint: $endpoint" }
        return getRequestWithQueryParams(endpoint, query, baseUri, additionalHeaders)
    }

    fun checkResponse200(response: ValidatableResponse) =
        restResponseProcessing.checkAndConvertResponseToSpecificType(
            response,
            HttpStatus.SC_OK,
            FilePath.CURRENT_WEATHER,
            CurrentWeatherResponse::class.java
        )

    fun CurrentWeatherResponse.assertCity(city: String) =
        assertAll(
            { assertEquals(city, location?.name, "Invalid city name") },
            { assertEquals(true, request?.query?.contains(city), "Invalid request query") }
        )
}