package io.github.luchiancode.eulerpool_adapter.service.article

import io.github.luchiancode.eulerpool_adapter.db.entities.Article
import io.github.luchiancode.eulerpool_adapter.db.repositories.ArticleRepository
import io.github.luchiancode.eulerpool_adapter.eulerpool.client.ArticleClient
import io.github.luchiancode.eulerpool_adapter.mappers.toArticle
import java.time.Instant
import org.slf4j.LoggerFactory
import org.springframework.dao.DataAccessException
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service

@Service
internal class ArticleService(
    private val articleClient: ArticleClient,
    private val rssFeedParser: RssFeedParser,
    private val articleRepository: ArticleRepository,
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    fun getLatestArticles(limit: Int): List<Article> {
        val fetchedAt = Instant.now()
        val xml = articleClient.getLatestArticlesFeed()
        val articles = xml?.let(rssFeedParser::parseArticles).orEmpty()
            .mapNotNull { it.toArticle(fetchedAt) }
            .distinctBy { it.guid to it.pubDate }
            .sortedByDescending { it.pubDate }

        for (article in articles) {
            val exists = try {
                articleRepository.existsByGuidAndPubDate(article.guid, article.pubDate)
            } catch (_: DataAccessException) {
                logger.warn("Unable to check article {}", article.guid)
                false
            }
            if (!exists) {
                try {
                    articleRepository.save(article)
                } catch (_: DataAccessException) {
                    logger.warn("Unable to save article {}", article.guid)
                }
            }
        }

        return try {
            articleRepository.findAllByOrderByPubDateDescIdDesc(PageRequest.of(0, limit))
        } catch (_: DataAccessException) {
            logger.warn("Unable to read latest articles")
            emptyList()
        }
    }

    fun getArticles(limit: Int) = articleClient.getArticles(limit)

    fun getArticlesForTicker(symbol: String) = articleClient.getArticlesForTicker(symbol)
}
