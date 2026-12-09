package io.github.luchiancode.eulerpool_adapter.clients.dto

import java.math.BigDecimal

internal data class OhlcvDto(
    val t: List<Long?>? = null,
    val o: List<BigDecimal?>? = null,
    val h: List<BigDecimal?>? = null,
    val l: List<BigDecimal?>? = null,
    val c: List<BigDecimal?>? = null,
    val v: List<BigDecimal?>? = null,
)
