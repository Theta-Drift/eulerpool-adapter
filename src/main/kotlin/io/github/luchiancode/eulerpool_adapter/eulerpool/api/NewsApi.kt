package io.github.luchiancode.eulerpool_adapter.eulerpool.api

import io.github.luchiancode.eulerpool_adapter.eulerpool.EulerpoolClient
import io.github.luchiancode.eulerpool_adapter.eulerpool.normalizeSymbol
import io.github.luchiancode.eulerpool_adapter.eulerpool.validateLimit
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Component

@Component
internal class NewsApi(private val client: EulerpoolClient) {
    fun marketNews(limit: Int): ResponseEntity<ByteArray> {
        validateLimit(limit, 1000)
        val uri = client.uri("/datasets/news", query = mapOf("limit" to limit))
        return client.get(uri)
    }

    fun tickerNews(symbol: String): ResponseEntity<ByteArray> {
        val uri = client.uri("/research/news/{symbol}", mapOf("symbol" to normalizeSymbol(symbol)))
        return client.get(uri)
    }
}
