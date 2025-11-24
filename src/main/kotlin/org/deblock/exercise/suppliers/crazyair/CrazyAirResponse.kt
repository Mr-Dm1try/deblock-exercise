package org.deblock.exercise.suppliers.crazyair

import java.math.BigDecimal
import java.time.LocalDateTime

internal data class CrazyAirResponse(
    val airline: String,
    val price: BigDecimal,
    /** E for Economy and B for Business */
    val cabinclass: String,
    val departureAirportCode: String,
    val destinationAirportCode: String,
    val departureDate: LocalDateTime,
    val arrivalDate: LocalDateTime,
) 

