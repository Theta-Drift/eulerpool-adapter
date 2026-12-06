package io.github.luchiancode.eulerpool_adapter.services.mappers

import io.github.luchiancode.eulerpool_adapter.clients.dto.EquityInstrumentDto
import io.github.luchiancode.eulerpool_adapter.domain.AssetClass
import io.github.luchiancode.eulerpool_adapter.domain.EPInstrument

internal fun EquityInstrumentDto.toInstrument(): EPInstrument? {
    if (isin.isNullOrBlank() || name.isNullOrBlank()) return null
    return EPInstrument(AssetClass.EQUITY, isin, isin, ticker, name, sector, wkn)
}
