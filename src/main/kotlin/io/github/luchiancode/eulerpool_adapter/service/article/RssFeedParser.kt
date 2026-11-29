package io.github.luchiancode.eulerpool_adapter.service.article

import io.github.luchiancode.eulerpool_adapter.eulerpool.dtos.RssArticleDto
import java.io.StringReader
import javax.xml.stream.XMLInputFactory
import javax.xml.stream.XMLStreamConstants
import org.springframework.stereotype.Component

@Component
internal class RssFeedParser {
    private companion object {
        val BLOCK_BREAK_REGEX = Regex("(?i)<br\\s*/?>|</(p|h[1-6]|div|li|blockquote|section|article|tr)>")
        val TAG_REGEX = Regex("<[^>]+>")
        val NUMERIC_ENTITY_REGEX = Regex("&#(x?[0-9a-fA-F]+);")
    }

    fun parseArticles(xml: String): List<RssArticleDto> {
        val factory = XMLInputFactory.newInstance().apply {
            setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false)
            setProperty(XMLInputFactory.SUPPORT_DTD, false)
        }
        val reader = factory.createXMLStreamReader(StringReader(xml))
        val articles = mutableListOf<RssArticleDto>()

        var inItem = false
        var guid: String? = null
        var pubDate: String? = null
        var title: String? = null
        var description: String? = null
        var link: String? = null
        var category: String? = null

        try {
            while (reader.hasNext()) {
                when (reader.next()) {
                    XMLStreamConstants.START_ELEMENT -> {
                        val name = reader.localName
                        if (!inItem) {
                            if (name == "item") {
                                inItem = true
                                guid = null
                                pubDate = null
                                title = null
                                description = null
                                link = null
                                category = null
                            }
                        } else if (reader.namespaceURI.isNullOrEmpty()) {
                            when (name) {
                                "guid" -> guid = reader.elementText.trim()
                                "pubDate" -> pubDate = reader.elementText.trim()
                                "title" -> title = reader.elementText.trim()
                                "description" -> description = htmlToText(reader.elementText)
                                "link" -> link = reader.elementText.trim()
                                "category" -> category = reader.elementText.trim()
                            }
                        }
                    }
                    XMLStreamConstants.END_ELEMENT -> {
                        if (inItem && reader.localName == "item" && reader.namespaceURI.isNullOrEmpty()) {
                            inItem = false
                            articles.add(
                                RssArticleDto(
                                    guid = guid,
                                    pubDate = pubDate,
                                    title = title,
                                    description = description,
                                    link = link,
                                    category = category,
                                ),
                            )
                        }
                    }
                }
            }
        } finally {
            reader.close()
        }
        return articles
    }

    internal fun htmlToText(html: String): String = html
        .replace(BLOCK_BREAK_REGEX, "\n")
        .replace(TAG_REGEX, "")
        .let(::decodeHtmlEntities)
        .lineSequence()
        .map(String::trim)
        .filter(String::isNotEmpty)
        .joinToString("\n\n")

    private fun decodeHtmlEntities(text: String): String = text
        .replace("&nbsp;", " ")
        .replace("&quot;", "\"")
        .replace("&apos;", "'")
        .replace("&#39;", "'")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace(NUMERIC_ENTITY_REGEX) { match ->
            val token = match.groupValues[1]
            val codePoint = if (token.startsWith("x", ignoreCase = true)) {
                token.substring(1).toIntOrNull(16)
            } else {
                token.toIntOrNull(10)
            }
            if (codePoint != null && Character.isValidCodePoint(codePoint)) {
                String(Character.toChars(codePoint))
            } else {
                match.value
            }
        }
        .replace("&amp;", "&")
}
