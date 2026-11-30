package io.github.luchiancode.eulerpool_adapter.eulerpool.dtos

import com.fasterxml.jackson.annotation.JsonProperty
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

internal data class QuoteDto(
    val ticker: String? = null,
    val timestamp: Long? = null,
    val price: BigDecimal? = null,
)

internal data class FinancialRatiosDto(
    val ticker: String? = null,
    @param:JsonProperty("as_of") val asOf: LocalDate? = null,
    @param:JsonProperty("updated_at") val updatedAt: Instant? = null,
    val data: List<Map<String, String?>>? = null,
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
