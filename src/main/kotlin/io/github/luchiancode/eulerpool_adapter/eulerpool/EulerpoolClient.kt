package io.github.luchiancode.eulerpool_adapter.eulerpool

import java.net.URI
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientException
import org.springframework.web.client.RestClientResponseException
import org.springframework.web.server.ResponseStatusException
import org.springframework.web.util.DefaultUriBuilderFactory

@Component
internal class EulerpoolClient(
    builder: RestClient.Builder,
    @Value("\${eulerpool.base-url}") baseUrl: String,
    @param:Value("\${eulerpool.api-key}") private val apiKey: String,
) {
    private val uriFactory = DefaultUriBuilderFactory(baseUrl)
    private val client = builder.build()

    fun get(uri: URI): ResponseEntity<ByteArray> {
        if (apiKey.isBlank()) {
            throw ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "EULERPOOL_API_KEY is not configured.")
        }
        val upstream = try {
            client.get().uri(uri)
                .headers { it.setBearerAuth(apiKey) }
                .accept(MediaType.APPLICATION_JSON)
                .retrieve().toEntity(ByteArray::class.java)
        } catch (error: RestClientResponseException) {
            throw when (error.statusCode.value()) {
                400, 422 -> ResponseStatusException(HttpStatus.BAD_REQUEST, "Eulerpool rejected the request.")
                404 -> ResponseStatusException(HttpStatus.NOT_FOUND, "Eulerpool returned no result for the request.")
                429 -> ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Eulerpool rate limit reached. Try again later.")
                else -> ResponseStatusException(HttpStatus.BAD_GATEWAY, "Eulerpool returned an upstream error.")
            }
        } catch (_: RestClientException) {
            throw ResponseStatusException(HttpStatus.BAD_GATEWAY, "Unable to read the response from Eulerpool.")
        }
        if (!upstream.statusCode.is2xxSuccessful) {
            throw ResponseStatusException(HttpStatus.BAD_GATEWAY, "Eulerpool returned an unexpected response.")
        }
        return ResponseEntity.status(upstream.statusCode)
            .contentType(upstream.headers.contentType ?: MediaType.APPLICATION_JSON)
            .body(upstream.body)
    }

    fun uri(
        path: String,
        pathVariables: Map<String, Any> = emptyMap(),
        query: Map<String, Any> = emptyMap(),
    ): URI = uriFactory.uriString(path).apply {
        query.keys.forEach { queryParam(it, "{$it}") }
    }.build(pathVariables + query)
}
