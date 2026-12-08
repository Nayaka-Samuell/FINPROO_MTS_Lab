package com.karflex.app.core.rental

import com.karflex.app.data.model.RentalWithVehicle
import com.karflex.app.data.model.Vehicle
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class RentalSearchTest {
    private fun rental(
        id: Long,
        name: String,
        brand: String = "Brand",
    ) = RentalWithVehicle(
        rentalId = id,
        vehicle = Vehicle(id, name, "Car", brand, 1, "Manual", "https://example.com/a.jpg", "desc"),
        durationDays = 1,
        startDate = LocalDate.of(2026, 12, 7),
        status = "Active",
    )

    private val rentals = listOf(rental(1, "Toyota Avanza", "Toyota"), rental(2, "Honda Brio", "Honda"), rental(3, "Honda Vario 160"))

    private fun ids(query: String) = RentalSearch.filter(rentals, query).map { it.rentalId }

    @Test
    fun `blank query keeps everything in order`() {
        assertEquals(listOf(1L, 2L, 3L), ids(""))
        assertEquals(listOf(1L, 2L, 3L), ids("   "))
    }

    @Test
    fun `matches part of the vehicle name, ignoring case and outer spaces`() {
        assertEquals(listOf(2L, 3L), ids("honda"))
        assertEquals(listOf(1L), ids("  AVANZA "))
        assertEquals(listOf(3L), ids("vario 1"))
    }

    @Test
    fun `brand alone does not match - search is by vehicle name`() {
        assertEquals(emptyList<Long>(), ids("Brand"))
    }

    @Test
    fun `no match and special characters are safe`() {
        assertEquals(emptyList<Long>(), ids("Yamaha"))
        assertEquals(emptyList<Long>(), ids("%"))
        assertEquals(emptyList<Long>(), ids("' OR 1=1 --"))
    }
}
