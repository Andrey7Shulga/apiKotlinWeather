import code.config.LibConfig
import org.spockframework.spring.EnableSharedInjection
import org.springframework.boot.test.context.SpringBootTest
import spock.lang.Shared
import spock.lang.Specification

@EnableSharedInjection
@SpringBootTest(classes = [
        LibConfig.class
])
class AbstractSpringSpec extends Specification {

    @Shared Closure cleanupClosure
    @Shared boolean done = false

    def setup() {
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
        //override this method if Spring Beans are needed in setupSpec()
    }

    def cleanupSpecWithSpring() {
        //override this method if Spring Beans are needed in cleanupSpec()
    }
}
