package io.github.luchiancode.eulerpool_adapter.eulerpool.client

import io.github.luchiancode.eulerpool_adapter.eulerpool.dtos.MarketNewsDto
import io.github.luchiancode.eulerpool_adapter.eulerpool.dtos.NewsArticleDto
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import org.springframework.web.client.body

@Component
internal class NewsClient(
    @param:Qualifier("eulerpoolClient") private val restClient: RestClient,
) {
    private companion object {
        const val MARKET_NEWS = "/datasets/news?limit={limit}"
        const val TICKER_NEWS = "/research/news/{symbol}"
    }

    fun getMarketNews(limit: Int): MarketNewsDto? =
        restClient.get().uri(MARKET_NEWS, limit).retrieve().body(MarketNewsDto::class.java)

    fun getTickerNews(symbol: String): List<NewsArticleDto>? =
        restClient.get().uri(TICKER_NEWS, symbol).retrieve().body<List<NewsArticleDto>>()
}
