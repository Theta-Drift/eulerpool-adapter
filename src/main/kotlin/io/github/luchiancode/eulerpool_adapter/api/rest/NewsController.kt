package io.github.luchiancode.eulerpool_adapter.api.rest

import io.github.luchiancode.eulerpool_adapter.api.TICKER_PATTERN
import io.github.luchiancode.eulerpool_adapter.api.normalizeSymbol
import io.github.luchiancode.eulerpool_adapter.eulerpool.client.NewsClient
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.Pattern
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
internal class NewsController(private val newsClient: NewsClient) {
    @GetMapping("/news")
    fun marketNews(
        @RequestParam(defaultValue = "25") @Min(1) @Max(1000) limit: Int,
    ) = newsClient.getMarketNews(limit)

    @GetMapping("/tickers/{symbol}/news")
    fun tickerNews(
        @PathVariable @Pattern(regexp = TICKER_PATTERN) symbol: String,
    ) = newsClient.getTickerNews(normalizeSymbol(symbol))
}
