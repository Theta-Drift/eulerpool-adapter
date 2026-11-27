package io.github.luchiancode.eulerpool_adapter.api.rest

import io.github.luchiancode.eulerpool_adapter.eulerpool.api.NewsApi
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException

@RestController
internal class NewsController(private val news: NewsApi) {
    @GetMapping("/news")
    fun marketNews(
        @RequestParam(defaultValue = "25") limit: Int,
        @RequestParam(required = false) query: String?,
    ) = if (query == null) {
        news.marketNews(limit)
    } else {
        throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Eulerpool's market news feed does not support keyword search.")
    }

    @GetMapping("/tickers/{symbol}/news")
    fun tickerNews(@PathVariable symbol: String) = news.tickerNews(symbol)
}
