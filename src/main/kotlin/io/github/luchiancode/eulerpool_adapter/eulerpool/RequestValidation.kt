package io.github.luchiancode.eulerpool_adapter.eulerpool

import org.springframework.http.HttpStatus
import org.springframework.web.server.ResponseStatusException

private val tickerPattern = Regex("[A-Za-z0-9.^=_&+\\-]{1,500}")

internal fun normalizeSymbol(symbol: String?): String {
    val normalized = symbol?.trim()?.takeIf(tickerPattern::matches)
        ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid ticker symbol or security identifier.")
    return normalized.uppercase()
}

internal fun validateLimit(limit: Int, maximum: Int) {
    if (limit !in 1..maximum) {
        throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Limit must be between 1 and $maximum.")
    }
}
