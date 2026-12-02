package io.github.luchiancode.eulerpool_adapter.service

import io.github.luchiancode.eulerpool_adapter.db.entities.AssetClass
import io.github.luchiancode.eulerpool_adapter.db.entities.Instrument
import io.github.luchiancode.eulerpool_adapter.db.entities.Quote
import io.github.luchiancode.eulerpool_adapter.db.entities.Ratio
import io.github.luchiancode.eulerpool_adapter.db.repositories.InstrumentRepository
import io.github.luchiancode.eulerpool_adapter.db.repositories.QuoteRepository
import io.github.luchiancode.eulerpool_adapter.db.repositories.RatioRepository
import io.github.luchiancode.eulerpool_adapter.eulerpool.client.FundamentalsClient
import io.github.luchiancode.eulerpool_adapter.mappers.toInstrument
import io.github.luchiancode.eulerpool_adapter.mappers.toPage
import io.github.luchiancode.eulerpool_adapter.mappers.toRatio
import java.time.Duration
import java.time.Instant
import org.slf4j.LoggerFactory
import org.springframework.dao.DataAccessException
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service

@Service
internal class FundamentalsService(
    private val fundamentalsClient: FundamentalsClient,
    private val quoteRepository: QuoteRepository,
    private val ratioRepository: RatioRepository,
    private val instrumentRepository: InstrumentRepository,
) {
    private val logger = LoggerFactory.getLogger(javaClass)
    private val maxAge = Duration.ofMinutes(2)

    fun getQuotes(symbols: List<String>): Map<String, Quote> {
        val startedAt = Instant.now()
        val cutoff = startedAt.minus(maxAge)
        val quotes = mutableMapOf<String, Quote>()
        try {
            for (symbol in symbols) {
                val latest = quoteRepository.findFirstBySymbolOrderByFetchedAtDescIdDesc(symbol)
                if (latest != null && latest.fetchedAt >= cutoff) quotes[symbol] = latest
            }
        } catch (_: DataAccessException) {
            logger.warn("Unable to read quotes")
        }

        val missing = symbols.filterNot(quotes::containsKey)
        if (missing.isNotEmpty()) {
            val fetched = fundamentalsClient.getQuotes(missing.joinToString(","))
                ?.mapValues { (symbol, quote) -> Quote(symbol, quote.price, startedAt) }
                .orEmpty()
            quotes.putAll(fetched)
            try {
                quoteRepository.saveAll(fetched.values)
            } catch (_: DataAccessException) {
                logger.warn("Unable to save quotes")
            }
        }
        return symbols.mapNotNull { symbol -> quotes[symbol]?.let { symbol to it } }.toMap()
    }

    fun getRatios(symbol: String): Ratio? {
        val startedAt = Instant.now()
        val latest = try {
            ratioRepository.findFirstBySymbolOrderByFetchedAtDescIdDesc(symbol)
        } catch (_: DataAccessException) {
            logger.warn("Unable to read ratios for {}", symbol)
            null
        }
        if (latest != null && latest.fetchedAt >= startedAt.minus(maxAge)) {
            return latest
        }

        val fetched = fundamentalsClient.getRatios(symbol)
            ?.toRatio(symbol, startedAt)
            ?: return null
        return try {
            ratioRepository.save(fetched)
        } catch (_: DataAccessException) {
            logger.warn("Unable to save ratios for {}", symbol)
            fetched
        }
    }

    fun getInstruments(page: Int, size: Int): Page<Instrument> =
        instrumentRepository.findAllByOrderByIdentifierAsc(PageRequest.of(page, size))

    fun getInstruments(assetClass: AssetClass, page: Int, size: Int, refresh: Boolean): Page<Instrument>? {
        val pageable = PageRequest.of(page, size)
        if (!refresh) return instrumentRepository.findByAssetClassOrderByIdentifierAsc(assetClass, pageable)

        return when (assetClass) {
            AssetClass.EQUITY -> fundamentalsClient.getEquities(pageable.offset, size)?.let { response ->
                val instruments = response.results.orEmpty().mapNotNull { it.toInstrument() }
                saveInstruments(instruments)
                response.toPage(pageable, instruments)
            }
            AssetClass.ETF -> fundamentalsClient.getEtfs(pageable.offset, size)?.let { response ->
                val instruments = response.results.orEmpty()
                    .map(String::trim)
                    .filter(String::isNotEmpty)
                    .map { Instrument(AssetClass.ETF, it, isin = it) }
                saveInstruments(instruments)
                response.toPage(pageable, instruments)
            }
        }
    }

    private fun saveInstruments(instruments: List<Instrument>) {
        if (instruments.isEmpty()) return
        try {
            for (instrument in instruments.distinctBy { it.identifier }) {
                instrumentRepository.upsert(
                    assetClass = instrument.assetClass.name,
                    identifier = instrument.identifier,
                    isin = instrument.isin,
                    ticker = instrument.ticker,
                    name = instrument.name,
                    sector = instrument.sector,
                    wkn = instrument.wkn,
                )
            }
        } catch (_: DataAccessException) {
            logger.warn("Unable to save refreshed instruments")
        }
    }
}
