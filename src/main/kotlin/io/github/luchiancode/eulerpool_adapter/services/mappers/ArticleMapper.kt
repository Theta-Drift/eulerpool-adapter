package io.github.luchiancode.eulerpool_adapter.services.mappers

import io.github.luchiancode.eulerpool_adapter.clients.dto.RssArticleDto
import io.github.luchiancode.eulerpool_adapter.domain.EPArticle
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

internal fun RssArticleDto.toArticle(): EPArticle? {
    return EPArticle(
        guid = listOf(guid, link, title).firstOrNull { !it.isNullOrEmpty() } ?: return null,
        pubDate = pubDate?.let {
            runCatching { ZonedDateTime.parse(it, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant() }.getOrNull()
        } ?: return null,
        title = title?.takeIf(String::isNotEmpty) ?: return null,
        description = description?.takeIf(String::isNotEmpty) ?: return null,
        link = link?.takeIf(String::isNotEmpty),
        category = category?.takeIf(String::isNotEmpty),
    )
}
