package org.deblock.exercise.suppliers.crazyair

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import mu.KotlinLogging
import org.deblock.exercise.domain.model.FlightOffer
import org.deblock.exercise.domain.model.FlightSearchInput
import org.deblock.exercise.suppliers.FlightSupplier
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import org.springframework.web.client.body
import java.math.RoundingMode

@Component
class CrazyAirClient(
    @Qualifier("crazyAirRestClient") private val client: RestClient,
) : FlightSupplier {

    companion object {
        private val logger = KotlinLogging.logger {}
    }

    override val supplierName: String = "CrazyAir"

    override suspend fun search(input: FlightSearchInput): List<FlightOffer> = withContext(Dispatchers.IO) {
        val request = CrazyAirRequest.from(input)
        logger.debug { "Sending request to $supplierName: $request" }

        client.post()
            .body(request)
            .retrieve()
            .body<Array<CrazyAirResponse>>()
            ?.map { it.toDomain() }
            .orEmpty()
            .also {
                logger.debug { "$supplierName returned ${it.size} flights" }
            }
    }

    private fun CrazyAirResponse.toDomain(): FlightOffer = FlightOffer(
        airline = airline,
        supplier = supplierName,
        fare = price.setScale(2, RoundingMode.HALF_UP),
        departureAirportCode = departureAirportCode,
        destinationAirportCode = destinationAirportCode,
        departureDateTime = departureDate,
        arrivalDateTime = arrivalDate,
    )
}

