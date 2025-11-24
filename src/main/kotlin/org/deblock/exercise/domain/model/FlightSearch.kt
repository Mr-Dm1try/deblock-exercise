package org.deblock.exercise.domain.model

import java.time.LocalDate

data class FlightSearchInput(
    val origin: String,
    val destination: String,
    val departureDate: LocalDate,
    val returnDate: LocalDate,
    val passengers: Int,
)

