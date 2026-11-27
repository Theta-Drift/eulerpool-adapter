package io.github.luchiancode.eulerpool_adapter.service

import io.github.luchiancode.eulerpool_adapter.db.fundamentals.FundamentalsRepository
import io.github.luchiancode.eulerpool_adapter.db.fundamentals.FundamentalsStore
import io.github.luchiancode.eulerpool_adapter.eulerpool.api.FundamentalsApi
import java.time.OffsetDateTime
import java.time.ZoneOffset
import org.slf4j.LoggerFactory
import org.springframework.dao.DataAccessException
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException

@Service
internal class FundamentalsService(
    private val api: FundamentalsApi,
    private val repository: FundamentalsRepository?,
    private val store: FundamentalsStore?,
) {
    private val logger = LoggerFactory.getLogger(FundamentalsService::class.java)

    fun quotes(symbols: List<String?>): ResponseEntity<ByteArray> = get(api.quotesRequest(symbols))

    fun ratios(symbol: String): ResponseEntity<ByteArray> = get(api.ratiosRequest(symbol))

    fun instruments(assetClass: String, offset: Int, limit: Int): ResponseEntity<ByteArray> =
        get(api.instrumentsRequest(assetClass, offset, limit))

    private fun get(request: FundamentalsApi.Request): ResponseEntity<ByteArray> {
        val snapshots = repository ?: return request.fetch()
        val snapshotStore = checkNotNull(store)
        val key = request.snapshotKey
        val startedAt = OffsetDateTime.now(ZoneOffset.UTC)
        val saved = accessDatabase {
            snapshots.findLatestByRequestKeyAndFetchedAtAfter(key, startedAt.minusMinutes(2))
        }
        if (saved != null) {
            return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(saved.contentType))
                .body(saved.payload)
        }

        val response = request.fetch()
        val payload = response.body
        if (response.statusCode == HttpStatus.OK && payload != null) {
            val contentType = (response.headers.contentType ?: MediaType.APPLICATION_JSON).toString()
            accessDatabase {
                try {
                    snapshotStore.save(key, contentType, payload, startedAt)
                } catch (_: DataIntegrityViolationException) {
                    // A concurrent request may have inserted the row. Retry in a fresh transaction.
                    logger.warn("Integrity violation while saving fundamentals snapshot {}. Retrying.", key)
                    snapshotStore.save(key, contentType, payload, startedAt)
                }
            }
        }
        return response
    }

    private fun <T> accessDatabase(operation: () -> T): T = try {
        operation()
    } catch (error: DataAccessException) {
        throw ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Unable to access the PostgreSQL store.", error)
    }
}
