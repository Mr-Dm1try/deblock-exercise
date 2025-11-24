package org.deblock.exercise.suppliers.toughjet

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import mu.KotlinLogging
import org.deblock.exercise.domain.model.FlightOffer
import org.deblock.exercise.domain.model.FlightSearchInput
import org.deblock.exercise.domain.service.AirportTimezoneService
import org.deblock.exercise.suppliers.FlightSupplier
import org.deblock.exercise.suppliers.crazyair.CrazyAirClient
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import org.springframework.web.client.body
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant
import java.time.LocalDateTime

@Component
class ToughJetClient(
    @Qualifier("toughJetRestClient") private val client: RestClient,
    private val airportTimezoneService: AirportTimezoneService,
) : FlightSupplier {

    companion object {
        private val logger = KotlinLogging.logger {}
    }

    override val supplierName: String = "ToughJet"

    override suspend fun search(input: FlightSearchInput): List<FlightOffer> = withContext(Dispatchers.IO) {
        val request = ToughJetRequest.from(input)
        logger.debug { "Sending request to $supplierName: $request" }

        client.post()
            .body(request)
            .retrieve()
            .body<Array<ToughJetResponse>>()
            ?.map { it.toDomain() }
            .orEmpty()
            .also {
                logger.debug { "$supplierName returned ${it.size} flights" }
            }
    }

    private fun ToughJetResponse.toDomain(): FlightOffer = FlightOffer(
        airline = carrier,
        supplier = supplierName,
        fare = calculateFare(),
        departureAirportCode = departureAirportName,
        destinationAirportCode = arrivalAirportName,
        departureDateTime = outboundDateTime.toLocal(departureAirportName),
        arrivalDateTime = inboundDateTime.toLocal(arrivalAirportName),
    )

    private fun Instant.toLocal(iata: String) = LocalDateTime.ofInstant(
        this, airportTimezoneService.zoneFor(iata)
    )


    private fun ToughJetResponse.calculateFare(): BigDecimal {
        val discountFraction = BigDecimal.ONE.subtract(discount.divide(BigDecimal(100)))
        return basePrice
            .multiply(discountFraction)
            .add(tax)
            .setScale(2, RoundingMode.HALF_UP)
    }
}

