package code.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL
import com.fasterxml.jackson.annotation.JsonProperty

class CurrentWeatherResponse {
    val current: Current? = null
    val request: Request? = null
    val location: Location? = null
}

@JsonInclude(NON_NULL)
class Current {
    @JsonProperty("observation_time")
    val observationTime: String? = null
    val temperature: Int? = null
    @JsonProperty("weather_code")
    val weatherCode: Int? = null
    @JsonProperty("weather_icons")
    val weatherIcons: List<String>? = null
    @JsonProperty("weather_descriptions")
    val weatherDescriptions: List<String>? = null
    @JsonProperty("wind_speed")
    val windSpeed: Int? = null
    @JsonProperty("wind_degree")
    val windDegree: Int? = null
    @JsonProperty("wind_dir")
    val windDir: String? = null
    val pressure: Int? = null
    @JsonProperty("precip")
    val preCip: Int? = null
    val humidity: Int? = null
    @JsonProperty("cloudcover")
    val cloudCover: Int? = null
    @JsonProperty("feelslike")
    val feelsLike: Int? = null
    @JsonProperty("uv_index")
    val uvIndex: Int? = null
    val visibility: Int? = null
    @JsonProperty("is_day")
    val isDay: String? = null
}

@JsonInclude(NON_NULL)
class Request {
    val type: String? = null
    val query: String? = null
    val language: String? = null
    val unit: String? = null
}

@JsonInclude(NON_NULL)
class Location {
    val name: String? = null
    val country: String? = null
    val region: String? = null
    val lat: String? = null
    val lon: String? = null
    @JsonProperty("timezone_id")
    val timezoneId: String? = null
    val localtime: String? = null
    @JsonProperty("localtime_epoch")
    val localtimeEpoch: Long? = null
    @JsonProperty("utc_offset")
    val utcOffset: String? = null
}