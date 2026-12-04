package io.github.luchiancode.eulerpool_adapter.services.fundamentals

import io.github.luchiancode.eulerpool_adapter.clients.FundamentalsClient
import io.github.luchiancode.eulerpool_adapter.domain.AssetClass
import io.github.luchiancode.eulerpool_adapter.domain.EPInstrument
import io.github.luchiancode.eulerpool_adapter.domain.EPQuote
import io.github.luchiancode.eulerpool_adapter.domain.EPRatio
import io.github.luchiancode.eulerpool_adapter.services.mappers.toInstrument
import io.github.luchiancode.eulerpool_adapter.services.mappers.toPage
import io.github.luchiancode.eulerpool_adapter.services.mappers.toRatio
import java.time.Instant
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service

@Service("eulerpoolFundamentalsService")
class FundamentalsService internal constructor(
    private val fundamentalsClient: FundamentalsClient,
) {
    fun getQuotes(symbols: List<String>, fetchedAt: Instant = Instant.now()): Map<String, EPQuote> =
        fundamentalsClient.getQuotes(symbols.joinToString(","))
            ?.mapValues { (symbol, quote) -> EPQuote(symbol, quote.price, fetchedAt) }
            .orEmpty()

    fun getRatios(symbol: String, fetchedAt: Instant = Instant.now()): EPRatio? =
        fundamentalsClient.getRatios(symbol)?.toRatio(symbol, fetchedAt)

    fun getInstruments(assetClass: AssetClass, page: Int, size: Int): Page<EPInstrument>? {
        val pageable = PageRequest.of(page, size)

        return when (assetClass) {
            AssetClass.EQUITY -> fundamentalsClient.getEquities(pageable.offset, size)?.let { response ->
                val instruments = response.results.orEmpty().mapNotNull { it.toInstrument() }
                response.toPage(pageable, instruments)
            }
            
            AssetClass.ETF -> fundamentalsClient.getEtfs(pageable.offset, size)?.let { response ->
                val instruments = response.results.orEmpty()
                    .map(String::trim)
                    .filter(String::isNotEmpty)
                    .map { EPInstrument(AssetClass.ETF, it, isin = it) }
                response.toPage(pageable, instruments)
            }
        }
    }
}
