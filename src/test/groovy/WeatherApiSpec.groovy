import code.service.Endpoints
import code.service.ProcessService
import io.restassured.response.ValidatableResponse
import org.springframework.beans.factory.annotation.Autowired
import spock.lang.Retry

import static com.github.tomakehurst.wiremock.client.WireMock.*

@Retry
class WeatherApiSpec extends AbstractSpringSpec {

    @Autowired
    private ProcessService processService

    def "A user is capable of getting #city's weather info"() {
        given: "A test-specific WireMock stub identified by a unique header"
        def testId = UUID.randomUUID().toString()
        wireMockServer.stubFor(get(urlPathEqualTo("/current"))
            .withHeader("X-Test-Id", equalTo(testId))
            .willReturn(aResponse()
                .withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBodyFile("current-weather-sevastopol.json"))
        )

        when: "A #city weather info is received from this test's WireMock server"
        ValidatableResponse response = processService.getCityWeatherWithKey(
            city,
            Endpoints.CURRENT,
            wireMockServer.baseUrl() + "/",
            ["X-Test-Id": testId]
        )

        then: "Checking: status code = 200, json schema is matched"
        def cityWeatherInfo = processService.checkResponse200(response)

        and: "Response validating"
        processService.assertCity(cityWeatherInfo, city)

        where:
        city = "Sevastopol"
    }
}