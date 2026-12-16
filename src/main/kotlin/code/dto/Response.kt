package code.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL
import com.fasterxml.jackson.annotation.JsonProperty
import java.time.LocalDateTime
import java.time.ZoneOffset

data class CurrentWeatherResponse (
    val current: Current? = Current(),
    val request: Request? = Request(),
    val location: Location? = Location()
)

@JsonInclude(NON_NULL)
data class Current (
    @field:JsonProperty("observation_time")
    val observationTime: String? = "09:00 AM",
    val temperature: Int? = 8,

    @field:JsonProperty("weather_code")
    val weatherCode: Int? = 113,

    @field:JsonProperty("weather_icons")
    val weatherIcons: List<String>? = listOf("https://example.com/weather.png"),

    @field:JsonProperty("weather_descriptions")
    val weatherDescriptions: List<String>? = listOf("Clear"),

    @field:JsonProperty("wind_speed")
    val windSpeed: Int? = 10,

    @field:JsonProperty("wind_degree")
    val windDegree: Int? = 100,

    @field:JsonProperty("wind_dir")
    val windDir: String? = "S",
    val pressure: Int? = 1015,

    @field:JsonProperty("precip")
    val preCip: Int? = 0,
    val humidity: Int? = 65,

    @field:JsonProperty("cloudcover")
    val cloudCover: Int? = 0,

    @field:JsonProperty("feelslike")
    val feelsLike: Int? = 7,

    @field:JsonProperty("uv_index")
    val uvIndex: Int? = 2,
    val visibility: Int? = 10,

    @field:JsonProperty("is_day")
    val isDay: String? = "yes"
)

@JsonInclude(NON_NULL)
data class Request(
    val type: String? = "City",
    var query: String? = "Berlin",
    val language: String? = "en",
    val unit: String? = "m",
)

@JsonInclude(NON_NULL)
data class Location (
    var name: String? = "Berlin",
    val country: String? = "Germany",
    val region: String? = "Berlin",
    val lat: String? = "44.6167",
    val lon: String? = "33.5254",
    @field:JsonProperty("timezone_id")
    val timezoneId: String? = "Europe/Berlin",
    val localtime: String? = LocalDateTime.now().toString(),

    @field:JsonProperty("localtime_epoch")
    val localtimeEpoch: Long? = LocalDateTime.now().toEpochSecond(ZoneOffset.UTC),

    @field:JsonProperty("utc_offset")
    val utcOffset: String? = "+3"
)