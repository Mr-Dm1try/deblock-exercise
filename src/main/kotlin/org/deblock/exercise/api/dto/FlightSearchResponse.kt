package org.deblock.exercise.api.dto

data class FlightSearchResponse(
    val airline: String,
    val supplier: String,
    val fare: String,
    val departureAirportCode: String,
    val destinationAirportCode: String,
    val departureDate: String,
    val arrivalDate: String,
) 

