package org.deblock.exercise.suppliers.toughjet

import org.deblock.exercise.domain.model.FlightSearchInput
import java.time.LocalDate

internal data class ToughJetRequest(
    val from: String,
    val to: String,
    val outboundDate: LocalDate,
    val inboundDate: LocalDate,
    val numberOfAdults: Int,
) {
    companion object {
        fun from(input: FlightSearchInput): ToughJetRequest = ToughJetRequest(
            from = input.origin,
            to = input.destination,
            outboundDate = input.departureDate,
            inboundDate = input.returnDate,
            numberOfAdults = input.passengers,
        )
    }
}

