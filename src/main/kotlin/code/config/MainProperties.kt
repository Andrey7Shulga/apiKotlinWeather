package code.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "project.api")
class ApiProperties {
    lateinit var baseUri: String
    lateinit var appHeaderJson: String
    lateinit var key: String
}