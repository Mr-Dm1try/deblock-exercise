package org.deblock.exercise.domain.service

import org.springframework.stereotype.Service
import java.time.ZoneId

interface AirportTimezoneService {
    fun zoneFor(iataCode: String): ZoneId
}

@Service
// Just a simple implementation for the purpose of the exercise,
// could be replaced with cached lookup from a database or API
class StaticAirportTimezoneService : AirportTimezoneService {
    private val knownZones = mapOf(
        "LHR" to ZoneId.of("Europe/London"),
        "AMS" to ZoneId.of("Europe/Amsterdam"),
        "CDG" to ZoneId.of("Europe/Paris"),
        "JFK" to ZoneId.of("America/New_York"),
        "EWR" to ZoneId.of("America/New_York"),
        "LAX" to ZoneId.of("America/Los_Angeles"),
    )

    override fun zoneFor(iataCode: String): ZoneId =
        knownZones[iataCode.uppercase()] ?: ZoneId.of("UTC")
}

