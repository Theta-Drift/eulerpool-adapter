package io.github.luchiancode.eulerpool_adapter.domain

import java.math.BigDecimal
import java.time.Instant

data class EPQuote(
    val symbol: String,
    val price: BigDecimal?,
    val fetchedAt: Instant,
)
