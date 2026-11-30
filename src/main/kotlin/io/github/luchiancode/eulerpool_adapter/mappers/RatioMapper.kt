package io.github.luchiancode.eulerpool_adapter.mappers

import io.github.luchiancode.eulerpool_adapter.db.entities.Ratio
import io.github.luchiancode.eulerpool_adapter.eulerpool.dtos.FinancialRatiosDto
import java.time.Instant

internal fun FinancialRatiosDto.toRatio(symbol: String, fetchedAt: Instant): Ratio? {
    val values = data?.firstOrNull() ?: return null
    val numbers = values.mapNotNull { (name, value) -> value?.trim()?.toBigDecimalOrNull()?.let { name to it } }.toMap()
    return Ratio(symbol, asOf, updatedAt, fetchedAt, numbers)
}
