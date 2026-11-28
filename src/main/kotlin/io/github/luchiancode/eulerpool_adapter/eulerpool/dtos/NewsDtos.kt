package io.github.luchiancode.eulerpool_adapter.eulerpool.dtos

internal data class MarketNewsDto(
    val items: List<MarketNewsItemDto>? = null,
)

internal data class MarketNewsItemDto(
    val title: String? = null,
    val text: String? = null,
    val publisher: String? = null,
    val site: String? = null,
    val url: String? = null,
    val publishedDate: String? = null,
    val image: String? = null,
)

internal data class NewsArticleDto(
    val headline: String? = null,
    val summary: String? = null,
    val source: String? = null,
    val url: String? = null,
    val datetime: String? = null,
    val category: String? = null,
    val image: String? = null,
)
