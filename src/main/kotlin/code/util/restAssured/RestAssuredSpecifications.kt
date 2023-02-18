package code.util.restAssured

import io.restassured.builder.RequestSpecBuilder
import io.restassured.builder.ResponseSpecBuilder
import io.restassured.filter.log.LogDetail
import io.restassured.filter.log.RequestLoggingFilter
import io.restassured.filter.log.ResponseLoggingFilter
import io.restassured.specification.RequestSpecification
import io.restassured.specification.ResponseSpecification

object RestAssuredSpecifications {
    @JvmStatic
    fun baseRequestSpec(): RequestSpecification =
        RequestSpecBuilder()
            .setRelaxedHTTPSValidation()
            .addFilter(ResponseLoggingFilter())
            .addFilter(RequestLoggingFilter())
            .build()

    @JvmStatic
    fun baseResponseSpec(): ResponseSpecification =
        ResponseSpecBuilder()
            .log(LogDetail.STATUS)
            .build()
}