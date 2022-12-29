package code.service

import code.config.ApiProperties
import code.util.restAssured.RestAssuredSpecifications
import code.util.restAssured.RestResponseProcessing
import io.restassured.http.ContentType
import io.restassured.http.Header
import io.restassured.http.Headers
import io.restassured.http.Method
import io.restassured.response.ValidatableResponse
import mu.KotlinLogging
import org.springframework.stereotype.Service

private val logger = KotlinLogging.logger {}

object Endpoints {
    const val CURRENT = "current"
}

object MapKeys {
    const val ACCESS_KEY = "access_key"
    const val QUERY = "query"
}

@Service
class ProcessService(
    private val properties: ApiProperties,
    private val restAssuredSpecifications: RestAssuredSpecifications,
    private val restResponseProcessing: RestResponseProcessing
) {

    private fun getRequestWithQueryParams(endpoint: String, queryParams: Map<String, Any>): ValidatableResponse {
        val header = Header("accept", properties.appHeaderJson)
        val baseUrl = properties.baseUri
        logger.info { "Header: $header" }
        logger.info { "Base url: $baseUrl" }

        return restResponseProcessing.`create a request`(
            Method.GET,
            restAssuredSpecifications.baseRequestSpec(),
            ContentType.JSON,
            Headers(mutableListOf(header)),
            null,
            null,
            queryParams,
            baseUrl,
            endpoint
        )
    }

    fun getWeatherForACityWithKey(city: String, endpoint: String): ValidatableResponse {
        val key = properties.key
        val query: Map<String, Any> = mapOf(MapKeys.ACCESS_KEY to key, MapKeys.QUERY to city)
        logger.info { "Access key: $key" }
        logger.info { "City: $city" }
        logger.info { "Endpoint: $endpoint" }
        return getRequestWithQueryParams(endpoint, query)
    }
}

