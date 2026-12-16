package code.service

import code.dto.CurrentWeatherResponse
import code.service.Endpoints.CURRENT
import code.service.MockHeader.TEST_HEADER
import code.util.getValidCityWeatherResponse
import code.util.jsonObjectMapper
import com.github.tomakehurst.wiremock.WireMockServer
import com.github.tomakehurst.wiremock.client.MappingBuilder
import com.github.tomakehurst.wiremock.client.ResponseDefinitionBuilder
import com.github.tomakehurst.wiremock.client.WireMock.get
import com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo
import com.github.tomakehurst.wiremock.client.WireMock.equalTo
import com.github.tomakehurst.wiremock.client.WireMock.aResponse
import com.github.tomakehurst.wiremock.stubbing.StubMapping
import io.restassured.http.Header
import java.util.UUID

object MockHeader {
    const val TEST_HEADER = "X-Test-Id"
}

class WireMockService {

    fun getValidWeatherStub(
        wireMockServer: WireMockServer,
        header: Header,
        city: String,
        status: Int
    ): StubMapping =
        wireMockServer.stubFor(
            weatherMappingBuilder(header, CURRENT)
                .willReturn(
                    weatherResponseBuilder(status)
                        .withBody(
                            jsonObjectMapper.writeValueAsString(getValidCityWeatherResponse(city))
                        )
                )
        )

    fun getMockHeader() = Header(TEST_HEADER, UUID.randomUUID().toString())

    private fun weatherMappingBuilder(uniqueHeader: Header, urlPath: String): MappingBuilder =
        get(urlPathEqualTo(urlPath))
            .withHeader(uniqueHeader.name, equalTo(uniqueHeader.value))

    private fun weatherResponseBuilder(status: Int): ResponseDefinitionBuilder =
        aResponse()
            .withStatus(status)
            .withHeader("Content-Type", "application/json")

}