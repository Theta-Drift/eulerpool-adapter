package io.github.luchiancode.eulerpool_adapter.mappers

import io.github.luchiancode.eulerpool_adapter.db.entities.Article
import io.github.luchiancode.eulerpool_adapter.eulerpool.dtos.RssArticleDto
import java.time.Instant
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

internal fun RssArticleDto.toArticle(fetchedAt: Instant): Article? {
    val cleanGuid = guid?.trim()?.takeIf(String::isNotEmpty) ?: return null
    val parsedPubDate = parsePubDate(pubDate) ?: return null
    val cleanTitle = title?.trim()?.takeIf(String::isNotEmpty) ?: return null
    val cleanDescription = description?.trim()?.takeIf(String::isNotEmpty) ?: return null

    return Article(
        guid = cleanGuid,
        pubDate = parsedPubDate,
        title = cleanTitle,
        description = cleanDescription,
        link = link?.trim()?.takeIf(String::isNotEmpty),
        category = category?.trim()?.takeIf(String::isNotEmpty),
        fetchedAt = fetchedAt,
    )
}

private fun parsePubDate(value: String?): Instant? {
    val trimmed = value?.trim()?.takeIf(String::isNotEmpty) ?: return null
    return runCatching { ZonedDateTime.parse(trimmed, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant() }
        .recoverCatching { Instant.parse(trimmed) }
        .getOrNull()
}
