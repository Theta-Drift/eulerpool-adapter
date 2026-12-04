package io.github.luchiancode.eulerpool_adapter.domain

import com.fasterxml.jackson.annotation.JsonIgnore
import java.math.BigDecimal
import java.time.Instant

data class EPQuote(
    val symbol: String,
    val price: BigDecimal?,
    val fetchedAt: Instant,
    @get:JsonIgnore
    val id: Long? = null,
)
