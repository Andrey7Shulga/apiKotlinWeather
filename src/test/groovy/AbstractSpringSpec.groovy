import code.config.LibConfig
import code.config.TestConfig
import com.github.tomakehurst.wiremock.WireMockServer
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.TestPropertySource
import spock.lang.Specification

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options

@SpringBootTest(classes = [
    LibConfig.class,
    TestConfig.class
])
@TestPropertySource(properties = ["project.api.key=test-api-key"])
abstract class AbstractSpringSpec extends Specification {

    protected WireMockServer wireMockServer

    def setup() {
        wireMockServer = new WireMockServer(options().dynamicPort())
        wireMockServer.start()
        println "WireMock started: ${wireMockServer.port()}"
    }

    def cleanup() {
        println "An Attemp to stop WireMock: ${wireMockServer?.port()}"
        wireMockServer?.stop()
        println "WireMock stopped"
    }
}