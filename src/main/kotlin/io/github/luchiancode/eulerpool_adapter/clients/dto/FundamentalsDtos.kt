package io.github.luchiancode.eulerpool_adapter.clients.dto

import com.fasterxml.jackson.annotation.JsonProperty
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

internal data class QuoteDto(
    val price: BigDecimal? = null,
)

internal data class FinancialRatiosDto(
    @param:JsonProperty("as_of") val asOf: LocalDate? = null,
    @param:JsonProperty("updated_at") val updatedAt: Instant? = null,
    val data: List<Map<String, String?>>? = null,
)

internal data class EulerpoolPageDto<T>(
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
