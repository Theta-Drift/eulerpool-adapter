package io.github.luchiancode.eulerpool_adapter.eulerpool.dtos

internal data class MarketNewsDto(
    val items: List<NewsArticleDto>? = null,
)

internal data class NewsArticleDto(
    val headline: String? = null,
    val title: String? = null,
    val summary: String? = null,
    val source: String? = null,
    val url: String? = null,
    val datetime: String? = null,
    val category: String? = null,
    val image: String? = null,
)
