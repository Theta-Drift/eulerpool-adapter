package io.github.luchiancode.eulerpool_adapter.clients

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
            .defaultHeaders {
                if (apiKey.isNotBlank()) it.setBearerAuth(apiKey)
                it.accept = listOf(MediaType.APPLICATION_JSON)
            }
            .defaultStatusHandler({ !it.is2xxSuccessful }) { _, response ->
                val status = when (response.statusCode.value()) {
                    400, 422 -> HttpStatus.BAD_REQUEST
                    404 -> HttpStatus.NOT_FOUND
                    429 -> HttpStatus.SERVICE_UNAVAILABLE
                    else -> HttpStatus.BAD_GATEWAY
                }
                throw ResponseStatusException(status, "Eulerpool returned HTTP ${response.statusCode.value()}.")
            }
            .build()
    }
}
