import code.config.LibConfig
import code.config.TestConfig
import com.github.tomakehurst.wiremock.WireMockServer
import org.spockframework.spring.EnableSharedInjection
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.TestPropertySource
import spock.lang.Shared
import spock.lang.Specification

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options

@EnableSharedInjection
@SpringBootTest(classes = [
    LibConfig.class,
    TestConfig.class
])
@TestPropertySource(properties = ["project.api.key=test-api-key"])
abstract class AbstractSpringSpec extends Specification {

    // A fresh server and dynamic port belong to each Spock test instance.
    protected WireMockServer wireMockServer

    @Shared
    Closure cleanupClosure

    @Shared
    boolean done = false

    def setup() {
        wireMockServer = new WireMockServer(options().dynamicPort())
        wireMockServer.start()

        if (!done) {
            setupSpecWithSpring()
            done = true
        }

        cleanupClosure = this.&cleanupSpecWithSpring()
    }

    def cleanupSpec() {
        cleanupClosure?.run()
    }

    def setupSpecWithSpring() {
        // Override when Spring Beans or test stubs are needed.
    }

    def cleanupSpecWithSpring() {
        // Override when test-specific cleanup is needed.
    }

    def cleanup() {
        wireMockServer?.stop()
    }
}