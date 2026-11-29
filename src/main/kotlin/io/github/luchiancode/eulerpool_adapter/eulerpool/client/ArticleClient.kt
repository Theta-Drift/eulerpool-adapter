package io.github.luchiancode.eulerpool_adapter.eulerpool.client

import io.github.luchiancode.eulerpool_adapter.eulerpool.dtos.ArticleDto
import io.github.luchiancode.eulerpool_adapter.eulerpool.dtos.TickerArticleDto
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
        const val LATEST_ARTICLES_FEED = "/eulerpool-news/feed.xml"
        const val MARKET_ARTICLES = "/datasets/news?limit={limit}"
        const val TICKER_ARTICLES = "/research/news/{symbol}"
    }

    fun getLatestArticlesFeed(): String? = restClient.get()
        .uri(LATEST_ARTICLES_FEED)
        .accept(MediaType.APPLICATION_XML, MediaType.TEXT_XML, MediaType.ALL)
        .retrieve()
        .body(String::class.java)

    fun getArticles(limit: Int): ArticleDto? =
        restClient.get().uri(MARKET_ARTICLES, limit).retrieve().body(ArticleDto::class.java)

    fun getArticlesForTicker(symbol: String): List<TickerArticleDto>? =
        restClient.get().uri(TICKER_ARTICLES, symbol).retrieve().body<List<TickerArticleDto>>()
}
