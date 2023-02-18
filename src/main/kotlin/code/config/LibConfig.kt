package code.config

import code.service.ProcessService
import code.util.restAssured.RestResponseProcessing
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.ComponentScan
import org.springframework.context.annotation.Configuration
import org.springframework.scheduling.annotation.EnableAsync

@Configuration
@ComponentScan(
    basePackages = [
        "code"
    ]
)
@EnableConfigurationProperties(ApiProperties::class)
@EnableAsync
class LibConfig(
    private val properties: ApiProperties,
    private val restResponseProcessing: RestResponseProcessing
) {
    @Bean
    fun processService() = ProcessService(properties, restResponseProcessing)
}