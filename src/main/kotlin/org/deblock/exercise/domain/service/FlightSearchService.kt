package org.deblock.exercise.domain.service

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import mu.KotlinLogging
import org.deblock.exercise.domain.model.FlightOffer
import org.deblock.exercise.domain.model.FlightSearchInput
import org.deblock.exercise.suppliers.FlightSupplier
import org.springframework.stereotype.Service

@Service
class FlightSearchService(
    private val supplierClients: List<FlightSupplier>,
) {

    companion object {
        private val logger = KotlinLogging.logger {}
    }

    suspend fun search(input: FlightSearchInput): List<FlightOffer> = coroutineScope {
        supplierClients.map { client ->
            async {
                runCatching { client.search(input) }
                    .onFailure { logger.error(it) { "Supplier ${client.supplierName} failed" } }
                    .getOrDefault(emptyList())
            }
        }.awaitAll()
            .flatten()
            .sortedBy { it.fare }
    }
}

