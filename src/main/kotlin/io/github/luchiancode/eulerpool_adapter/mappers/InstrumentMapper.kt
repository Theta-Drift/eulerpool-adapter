package io.github.luchiancode.eulerpool_adapter.mappers

import io.github.luchiancode.eulerpool_adapter.db.entities.AssetClass
import io.github.luchiancode.eulerpool_adapter.db.entities.Instrument
import io.github.luchiancode.eulerpool_adapter.eulerpool.dtos.EquityInstrumentDto

internal fun EquityInstrumentDto.toInstrument(): Instrument? {
    val identifier = listOf(isin, ticker, wkn).firstOrNull { !it.isNullOrBlank() } ?: return null
    return Instrument(AssetClass.EQUITY, identifier.trim(), isin, ticker, name, sector, wkn)
}
