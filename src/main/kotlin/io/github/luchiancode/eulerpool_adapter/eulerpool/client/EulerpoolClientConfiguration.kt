package io.github.luchiancode.eulerpool_adapter.eulerpool.client

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.env.Environment
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.client.RestClient
import org.springframework.web.server.ResponseStatusException

@Configuration(proxyBeanMethods = false)
internal class EulerpoolClientConfiguration {
    @Bean
    fun eulerpoolClient(builder: RestClient.Builder, environment: Environment): RestClient {
        val baseUrl = environment.getRequiredProperty("eulerpool.base-url").trimEnd('/')
        val apiKey = environment.getProperty("eulerpool.api-key", "")
        return builder.baseUrl(baseUrl)
            .requestInitializer {
                if (apiKey.isBlank()) {
                    throw ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "EULERPOOL_API_KEY is not configured.")
                }
            }
            .defaultHeaders {
                it.setBearerAuth(apiKey)
                it.accept = listOf(MediaType.APPLICATION_JSON)
            }
            .defaultStatusHandler({ !it.is2xxSuccessful }) { _, response ->
                throw when (response.statusCode.value()) {
                    400, 422 -> ResponseStatusException(HttpStatus.BAD_REQUEST, "Eulerpool rejected the request.")
                    404 -> ResponseStatusException(HttpStatus.NOT_FOUND, "Eulerpool returned no result for the request.")
                    429 -> ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Eulerpool rate limit reached. Try again later.")
                    else -> ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        if (response.statusCode.isError) "Eulerpool returned an upstream error."
                        else "Eulerpool returned an unexpected response.",
                    )
                }
            }
            .build()
    }
}
