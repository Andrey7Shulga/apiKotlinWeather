import code.service.Endpoints
import code.service.ProcessService
import code.service.WireMockService
import io.restassured.http.Header
import io.restassured.response.ValidatableResponse
import org.springframework.beans.factory.annotation.Autowired
import spock.lang.Retry

@Retry(mode = Retry.Mode.SETUP_FEATURE_CLEANUP)
class WeatherApiSpec extends AbstractSpringSpec {

    @Autowired
    private ProcessService processService

    @Autowired
    private WireMockService wireMockService

    private Header header

    def setup() {
        header = wireMockService.getMockHeader()
    }

    def "A user is capable of getting #city's weather info"() {
        given: "A test-specific WireMock stub identified by a unique header"
        wireMockService.getValidWeatherStub(wireMockServer, header, city, 200)

        when: "A #city weather info is received from this test's WireMock server"
        ValidatableResponse response = processService.getCityWeatherWithKey(
            city,
            Endpoints.CURRENT,
            wireMockServer.baseUrl(),
            header
        )

        then: "Checking: status code = 200, json schema is matched"
        def cityWeatherInfo = processService.checkResponse200(response)

        and: "Response validating"
        processService.assertCity(cityWeatherInfo, city)

        where:
        city << ["Berlin", "London", "Madrid", "Oslo"]
    }
}