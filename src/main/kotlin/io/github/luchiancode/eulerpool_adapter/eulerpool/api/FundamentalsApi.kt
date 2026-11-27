package io.github.luchiancode.eulerpool_adapter.eulerpool.api

import io.github.luchiancode.eulerpool_adapter.eulerpool.EulerpoolClient
import io.github.luchiancode.eulerpool_adapter.eulerpool.normalizeSymbol
import io.github.luchiancode.eulerpool_adapter.eulerpool.validateLimit
import java.net.URI
import java.security.MessageDigest
import java.util.HexFormat
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Component
import org.springframework.web.server.ResponseStatusException

@Component
internal class FundamentalsApi(private val client: EulerpoolClient) {
    inner class Request(private val uri: URI) {
        val snapshotKey: String
            get() = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(uri.toString().encodeToByteArray()))

        fun fetch(): ResponseEntity<ByteArray> = client.get(uri)
    }

    fun quotesRequest(symbols: List<String?>): Request {
        if (symbols.size !in 1..20) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Provide 1 to 20 ticker symbols.")
        }
        val stocks = symbols.map(::normalizeSymbol).distinct().joinToString(",")
        return Request(client.uri("/market/quotes/latest", query = mapOf("stocks" to stocks)))
    }

    fun ratiosRequest(symbol: String): Request =
        Request(client.uri("/datasets/ratios/{symbol}", mapOf("symbol" to normalizeSymbol(symbol))))

    fun instrumentsRequest(assetClass: String, offset: Int, limit: Int): Request {
        if (offset < 0) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Offset must be non-negative.")
        }
        validateLimit(limit, 250)
        val uri = when (assetClass) {
            "EQUITY" -> client.uri("/equity/list", query = mapOf("offset" to offset, "limit" to limit))
            "ETF" -> client.uri(
                "/etf/list/{start}/{end}",
                mapOf("start" to offset, "end" to offset.toLong() + limit),
            )
            else -> throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Supported asset classes are EQUITY and ETF.")
        }
        return Request(uri)
    }
}
