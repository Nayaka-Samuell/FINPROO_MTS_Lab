package com.karflex.app.data.vehicle

import com.karflex.app.data.model.Vehicle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VehicleJsonParserTest {
    private fun item(
        id: String = "3",
        price: String = "350000",
        image: String = "\"https://example.com/avanza.jpg\"",
        modelName: String = "\"Toyota Avanza\"",
        type: String = "\"Car\"",
    ) = """
        {"id": $id, "model_name": $modelName, "type": $type, "brand": "Toyota",
         "price_per_day": $price, "transmission": "Manual", "image_url": $image,
         "description": "A family MPV with 7-passenger capacity, suitable for long trips."}
        """

    private fun parse(vararg items: String) = VehicleJsonParser.parse(items.joinToString(prefix = "[", postfix = "]"))

    @Test
    fun `parses a valid item with the case's field names`() {
        assertEquals(
            listOf(
                Vehicle(
                    id = 3,
                    modelName = "Toyota Avanza",
                    type = "Car",
                    brand = "Toyota",
                    pricePerDay = 350_000,
                    transmission = "Manual",
                    image = "https://example.com/avanza.jpg",
                    description = "A family MPV with 7-passenger capacity, suitable for long trips.",
                ),
            ),
            parse(item()),
        )
    }

    @Test
    fun `invalid items are skipped, valid ones kept`() {
        val result =
            parse(
                item(id = "1"),
                item(id = "0"),
                item(id = "-5"),
                item(id = "\"7\""),
                item(id = "2.5"),
                item(id = "8", price = "-1"),
                item(id = "9", price = "\"350000\""),
                item(id = "10", image = "\"http://example.com/a.jpg\""),
                item(id = "11", image = "\"javascript:alert(1)\""),
                item(id = "12", image = "\"https://\""),
                item(id = "13", modelName = "\"   \""),
                item(id = "14", type = "null"),
                item(id = "15", price = "0"),
            )
        assertEquals(listOf(1L, 15L), result.map { it.id })
    }

    @Test
    fun `missing fields make the item invalid`() {
        assertTrue(VehicleJsonParser.parse("""[{"id": 1, "model_name": "Brio"}]""").isEmpty())
    }

    @Test
    fun `text is trimmed`() {
        assertEquals("Toyota Avanza", parse(item(modelName = "\"  Toyota Avanza  \"")).single().modelName)
    }

    @Test
    fun `duplicate ids keep the first item`() {
        val result = parse(item(id = "1", price = "100"), item(id = "1", price = "200"))
        assertEquals(listOf(100L), result.map { it.pricePerDay })
    }

    @Test
    fun `malformed or unexpected json gives an empty list`() {
        listOf("", "not json", "{}", """{"id": 1}""", "[1, 2, 3]", "[null]", "[").forEach {
            assertTrue(it, VehicleJsonParser.parse(it).isEmpty())
        }
    }

    @Test
    fun `motorcycle type is detected case-insensitively`() {
        assertTrue(parse(item(type = "\"motorcycle\"")).single().isMotorcycle)
    }
}
