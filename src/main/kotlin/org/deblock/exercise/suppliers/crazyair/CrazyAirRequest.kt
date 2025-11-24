package org.deblock.exercise.suppliers.crazyair

import org.deblock.exercise.domain.model.FlightSearchInput
import java.time.LocalDate

internal data class CrazyAirRequest(
    val origin: String,
    val destination: String,
    val departureDate: LocalDate,
    val returnDate: LocalDate,
    val passengerCount: Int,
) {
    companion object {
        fun from(input: FlightSearchInput): CrazyAirRequest = CrazyAirRequest(
            origin = input.origin,
            destination = input.destination,
            departureDate = input.departureDate,
            returnDate = input.returnDate,
            passengerCount = input.passengers,
        )
    }
}

