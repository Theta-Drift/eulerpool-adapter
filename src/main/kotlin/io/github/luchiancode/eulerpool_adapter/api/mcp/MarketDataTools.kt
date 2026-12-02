package io.github.luchiancode.eulerpool_adapter.api.mcp

import io.github.luchiancode.eulerpool_adapter.api.TICKER_PATTERN
import io.github.luchiancode.eulerpool_adapter.api.normalizeQuoteSymbols
import io.github.luchiancode.eulerpool_adapter.api.normalizeSymbol
import io.github.luchiancode.eulerpool_adapter.service.article.ArticleService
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
    private val articleService: ArticleService,
    private val jsonMapper: JsonMapper,
) {
    @McpTool(name = "get_quotes", description = "Get Eulerpool's latest quotes for 1 to 20 ticker symbols.")
    fun quotes(
        @McpToolParam(description = "Ticker symbols") @Size(min = 1, max = 20) symbols: List<@NotNull @Pattern(regexp = TICKER_PATTERN) String>,
    ): String = text(fundamentalsService.getQuotes(normalizeQuoteSymbols(symbols)))

    @McpTool(name = "get_ratios", description = "Get Eulerpool financial ratios for a ticker symbol.")
    fun ratios(
        @McpToolParam(description = "Stock ticker") @Pattern(regexp = TICKER_PATTERN) symbol: String,
    ): String = text(fundamentalsService.getRatios(normalizeSymbol(symbol)))

    @McpTool(name = "get_articles", description = "Get general market articles from Eulerpool.")
    fun marketArticles(
        @McpToolParam(description = "Maximum articles, defaults to 25", required = false) @Min(1) @Max(1000) limit: Int?,
    ): String = text(articleService.getArticles(limit ?: 25))

    @McpTool(name = "get_latest_articles", description = "Get the latest RSS articles from Eulerpool.")
    fun latestArticles(
        @McpToolParam(description = "Maximum articles, defaults to 1", required = false) @Min(1) @Max(20) limit: Int?,
    ): String = text(articleService.getLatestArticles(limit ?: 1))

    @McpTool(name = "get_articles_for_ticker", description = "Get Eulerpool articles mentioning a ticker.")
    fun tickerArticles(
        @McpToolParam(description = "Stock ticker") @Pattern(regexp = TICKER_PATTERN) symbol: String,
    ): String = text(articleService.getArticlesForTicker(normalizeSymbol(symbol)))

    private fun text(body: Any?): String = body?.let { jsonMapper.writeValueAsString(it) }.orEmpty()
}
