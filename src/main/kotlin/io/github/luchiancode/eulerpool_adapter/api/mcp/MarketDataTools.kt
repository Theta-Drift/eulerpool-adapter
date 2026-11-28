package io.github.luchiancode.eulerpool_adapter.api.mcp

import io.github.luchiancode.eulerpool_adapter.api.TICKER_PATTERN
import io.github.luchiancode.eulerpool_adapter.api.normalizeQuoteSymbols
import io.github.luchiancode.eulerpool_adapter.api.normalizeSymbol
import io.github.luchiancode.eulerpool_adapter.eulerpool.client.NewsClient
import io.github.luchiancode.eulerpool_adapter.service.FundamentalsService
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import org.springframework.ai.mcp.annotation.McpTool
import org.springframework.ai.mcp.annotation.McpToolParam
import org.springframework.stereotype.Component
import org.springframework.validation.annotation.Validated
import tools.jackson.databind.json.JsonMapper

@Component
@Validated
internal class MarketDataTools(
    private val fundamentalsService: FundamentalsService,
    private val newsClient: NewsClient,
    private val jsonMapper: JsonMapper,
) {
    @McpTool(name = "get_quotes", description = "Get Eulerpool's latest quotes for 1 to 20 ticker symbols.")
    fun quotes(
        @McpToolParam(description = "Ticker symbols") @Size(min = 1, max = 20) symbols: List<@NotNull @Pattern(regexp = TICKER_PATTERN) String>,
    ): String = text(fundamentalsService.getQuotes(normalizeQuoteSymbols(symbols)))

    @McpTool(name = "get_market_news", description = "Get the latest general market news from Eulerpool.")
    fun marketNews(
        @McpToolParam(description = "Maximum articles, defaults to 25", required = false) @Min(1) @Max(1000) limit: Int?,
    ): String = text(newsClient.getMarketNews(limit ?: 25))

    @McpTool(name = "search_news_by_ticker", description = "Get Eulerpool's latest articles mentioning a ticker.")
    fun tickerNews(
        @McpToolParam(description = "Stock ticker") @Pattern(regexp = TICKER_PATTERN) symbol: String,
    ): String = text(newsClient.getTickerNews(normalizeSymbol(symbol)))

    private fun text(body: Any?): String = body?.let { jsonMapper.writeValueAsString(it) }.orEmpty()
}
