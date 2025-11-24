package org.deblock.exercise.domain.model

import org.deblock.exercise.api.dto.FlightSearchResponse
import java.math.BigDecimal
import java.time.LocalDateTime

data class FlightOffer(
    val airline: String,
    val supplier: String,
    val fare: BigDecimal,
    val departureAirportCode: String,
    val destinationAirportCode: String,
    val departureDateTime: LocalDateTime,
    val arrivalDateTime: LocalDateTime,
) {
    fun toDto(): FlightSearchResponse = FlightSearchResponse(
        airline = airline,
        supplier = supplier,
        fare = fare.toPlainString(),
        departureAirportCode = departureAirportCode,
        destinationAirportCode = destinationAirportCode,
        departureDate = departureDateTime.toString(),
        arrivalDate = arrivalDateTime.toString(),
    )
}

