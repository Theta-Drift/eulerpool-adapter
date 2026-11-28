package io.github.luchiancode.eulerpool_adapter.eulerpool.dtos

import java.math.BigDecimal

internal data class QuoteDto(val price: BigDecimal?)

internal data class FinancialRatiosDto(
    val priceToEarnings: BigDecimal? = null,
)

internal data class EulerpoolPageDto<T>(
    val offset: Long? = null,
    val limit: Int? = null,
    val total: Long? = null,
    val results: List<T>? = null,
)

internal data class EquityInstrumentDto(
    val isin: String? = null,
    val ticker: String? = null,
    val name: String? = null,
    val sector: String? = null,
    val wkn: String? = null,
)

internal data class EtfPageDto(
    val start: Long? = null,
    val size: Int? = null,
    val total: Long? = null,
    val results: List<String>? = null,
)
