package org.deblock.exercise.suppliers

import org.deblock.exercise.domain.model.FlightOffer
import org.deblock.exercise.domain.model.FlightSearchInput

interface FlightSupplier {
    val supplierName: String

    suspend fun search(input: FlightSearchInput): List<FlightOffer>
}

