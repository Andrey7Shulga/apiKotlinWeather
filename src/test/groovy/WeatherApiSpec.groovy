import code.dto.CurrentWeatherResponse
import code.service.Endpoints
import code.service.FilePath
import code.service.ProcessService
import code.util.restAssured.RestResponseProcessing
import io.restassured.response.ValidatableResponse
import org.apache.http.HttpStatus
import org.springframework.beans.factory.annotation.Autowired
import spock.lang.Retry

@Retry
class WeatherApiSpec extends AbstractSpringSpec {

    @Autowired
    private ProcessService processService
    @Autowired
    private RestResponseProcessing restResponseProcessing

    def "Authorized user is capable of getting #city's weather info"() {
        when: "A #city weather info is received"
        ValidatableResponse response = processService.getWeatherForACityWithKey(city, Endpoints.CURRENT)
        then: "Checking: status code = 200, json schema is matched"
            def cityWeatherInfo = restResponseProcessing.checkAndConvertResponseToSpecificType(
                    response,
                    HttpStatus.SC_OK,
                    FilePath.CURRENT_WEATHER,
                    CurrentWeatherResponse.class
            )
        and: "Response validating"
            verifyAll(cityWeatherInfo) {
                assert it.location.name == city
                assert it.request.query.contains(city)
            }

        where:
            city         | _
            "Sevastopol" | _

    }
}
