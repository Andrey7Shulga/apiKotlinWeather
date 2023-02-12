package code.util.restAssured

import code.util.restAssured.RestAssuredSpecifications.baseResponseSpec
import io.restassured.RestAssured
import io.restassured.http.ContentType
import io.restassured.http.Headers
import io.restassured.http.Method
import io.restassured.response.ExtractableResponse
import io.restassured.response.Response
import io.restassured.response.ValidatableResponse
import io.restassured.specification.RequestSpecification
import org.springframework.stereotype.Component

@Component
class RestResponseProcessing {

    fun `check response`(response: ValidatableResponse, statusCode: Int): ExtractableResponse<Response> =
        response
            .spec(baseResponseSpec())
            .assertThat()
            .statusCode(statusCode)
            .and()
            .extract()

    fun <T> `check and convert response to a specific type`(
        response: ValidatableResponse,
        statusCode: Int,
        clazz: Class<T>
    ): T =
        `check response`(response, statusCode)
            .`as`(clazz)

    fun <T> `check and convert response to a list of specific type`(
        response: ValidatableResponse,
        statusCode: Int,
        clazz: Class<T>
    ): List<T> =
        `check response`(response, statusCode)
            .jsonPath()
            .getList("", clazz)

    fun `create a request`(
        method: Method,
        requestSpecification: RequestSpecification,
        contentType: ContentType?,
        headers: Headers?,
        body: Any?,
        params: Map<String, Any?>?,
        queryParams: Map<String, Any?>?,
        baseUrl: String,
        endpoint: String,
        vararg pathParams: Any?
    ): ValidatableResponse {
        val actualUrl = baseUrl.plus(endpoint)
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