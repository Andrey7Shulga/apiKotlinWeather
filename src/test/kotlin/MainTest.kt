import code.util.jsonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.Instant

class WeatherApplicationTests {

    @Test
    fun `date time format test`() {
        val timeObjectOne = jsonObjectMapper.readValue<Instant>(""""2019-02-02T06:30:20.007+03:00"""")
        val timeObjectOTwo = jsonObjectMapper.readValue<Instant>(""""2019-02-02T03:30:20.007Z"""")
        assertEquals(timeObjectOne, timeObjectOTwo)
    }
}