package org.deblock.exercise.api

import jakarta.validation.Valid
import kotlinx.coroutines.runBlocking
import mu.KotlinLogging
import org.deblock.exercise.api.dto.FlightSearchRequest
import org.deblock.exercise.api.dto.FlightSearchResponse
import org.deblock.exercise.domain.service.FlightSearchService
import org.springframework.http.MediaType
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/flights")
@Validated
class FlightsController(
    private val flightSearchService: FlightSearchService,
) {

    companion object {
        private val logger = KotlinLogging.logger {}
    }

    @PostMapping("/search", consumes = [MediaType.APPLICATION_JSON_VALUE])
    fun search(@Valid @RequestBody request: FlightSearchRequest): List<FlightSearchResponse> = runBlocking {
        logger.info { "Searching for flights: $request" }
        flightSearchService.search(request.toDomain())
            .map { it.toDto() }
            .also { logger.debug { "Found flights: $it" } }
    }
}

