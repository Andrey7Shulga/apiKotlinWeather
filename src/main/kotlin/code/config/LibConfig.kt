package code.config

import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.ComponentScan
import org.springframework.context.annotation.Configuration

@Configuration
@ComponentScan(basePackages = ["src.main.kotlin.code"])
@EnableConfigurationProperties()

class LibConfig {
//    @Bean
//    @Qualifier("restAssuredSpecification")
//    fun restAssuredSpecification() =
}