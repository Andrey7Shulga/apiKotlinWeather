package code.dto

class CurrentWeatherResponse {
    val current: Current? = null
    val request: Request? = null
    val location: Location? = null
}

class Current {
    val observationTime: String? = null
    val temperature: Int? = null
    val weatherCode: Int? = null
    val weatherIcons: List<String>? = null
    val weatherDescriptions: List<String>? = null
    val windSpeed: Int? = null
    val windDegree: Int? = null
    val windDir: String? = null
    val pressure: Int? = null
    val preCip: Int? = null
    val humidity: Int? = null
    val cloudCover: Int? = null
    val feelsLike: Int? = null
    val uvIndex: Int? = null
    val visibility: Int? = null
    val isDay: String? = null
}

class Request {
    val type: String? = null
    val query: String? = null
    val language: String? = null
    val unit: String? = null
}

class Location {
    val name: String? = null
    val country: String? = null
    val region: String? = null
    val lat: String? = null
    val lon: String? = null
    val timezoneId: String? = null
    val localtime: String? = null
    val localtimeEpoch: Long? = null
    val utcOffset: String? = null
}