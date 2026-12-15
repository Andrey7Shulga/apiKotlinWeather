import code.config.LibConfig
import com.github.tomakehurst.wiremock.WireMockServer
import org.spockframework.spring.EnableSharedInjection
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.TestPropertySource
import spock.lang.Shared
import spock.lang.Specification

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options

@EnableSharedInjection
@SpringBootTest(classes = [
        LibConfig.class
])
@TestPropertySource(properties = [
        "project.api.base-uri=http://localhost:8089/",
        "project.api.key=test-api-key"
])
abstract class AbstractSpringSpec extends Specification {

    static final WireMockServer wireMockServer =
            new WireMockServer(options().port(8089))

    static {
        wireMockServer.start()

        Runtime.getRuntime().addShutdownHook(
                new Thread({ wireMockServer.stop() } as Runnable)
        )
    }

    @Shared
    Closure cleanupClosure

    @Shared
    boolean done = false

    def setup() {
        wireMockServer.resetAll()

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
}