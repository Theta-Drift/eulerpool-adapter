package io.github.luchiancode.eulerpool_adapter.domain

import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

data class EPRatio(
    val symbol: String,
    val asOf: LocalDate?,
    val updatedAt: Instant?,
    val fetchedAt: Instant,
    val data: Map<String, BigDecimal> = emptyMap(),
)
