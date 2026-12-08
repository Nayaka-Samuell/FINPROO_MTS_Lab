package com.karflex.app.data.db

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KarFlexSchemaTest {
    private val schema = KarFlexDbHelper.SCHEMA

    @Test
    fun `creates exactly the three ERD tables`() {
        val tables =
            schema
                .filter { it.startsWith("CREATE TABLE") }
                .map { it.removePrefix("CREATE TABLE ").substringBefore(" ") }
        assertEquals(listOf("Users", "Vehicle", "Rentals"), tables)
    }

    @Test
    fun `username is unique and case-insensitive`() {
        assertTrue(schema[0].contains("Username VARCHAR(255) NOT NULL UNIQUE COLLATE NOCASE"))
    }

    @Test
    fun `rental duration and status are constrained in the database`() {
        val rentals = schema[2]
        assertTrue(rentals.contains("CHECK (Duration BETWEEN 1 AND 365)"))
        assertTrue(rentals.contains("CHECK (Status IN ('Active', 'Completed'))"))
    }

    @Test
    fun `rentals reference users and vehicles`() {
        val rentals = schema[2]
        assertTrue(rentals.contains("REFERENCES Vehicle(VehicleID)"))
        assertTrue(rentals.contains("REFERENCES Users(UserID)"))
    }
}
