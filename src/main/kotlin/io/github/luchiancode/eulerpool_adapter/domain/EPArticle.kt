package io.github.luchiancode.eulerpool_adapter.domain

import java.time.Instant

data class EPArticle(
    val guid: String,
    val pubDate: Instant,
    val title: String,
    val description: String,
    val link: String? = null,
    val category: String? = null,
)
