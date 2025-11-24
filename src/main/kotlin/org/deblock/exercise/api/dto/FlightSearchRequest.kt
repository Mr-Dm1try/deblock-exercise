package org.deblock.exercise.api.dto

import jakarta.validation.constraints.*
import org.deblock.exercise.domain.model.FlightSearchInput
import java.time.LocalDate

data class FlightSearchRequest(
    @field:Pattern(regexp = "^[A-Z]{3}$", message = "origin must be a 3 letter IATA code")
    val origin: String,
    @field:Pattern(regexp = "^[A-Z]{3}$", message = "destination must be a 3 letter IATA code")
    val destination: String,
    @field:NotNull
    val departureDate: LocalDate,
    @field:NotNull
    val returnDate: LocalDate,
    @field:Min(1)
    @field:Max(4)
    val numberOfPassengers: Int,
) {

    @get:AssertTrue(message = "departureDate must not be in past")
    val dateAreNotInPast: Boolean
        get() = departureDate >= LocalDate.now()

    @get:AssertTrue(message = "returnDate must be on or after departureDate")
    val returnAfterDeparture: Boolean
        get() = departureDate <= returnDate

    fun toDomain(): FlightSearchInput = FlightSearchInput(
        origin = origin,
        destination = destination,
        departureDate = departureDate,
        returnDate = returnDate,
        passengers = numberOfPassengers,
    )
}

