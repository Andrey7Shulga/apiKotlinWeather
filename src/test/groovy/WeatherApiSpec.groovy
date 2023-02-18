import code.service.Endpoints
import code.service.ProcessService
import code.util.restAssured.RestResponseProcessing
import org.apache.http.HttpStatus
import org.springframework.beans.factory.annotation.Autowired
import spock.lang.Retry
import spock.lang.Specification

//@Retry
class WeatherApiSpec extends AbstractSpringSpec {

    @Autowired
    private ProcessService processService
    @Autowired
    private RestResponseProcessing restResponseProcessing

    def "Authorized user is capable of getting weather info of #city"() {
        when: "A #city weather info is received"
            def response = processService.getWeatherForACityWithKey("Sevastopol", Endpoints.CURRENT)
        then: "Checking: status code = 200"
            restResponseProcessing.checkResponse(response, HttpStatus.SC_OK)

        where:
            city         | _
            "Sevastopol" | _

    }
}
