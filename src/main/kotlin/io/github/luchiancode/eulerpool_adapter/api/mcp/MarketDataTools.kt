package io.github.luchiancode.eulerpool_adapter.api.mcp

import io.github.luchiancode.eulerpool_adapter.eulerpool.api.NewsApi
import io.github.luchiancode.eulerpool_adapter.service.FundamentalsService
import org.springframework.ai.mcp.annotation.McpTool
import org.springframework.ai.mcp.annotation.McpToolParam
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Component

@Component
internal class MarketDataTools(
    private val fundamentals: FundamentalsService,
    private val news: NewsApi,
) {
    @McpTool(name = "get_quotes", description = "Get Eulerpool's latest quotes for 1 to 20 ticker symbols.")
    fun quotes(@McpToolParam(description = "Ticker symbols") symbols: List<String?>): String =
        text(fundamentals.quotes(symbols))

    @McpTool(name = "get_market_news", description = "Get the latest general market news from Eulerpool.")
    fun marketNews(@McpToolParam(description = "Maximum articles, defaults to 25", required = false) limit: Int?): String =
        text(news.marketNews(limit ?: 25))

    @McpTool(name = "search_news_by_ticker", description = "Get Eulerpool's latest articles mentioning a ticker.")
    fun tickerNews(@McpToolParam(description = "Stock ticker") symbol: String): String =
        text(news.tickerNews(symbol))

    private fun text(response: ResponseEntity<ByteArray>): String =
        response.body?.toString(response.headers.contentType?.charset ?: Charsets.UTF_8).orEmpty()
}
