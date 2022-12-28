package code.service
import code.config.ApiProperties
import mu.KotlinLogging
import io.restassured.builder.RequestSpecBuilder
import io.restassured.filter.log.RequestLoggingFilter
import io.restassured.filter.log.ResponseLoggingFilter
import io.restassured.http.ContentType
import io.restassured.specification.RequestSpecification
import org.springframework.stereotype.Component

@Component
class RequestSpecification(
    private val properties: ApiProperties
) {
    private val logger = KotlinLogging.logger {}

    fun baseRequestSpecJson() : RequestSpecification {
        val uri = properties.baseUri
        val header = properties.appHeaderJson
        logger.debug { "Base URI: $uri" }
        logger.debug { "Accepted header: $header" }
        return RequestSpecBuilder()
            .setRelaxedHTTPSValidation()
            .setContentType(ContentType.JSON)
            .setBaseUri(uri)
            .addHeader("accept", header)
            .addFilter(ResponseLoggingFilter())
            .addFilter(RequestLoggingFilter())
            .build()
    }
}