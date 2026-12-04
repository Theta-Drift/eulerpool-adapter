package io.github.luchiancode.eulerpool_adapter.clients

import io.github.luchiancode.eulerpool_adapter.clients.dto.MarketArticlesDto
import io.github.luchiancode.eulerpool_adapter.clients.dto.TickerArticleDto
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import org.springframework.web.client.body

@Component
internal class ArticleClient(
    @param:Qualifier("eulerpoolClient") private val restClient: RestClient,
) {
    private companion object {
        const val LATEST_ARTICLES_FEED = "/eulerpool-news/feed.xml?language=en"
        const val MARKET_ARTICLES = "/datasets/news?limit={limit}"
        const val TICKER_ARTICLES = "/research/news/{symbol}"
    }

    fun getLatestArticlesFeed(): String? = restClient.get()
        .uri(LATEST_ARTICLES_FEED)
        .accept(MediaType.APPLICATION_XML, MediaType.TEXT_XML, MediaType.ALL)
        .retrieve()
        .body(String::class.java)

    fun getArticles(limit: Int): MarketArticlesDto? =
        restClient.get().uri(MARKET_ARTICLES, limit).retrieve().body(MarketArticlesDto::class.java)

    fun getArticlesForTicker(symbol: String): List<TickerArticleDto>? =
        restClient.get().uri(TICKER_ARTICLES, symbol).retrieve().body<List<TickerArticleDto>>()
}
