package code.util.restAssured

import io.qameta.allure.Allure
import io.restassured.filter.Filter
import io.restassured.filter.FilterContext
import io.restassured.response.Response
import io.restassured.specification.FilterableRequestSpecification
import io.restassured.specification.FilterableResponseSpecification

class AllureRestAssuredFilter : Filter {

    override fun filter(
        request: FilterableRequestSpecification,
        responseSpecification: FilterableResponseSpecification,
        context: FilterContext
    ): Response {

        val safeUrl = request.uri.replace(
            Regex("([?&]access_key=)[^&]*", RegexOption.IGNORE_CASE),
            "$1***"
        )

        val requestDetails = """
            Method: ${request.method}
            URL: $safeUrl
            Headers: ${request.headers}
            Body: ${request.getBody<Any>() ?: "(empty)"}
        """.trimIndent()

        Allure.addAttachment(
            "HTTP Request",
            "text/plain",
            requestDetails,
            ".txt"
        )

        val response = context.next(request, responseSpecification)

        val responseDetails = """
            Status: ${response.statusCode}
            Headers: ${response.headers}
            Body:
            ${response.body.asString()}
        """.trimIndent()

        Allure.addAttachment(
            "HTTP Response",
            "text/plain",
            responseDetails,
            ".txt"
        )

        return response
    }
}