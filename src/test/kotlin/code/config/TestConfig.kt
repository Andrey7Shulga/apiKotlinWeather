package code.config

import code.service.WireMockService
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean

@TestConfiguration
class TestConfig {

    @Bean
    fun wireMockService() = WireMockService()
}