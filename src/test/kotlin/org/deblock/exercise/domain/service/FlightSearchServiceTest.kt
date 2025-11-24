package org.deblock.exercise.domain.service

import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.assertj.core.api.Assertions.assertThat
import org.deblock.exercise.domain.model.FlightOffer
import org.deblock.exercise.domain.model.FlightSearchInput
import org.deblock.exercise.suppliers.FlightSupplier
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class FlightSearchServiceTest {

    private val clientA = mockk<FlightSupplier>()
    private val clientB = mockk<FlightSupplier>()
    private val service = FlightSearchService(listOf(clientA, clientB))

    private val input = FlightSearchInput(
        origin = "LHR",
        destination = "AMS",
        departureDate = LocalDate.parse("2025-01-01"),
        returnDate = LocalDate.parse("2025-01-10"),
        passengers = 2,
    )

    init {
        every { clientA.supplierName } returns "ClientA"
        every { clientB.supplierName } returns "ClientB"
    }

    @Test
    fun `should merge and sort offers returned by suppliers`() = runTest {
        val offer1 = offer("CrazyAir", 200.0)
        val offer2 = offer("ToughJet", 150.0)

        coEvery { clientA.search(input) } returns listOf(offer1)
        coEvery { clientB.search(input) } returns listOf(offer2)

        val result = service.search(input)

        assertThat(result).containsExactly(offer2, offer1)
    }

    @Test
    fun `should ignore suppliers that fail`() = runTest {
        val offer = offer("ToughJet", 120.0)

        coEvery { clientA.search(input) } throws IllegalStateException("down")
        coEvery { clientB.search(input) } returns listOf(offer)

        val result = service.search(input)

        assertThat(result).containsExactly(offer)
    }

    private fun offer(supplier: String, fare: Double) = FlightOffer(
        airline = "Sample",
        supplier = supplier,
        fare = BigDecimal.valueOf(fare),
        departureAirportCode = "LHR",
        destinationAirportCode = "AMS",
        departureDateTime = LocalDateTime.parse("2025-01-01T00:00:00"),
        arrivalDateTime = LocalDateTime.parse("2025-01-01T12:00:00"),
    )
}

