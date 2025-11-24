package org.deblock.exercise.api

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import com.github.tomakehurst.wiremock.WireMockServer
import com.github.tomakehurst.wiremock.client.WireMock.aResponse
import com.github.tomakehurst.wiremock.client.WireMock.post
import com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo
import com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig
import org.assertj.core.api.Assertions.assertThat
import org.deblock.exercise.api.dto.FlightSearchResponse
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class FlightsControllerTest {

    private val objectMapper = jacksonObjectMapper()

    @Autowired
    lateinit var restTemplate: TestRestTemplate

    companion object {
        private val wireMockServer = WireMockServer(wireMockConfig().dynamicPort())

        @JvmStatic
        @BeforeAll
        fun startWireMock() {
            wireMockServer.start()
        }

        @JvmStatic
        @AfterAll
        fun stopWireMock() {
            wireMockServer.stop()
        }

        @JvmStatic
        @DynamicPropertySource
        fun properties(registry: DynamicPropertyRegistry) {
            registry.add("suppliers.crazy-air.base-url") { "${wireMockServer.baseUrl()}/crazyair" }
            registry.add("suppliers.tough-jet.base-url") { "${wireMockServer.baseUrl()}/toughjet" }
        }
    }

    @Test
    fun `should aggregate flights from both suppliers`() {
        val departureDate = LocalDate.now()
        val returnDate = departureDate.plusDays(5)

        stubCrazyAir(departureDate, returnDate)
        stubToughJet(departureDate, returnDate)

        val requestBody =
            """
            {
              "origin": "LHR",
              "destination": "AMS",
              "departureDate": "$departureDate",
              "returnDate": "$returnDate",
              "numberOfPassengers": 2
            }
            """.trimIndent()

        val response = execute(requestBody)

        val (toughJetResponse, crazyAirResponse) = response

        assertThat(response).hasSize(2)
        assertThat(response.map { it.fare }).containsExactly("180.00", "210.00")

        assertThat(LocalDateTime.parse(toughJetResponse.departureDate))
            .isEqualTo(expectedToughJetDeparture(departureDate))
        assertThat(LocalDateTime.parse(toughJetResponse.arrivalDate))
            .isEqualTo(expectedToughJetArrival(returnDate))
        assertThat(LocalDateTime.parse(crazyAirResponse.departureDate))
            .isEqualTo(departureDate.atTime(10, 0))
        assertThat(LocalDateTime.parse(crazyAirResponse.arrivalDate))
            .isEqualTo(returnDate.atTime(12, 0))
    }

    private fun stubCrazyAir(departureDate: LocalDate, returnDate: LocalDate) {
        wireMockServer.stubFor(
            post(urlEqualTo("/crazyair"))
                .willReturn(
                    aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody(
                            """
                            [
                              {
                                "airline": "CrazyAir",
                                "price": 210.00,
                                "cabinclass": "E",
                                "departureAirportCode": "LHR",
                                "destinationAirportCode": "AMS",
                                "departureDate": "${departureDate}T10:00:00",
                                "arrivalDate": "${returnDate}T12:00:00"
                              }
                            ]
                            """.trimIndent()
                        )
                )
        )
    }

    private fun stubToughJet(departureDate: LocalDate, returnDate: LocalDate) {
        val outboundInstant = departureDate.atTime(8, 0).toInstant(ZoneOffset.UTC)
        val inboundInstant = returnDate.atTime(14, 0).toInstant(ZoneOffset.UTC)

        wireMockServer.stubFor(
            post(urlEqualTo("/toughjet"))
                .willReturn(
                    aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody(
                            """
                            [
                              {
                                "carrier": "ToughJet",
                                "basePrice": 180.00,
                                "tax": 0.00,
                                "discount": 0.00,
                                "departureAirportName": "LHR",
                                "arrivalAirportName": "AMS",
                                "outboundDateTime": "$outboundInstant",
                                "inboundDateTime": "$inboundInstant"
                              }
                            ]
                            """.trimIndent()
                        )
                )
        )
    }

    private fun execute(body: String): List<FlightSearchResponse> {
        val headers = HttpHeaders().apply { contentType = MediaType.APPLICATION_JSON }
        val entity = HttpEntity(body, headers)
        val response = restTemplate.postForEntity(
            "/api/v1/flights/search",
            entity,
            String::class.java,
        )
        assertThat(response.statusCode)
            .withFailMessage("Unexpected status %s body %s", response.statusCode, response.body)
            .isEqualTo(HttpStatus.OK)
        return response.body?.let { objectMapper.readValue(it) } ?: emptyList()
    }

    private fun expectedToughJetDeparture(date: LocalDate): LocalDateTime =
        date.atTime(8, 0)
            .atZone(ZoneOffset.UTC)
            .withZoneSameInstant(ZoneId.of("Europe/London"))
            .toLocalDateTime()

    private fun expectedToughJetArrival(date: LocalDate): LocalDateTime =
        date.atTime(14, 0)
            .atZone(ZoneOffset.UTC)
            .withZoneSameInstant(ZoneId.of("Europe/Amsterdam"))
            .toLocalDateTime()
}
