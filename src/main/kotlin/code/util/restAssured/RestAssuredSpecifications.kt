package code.util.restAssured

import io.restassured.RestAssured
import io.restassured.builder.RequestSpecBuilder
import io.restassured.builder.ResponseSpecBuilder
import io.restassured.config.DecoderConfig.decoderConfig
import io.restassured.config.EncoderConfig.encoderConfig
import io.restassured.config.LogConfig.logConfig
import io.restassured.filter.log.LogDetail
import io.restassured.filter.log.RequestLoggingFilter
import io.restassured.filter.log.ResponseLoggingFilter
import io.restassured.http.ContentType
import io.restassured.specification.RequestSpecification
import io.restassured.specification.ResponseSpecification


private val restConfig = RestAssured.config()
    .encoderConfig(
        encoderConfig().defaultContentCharset("UTF-8")
    ).decoderConfig(
        decoderConfig().defaultContentCharset("UTF-8")
    ).logConfig(
        logConfig().enableLoggingOfRequestAndResponseIfValidationFails()
    )

object RestAssuredSpecifications {
    @JvmStatic
    fun baseRequestSpec(): RequestSpecification =
        RequestSpecBuilder()
            .setRelaxedHTTPSValidation()
            .setContentType(ContentType.ANY)
            .addFilter(ResponseLoggingFilter())
            .addFilter(RequestLoggingFilter())
            .addFilter(AllureRestAssuredFilter())
            .setConfig(restConfig)
            .build()

    @JvmStatic
    fun baseResponseSpec(): ResponseSpecification =
        ResponseSpecBuilder()
            .log(LogDetail.ALL)
            .build()
}