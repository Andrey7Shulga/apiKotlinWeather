package code.util

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.module.kotlin.jsonMapper
import com.fasterxml.jackson.module.kotlin.kotlinModule
import com.fasterxml.jackson.module.kotlin.addDeserializer
import com.fasterxml.jackson.databind.module.SimpleModule
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import java.time.Instant
import java.util.*

val jsonObjectMapper = jsonMapper {
    addModules(kotlinModule(), JavaTimeModule(), instantSerializerModule())
    defaultTimeZone(TimeZone.getTimeZone("UTC"))
    disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
    serializationInclusion(JsonInclude.Include.NON_NULL)
    enable(JsonGenerator.Feature.WRITE_BIGDECIMAL_AS_PLAIN)
    enable(DeserializationFeature.USE_BIG_INTEGER_FOR_INTS)
    enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
}

private fun instantSerializerModule(): SimpleModule {
    val simpleModule = SimpleModule("AnyTimeZoneInstant")
    simpleModule.addDeserializer(Instant::class, InstantDeserializer())
    return simpleModule
}