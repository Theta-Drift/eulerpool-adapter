package io.github.luchiancode.eulerpool_adapter.domain

import java.math.BigDecimal
import java.time.Instant

data class EPOhlcv(
    val symbol: String,
    val timestamp: Instant,
    val open: BigDecimal,
    val high: BigDecimal,
    val low: BigDecimal,
    val close: BigDecimal,
    val volume: BigDecimal?,
)
