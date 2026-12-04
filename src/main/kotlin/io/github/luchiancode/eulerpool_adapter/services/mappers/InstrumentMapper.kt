package io.github.luchiancode.eulerpool_adapter.services.mappers

import io.github.luchiancode.eulerpool_adapter.clients.dto.EquityInstrumentDto
import io.github.luchiancode.eulerpool_adapter.domain.AssetClass
import io.github.luchiancode.eulerpool_adapter.domain.EPInstrument

internal fun EquityInstrumentDto.toInstrument(): EPInstrument? {
    val identifier = listOf(isin, ticker, wkn).firstOrNull { !it.isNullOrBlank() } ?: return null
    
    return EPInstrument(AssetClass.EQUITY, identifier.trim(), isin, ticker, name, sector, wkn)
}
