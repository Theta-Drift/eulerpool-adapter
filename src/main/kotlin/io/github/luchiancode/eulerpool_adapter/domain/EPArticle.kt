package io.github.luchiancode.eulerpool_adapter.domain

import com.fasterxml.jackson.annotation.JsonIgnore
import java.time.Instant

enum class ArticleProcessingStatus {
    PENDING,
    IN_PROGRESS,
    PROCESSED,
    FAILED,
    NO_OP,
}

data class EPArticle(
    val guid: String,
    val pubDate: Instant,
    val title: String,
    val description: String,
    val link: String? = null,
    val category: String? = null,
    var status: ArticleProcessingStatus = ArticleProcessingStatus.PENDING,
    @get:JsonIgnore
    val id: Long? = null,
)
