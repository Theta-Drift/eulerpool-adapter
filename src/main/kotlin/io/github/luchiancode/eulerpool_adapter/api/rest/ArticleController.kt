package io.github.luchiancode.eulerpool_adapter.api.rest

import io.github.luchiancode.eulerpool_adapter.api.TICKER_PATTERN
import io.github.luchiancode.eulerpool_adapter.api.normalizeSymbol
import io.github.luchiancode.eulerpool_adapter.service.article.ArticleService
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.Pattern
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
internal class ArticleController(private val articleService: ArticleService) {
    @GetMapping("/articles")
    fun marketArticles(
        @RequestParam(defaultValue = "25") @Min(1) @Max(1000) limit: Int,
    ) = articleService.getArticles(limit)

    @GetMapping("/articles/latest")
    fun latestArticles(
        @RequestParam(defaultValue = "1") @Min(1) @Max(20) limit: Int,
    ) = articleService.getLatestArticles(limit)

    @GetMapping("/tickers/{symbol}/articles")
    fun tickerArticles(
        @PathVariable @Pattern(regexp = TICKER_PATTERN) symbol: String,
    ) = articleService.getArticlesForTicker(normalizeSymbol(symbol))
}

