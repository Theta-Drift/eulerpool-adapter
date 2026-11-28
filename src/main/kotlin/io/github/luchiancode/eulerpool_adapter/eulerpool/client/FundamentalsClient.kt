package io.github.luchiancode.eulerpool_adapter.eulerpool.client

import io.github.luchiancode.eulerpool_adapter.eulerpool.dtos.EquityInstrumentDto
import io.github.luchiancode.eulerpool_adapter.eulerpool.dtos.EtfPageDto
import io.github.luchiancode.eulerpool_adapter.eulerpool.dtos.EulerpoolPageDto
import io.github.luchiancode.eulerpool_adapter.eulerpool.dtos.FinancialRatiosDto
import io.github.luchiancode.eulerpool_adapter.eulerpool.dtos.QuoteDto
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import org.springframework.web.client.body
import tools.jackson.databind.node.ObjectNode

@Component
internal class FundamentalsClient(
    @param:Qualifier("eulerpoolClient") private val restClient: RestClient,
) {
    private companion object {
        const val QUOTES = "/market/quotes/latest?stocks={stocks}"
        const val RATIOS = "/datasets/ratios/{symbol}"
        const val EQUITIES = "/equity/list?offset={offset}&limit={limit}"
        const val ETFS = "/etf/list/{start}/{end}"
    }

    fun getQuotes(symbols: String): Map<String, QuoteDto> {
        val quotes = restClient.get().uri(QUOTES, symbols).retrieve().body(ObjectNode::class.java) ?: return emptyMap()
        return quotes.properties().associate { (symbol, value) ->
            val price = if (value.isNumber) value else value.path("price")
            symbol to QuoteDto(price.takeIf { it.isNumber }?.decimalValue())
        }
    }

    fun getRatios(symbol: String): FinancialRatiosDto? =
        restClient.get().uri(RATIOS, symbol).retrieve().body(FinancialRatiosDto::class.java)

    fun getEquities(offset: Long, limit: Int): EulerpoolPageDto<EquityInstrumentDto>? =
        restClient.get().uri(EQUITIES, offset, limit).retrieve().body<EulerpoolPageDto<EquityInstrumentDto>>()

    fun getEtfs(offset: Long, limit: Int): EtfPageDto? =
        restClient.get().uri(ETFS, offset, offset + limit).retrieve().body(EtfPageDto::class.java)

}
