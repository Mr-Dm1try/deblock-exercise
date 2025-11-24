package org.deblock.exercise.suppliers.toughjet

import java.math.BigDecimal
import java.time.Instant

internal data class ToughJetResponse(
    val carrier: String,
    val basePrice: BigDecimal,
    val tax: BigDecimal,
    val discount: BigDecimal,
    val departureAirportName: String,
    val arrivalAirportName: String,
    val outboundDateTime: Instant,
    val inboundDateTime: Instant,
)

