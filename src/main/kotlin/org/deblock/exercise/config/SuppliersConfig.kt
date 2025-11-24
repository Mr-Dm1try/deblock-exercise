package org.deblock.exercise.config

import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.web.client.RestClient

@Configuration
@EnableConfigurationProperties(SuppliersProperties::class)
class SuppliersConfig(
    private val restClientBuilder: RestClient.Builder,
    private val suppliersProperties: SuppliersProperties,
) {

    @Bean
    fun crazyAirRestClient(): RestClient =
        restClientBuilder.clone()
            .baseUrl(suppliersProperties.crazyAir.baseUrl.toString())
            .requestFactory(timeoutFactory(suppliersProperties.crazyAir))
            .build()

    @Bean
    fun toughJetRestClient(): RestClient =
        restClientBuilder.clone()
            .baseUrl(suppliersProperties.toughJet.baseUrl.toString())
            .requestFactory(timeoutFactory(suppliersProperties.toughJet))
            .build()

    private fun timeoutFactory(config: SuppliersProperties.SupplierConfig): SimpleClientHttpRequestFactory =
        SimpleClientHttpRequestFactory().apply {
            setConnectTimeout(config.connectTimeout)
            setReadTimeout(config.readTimeout)
        }
}

