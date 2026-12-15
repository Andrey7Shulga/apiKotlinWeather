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

    def "Authorized user is capable of getting #city's weather info"() {
        given: "Weatherstack API returns weather data for the city"
        wireMockServer.stubFor(get(urlPathEqualTo("/current"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile("current-weather-sevastopol.json"))
        )

        when: "A #city weather info is received"
            ValidatableResponse response =
                processService.getCityWeatherWithKey(city, Endpoints.CURRENT)

        then: "Checking: status code = 200, json schema is matched"
            def cityWeatherInfo = processService.checkResponse200(response)

        and: "Response validating"
            processService.assertCity(cityWeatherInfo, city)

        where:
        city         | _
        "Sevastopol" | _
    }
}
