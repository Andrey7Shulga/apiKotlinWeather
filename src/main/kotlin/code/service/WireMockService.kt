package code.service

import code.service.Endpoints.CURRENT
import code.service.MockHeader.TEST_HEADER
import com.github.tomakehurst.wiremock.WireMockServer
import com.github.tomakehurst.wiremock.client.WireMock.get
import com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo
import com.github.tomakehurst.wiremock.client.WireMock.equalTo
import com.github.tomakehurst.wiremock.client.WireMock.aResponse
import com.github.tomakehurst.wiremock.stubbing.StubMapping
import io.restassured.http.Header
import org.springframework.stereotype.Service
import java.util.UUID

object MockHeader {
    const val TEST_HEADER = "X-Test-Id"
}

@Service
class WireMockService {

    fun getValidWeatherStub(
        wireMockServer: WireMockServer,
        header: Header
    ): StubMapping? {
        return wireMockServer.stubFor(
            get(urlPathEqualTo(CURRENT))
                .withHeader(header.name, equalTo(header.value))
                .willReturn(
                    aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile("current-weather-sevastopol.json")
                )
        )
    }

    fun getMockHeader() = Header(TEST_HEADER, UUID.randomUUID().toString())
}