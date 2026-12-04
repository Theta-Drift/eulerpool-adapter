package io.github.luchiancode.eulerpool_adapter.services.article

import io.github.luchiancode.eulerpool_adapter.clients.ArticleClient
import io.github.luchiancode.eulerpool_adapter.domain.EPArticle
import io.github.luchiancode.eulerpool_adapter.services.helpers.RssFeedParser
import io.github.luchiancode.eulerpool_adapter.services.mappers.toArticle
import org.springframework.stereotype.Service

@Service("eulerpoolArticleService")
class ArticleService internal constructor(
    private val articleClient: ArticleClient,
    private val rssFeedParser: RssFeedParser,
) {
    fun getLatestArticles(): List<EPArticle> =
        articleClient.getLatestArticlesFeed()
            ?.let(rssFeedParser::parseArticles)
            .orEmpty()
            .mapNotNull { it.toArticle() }
            .distinctBy { it.guid to it.pubDate }
            .sortedByDescending { it.pubDate }

    fun getArticles(limit: Int) = articleClient.getArticles(limit)

    fun getArticlesForTicker(symbol: String) = articleClient.getArticlesForTicker(symbol)
}
