package code.util.restAssured

import code.util.restAssured.RestAssuredSpecifications.baseResponseSpec
import io.restassured.RestAssured
import io.restassured.http.ContentType
import io.restassured.http.Headers
import io.restassured.http.Method
import io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath
import io.restassured.response.ValidatableResponse
import io.restassured.specification.RequestSpecification
import org.springframework.stereotype.Component
import java.io.FileNotFoundException

@Component
class RestResponseProcessing {

    private fun checkResponse(
        response: ValidatableResponse,
        statusCode: Int
    ): ValidatableResponse =
        response
            .spec(baseResponseSpec())
            .assertThat()
            .statusCode(statusCode)

    private fun checkResponseAndJsonSchema(
        response: ValidatableResponse,
        statusCode: Int,
        jsonSchemaPath: String
    ): ValidatableResponse =
        try {
            checkResponse(response, statusCode)
                .and()
                .body(matchesJsonSchemaInClasspath(jsonSchemaPath))
        } catch (e: Exception) {
            throw FileNotFoundException("File is not found on path: $jsonSchemaPath \n${e.message}")
        }

    private fun <T> checkAndConvertResponseToSpecificType(
        response: ValidatableResponse,
        statusCode: Int,
        clazz: Class<T>
    ): T =
        try {
            checkResponse(response, statusCode)
                .and()
                .extract()
                .`as`(clazz)
        } catch (e: Exception) {
            throw ClassCastException("Failed to cast a response to class: $clazz \n${e.message}")
        }

    fun <T> checkAndConvertResponseToSpecificType(
        response: ValidatableResponse,
        statusCode: Int,
        jsonSchemaPath: String,
        clazz: Class<T>
    ): T =
        checkAndConvertResponseToSpecificType(
            checkResponseAndJsonSchema(response, statusCode, jsonSchemaPath),
            statusCode,
            clazz
        )

    fun <T> CheckAndConvertResponseToSpecificTypeList(
        response: ValidatableResponse,
        statusCode: Int,
        clazz: Class<T>
    ): List<T> =
        checkResponse(response, statusCode)
            .and()
            .extract()
            .jsonPath()
            .getList("", clazz)

    fun createBaseRequest(
        method: Method,
        requestSpecification: RequestSpecification,
        contentType: ContentType?,
        headers: Headers?,
        body: Any?,
        params: Map<String, Any?>?,
        queryParams: Map<String, Any?>?,
        baseUrl: String,
        endpoint: String?,
        vararg pathParams: Any?
    ): ValidatableResponse {
        val actualUrl: String = when (endpoint) {
            null -> baseUrl
            else -> baseUrl.plus(endpoint)
        }
        val request = RestAssured
            .given()
            .spec(requestSpecification)

        if (contentType != null) {
            request.contentType(contentType)
        }
        if (headers?.exist() == true) {
            request.headers(headers)
        }
        if (body != null) {
            request.body(body)
        }
        if (params != null) {
            request.params(params)
        }
        if (queryParams != null) {
            request.queryParams(queryParams)
        }

        return when {
            pathParams.isNotEmpty() -> {
                request
                    .`when`()
                    .request(method, actualUrl, *pathParams)
                    .then()
            }
            else -> {
                request
                    .`when`()
                    .request(method, actualUrl)
                    .then()
            }
        }
    }
}