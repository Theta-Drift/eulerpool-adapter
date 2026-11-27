package io.github.luchiancode.eulerpool_adapter.eulerpool

import io.github.luchiancode.eulerpool_adapter.eulerpool.api.FundamentalsApi
import io.github.luchiancode.eulerpool_adapter.eulerpool.api.NewsApi
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.test.web.client.MockRestServiceServer
import org.springframework.test.web.client.match.MockRestRequestMatchers.header
import org.springframework.test.web.client.match.MockRestRequestMatchers.method
import org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo
import org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess
import org.springframework.web.client.RestClient
import org.springframework.web.server.ResponseStatusException
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

internal class EulerpoolApiTests {
    private val builder = RestClient.builder()
    private val upstream = MockRestServiceServer.bindTo(builder).build()
    private val client = EulerpoolClient(builder, "https://eulerpool.test/api/1", "test-key")
    private val fundamentals = FundamentalsApi(client)
    private val news = NewsApi(client)

    @AfterEach
    fun verifyRequests() = upstream.verify()

    @Test
    fun `quotes normalize and deduplicate tickers in one request`() {
        val payload = """{"AAPL":{"price":180.12,"providerField":true},"BRK.B":{"price":470.01}}"""
        expect("/market/quotes/latest?stocks=AAPL%2CBRK.B", payload)

        val quotes = fundamentals.quotesRequest(listOf(" aapl ", "BRK.B", "AAPL")).fetch()

        assertContentEquals(payload.encodeToByteArray(), quotes.body)
    }

    @Test
    fun `empty quote batch cannot fetch unfiltered quotes`() {
        val error = assertFailsWith<ResponseStatusException> { fundamentals.quotesRequest(emptyList()).fetch() }

        assertEquals(HttpStatus.BAD_REQUEST, error.statusCode)
    }

    @Test
    fun `news preserves the provider payload and content type`() {
        val marketNews = """{ "items": [{"title":"Market update"}] }"""
        val tickerNews = """[{ "headline": "Café opens", "new_field": null }]"""
        expect("/datasets/news?limit=3", marketNews)
        expect("/research/news/AAPL", tickerNews)

        assertContentEquals(marketNews.encodeToByteArray(), news.marketNews(3).body)
        val response = news.tickerNews("aapl")
        assertContentEquals(tickerNews.encodeToByteArray(), response.body)
        assertEquals(MediaType.APPLICATION_JSON, response.headers.contentType)
    }

    private fun expect(path: String, body: String) {
        upstream.expect(requestTo("https://eulerpool.test/api/1$path"))
            .andExpect(method(HttpMethod.GET))
            .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer test-key"))
            .andRespond(withSuccess(body.encodeToByteArray(), MediaType.APPLICATION_JSON))
    }
}
