package io.github.luchiancode.eulerpool_adapter.service

import io.github.luchiancode.eulerpool_adapter.db.fundamentals.FundamentalsStore
import java.security.MessageDigest
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.HexFormat
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit.SECONDS
import java.util.concurrent.atomic.AtomicInteger
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.restclient.test.autoconfigure.AutoConfigureMockRestServiceServer
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.client.ExpectedCount.twice
import org.springframework.test.web.client.MockRestServiceServer
import org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo
import org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.NONE,
    properties = [
        "spring.datasource.url=jdbc:h2:mem:fundamentals;MODE=PostgreSQL;" +
            "INIT=CREATE DOMAIN IF NOT EXISTS TIMESTAMPTZ AS TIMESTAMP WITH TIME ZONE",
        "spring.ai.mcp.server.enabled=false",
        "eulerpool.base-url=https://eulerpool.test/api/1",
        "eulerpool.api-key=test-key",
    ],
)
@ActiveProfiles("postgres")
@AutoConfigureMockRestServiceServer
internal class FundamentalsServiceTests @Autowired constructor(
    private val fundamentals: FundamentalsService,
    private val store: FundamentalsStore,
    private val upstream: MockRestServiceServer,
) {
    @Test
    fun `expired snapshot is replaced and subsequent requests reuse the replacement`() {
        val url = "https://eulerpool.test/api/1/datasets/ratios/MSFT"
        val key = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(url.encodeToByteArray()))
        store.save(
            key,
            MediaType.APPLICATION_JSON_VALUE,
            """{"priceToEarnings":20}""".encodeToByteArray(),
            OffsetDateTime.now(ZoneOffset.UTC).minusMinutes(3),
        )
        val fresh = """{"priceToEarnings":22}"""
        upstream.expect(requestTo(url)).andRespond(withSuccess(fresh, MediaType.APPLICATION_JSON))

        assertEquals(fresh, fundamentals.ratios("MSFT").body?.decodeToString())
        assertEquals(fresh, fundamentals.ratios("MSFT").body?.decodeToString())
        upstream.verify()
    }

    @Test
    fun `store keeps the newer snapshot when an older fetch finishes late`() {
        val olderFetchStarted = CountDownLatch(1)
        val releaseOlderFetch = CountDownLatch(1)
        val requests = AtomicInteger()
        upstream.expect(twice(), requestTo("https://eulerpool.test/api/1/datasets/ratios/AAPL"))
            .andRespond { request ->
                val body = if (requests.incrementAndGet() == 1) {
                    olderFetchStarted.countDown()
                    assertTrue(releaseOlderFetch.await(10, SECONDS))
                    """{"priceToEarnings":20}"""
                } else {
                    """{"priceToEarnings":22}"""
                }
                withSuccess(body, MediaType.APPLICATION_JSON).createResponse(request)
            }

        Executors.newSingleThreadExecutor().use { executor ->
            val olderRequest = executor.submit<ResponseEntity<ByteArray>> {
                fundamentals.ratios("AAPL")
            }
            try {
                assertTrue(olderFetchStarted.await(10, SECONDS))
                fundamentals.ratios("AAPL")
            } finally {
                releaseOlderFetch.countDown()
            }
            olderRequest.get(10, SECONDS)
        }

        val saved = fundamentals.ratios("AAPL")
        assertEquals("""{"priceToEarnings":22}""", saved.body?.decodeToString())
        assertEquals(MediaType.APPLICATION_JSON, saved.headers.contentType)
        upstream.verify()
    }
}
