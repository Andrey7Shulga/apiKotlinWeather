package code.util

import code.dto.CurrentWeatherResponse

fun getValidCityWeatherResponse(city: String) =
    CurrentWeatherResponse().apply {
        location?.name = city
        request?.query = city
    }

fun getStringWithNumbers(length: Int, toBigInteger: Boolean): String {
    assert(length > 0) { "Length must be positive. Current length: $length" }
    return mutableListOf<Char>().run {
        val charList = "0123456789".toList()
        val charListWithNoZero = charList.asSequence().filter { it != '0' }.toList()
        when {
            toBigInteger -> {
                when {
                    length == 1 -> this.add(0, charList.random())
                    else -> {
                        this.add(0, charListWithNoZero.random())
                        for (i in 1 until length) {
                            this.add(i, charList.random())
                        }
                    }
                }
            }

            else -> {
                for (i in 0 until length) {
                    this.add(i, charList.random())
                }
            }
        }
        this.joinToString("")
    }
}