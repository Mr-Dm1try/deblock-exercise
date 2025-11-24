package org.deblock.exercise.config

import org.springframework.boot.context.properties.ConfigurationProperties
import java.net.URI
import java.time.Duration

@ConfigurationProperties(prefix = "suppliers")
data class SuppliersProperties(
    val crazyAir: SupplierConfig,
    val toughJet: SupplierConfig,
) {
    data class SupplierConfig(
        val baseUrl: URI,
        val connectTimeout: Duration = Duration.ofSeconds(2),
        val readTimeout: Duration = Duration.ofSeconds(5),
    )
}

