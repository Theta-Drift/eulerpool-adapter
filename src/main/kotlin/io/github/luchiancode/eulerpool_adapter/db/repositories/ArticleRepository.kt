package io.github.luchiancode.eulerpool_adapter.db.repositories

import io.github.luchiancode.eulerpool_adapter.db.entities.Article
import java.time.Instant
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository

internal interface ArticleRepository : JpaRepository<Article, Long> {
    fun existsByGuidAndPubDate(guid: String, pubDate: Instant): Boolean

    fun findAllByOrderByPubDateDescIdDesc(pageable: Pageable): List<Article>
}
