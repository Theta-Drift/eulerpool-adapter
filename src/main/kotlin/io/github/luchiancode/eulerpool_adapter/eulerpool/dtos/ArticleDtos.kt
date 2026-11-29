package io.github.luchiancode.eulerpool_adapter.eulerpool.dtos

internal data class ArticleDto(
    val items: List<ArticleItemDto>? = null,
)

internal data class ArticleItemDto(
    val title: String? = null,
    val text: String? = null,
    val publisher: String? = null,
    val site: String? = null,
    val url: String? = null,
    val publishedDate: String? = null,
    val image: String? = null,
)

internal data class TickerArticleDto(
    val headline: String? = null,
    val summary: String? = null,
    val source: String? = null,
    val url: String? = null,
    val datetime: String? = null,
    val category: String? = null,
    val image: String? = null,
)

internal data class RssArticleDto(
    val guid: String? = null,
    val pubDate: String? = null,
    val title: String? = null,
    val description: String? = null,
    val link: String? = null,
    val category: String? = null,
)

