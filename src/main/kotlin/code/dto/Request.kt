package code.dto

import com.fasterxml.jackson.annotation.JsonInclude

@JsonInclude(JsonInclude.Include.NON_NULL)
data class City(
    val name: String? = null,
    val country: String? = null,
    val lat: String? = null,
    val lon: String? = null,
    val temperature: String? = null,
    val windSpeed: String? = null,
    val pressure: String? = null
)