package io.github.luchiancode.eulerpool_adapter.services.mappers

import io.github.luchiancode.eulerpool_adapter.clients.dto.FinancialRatiosDto
import io.github.luchiancode.eulerpool_adapter.domain.EPRatio
import java.time.Instant

internal fun FinancialRatiosDto.toRatio(symbol: String, fetchedAt: Instant): EPRatio? {
    val values = data?.firstOrNull() ?: return null
    val numbers = buildMap {
        for ((name, value) in values) {
            val number = value?.toBigDecimalOrNull() ?: continue
            put(name, number)
        }
    }
    
    return EPRatio(symbol, asOf, updatedAt, fetchedAt, numbers)
}
