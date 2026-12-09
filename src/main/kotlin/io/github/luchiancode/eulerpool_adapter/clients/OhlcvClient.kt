package io.github.luchiancode.eulerpool_adapter.clients

import io.github.luchiancode.eulerpool_adapter.clients.dto.OhlcvDto
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient

@Component
internal class OhlcvClient(
    @param:Qualifier("eulerpoolClient") private val restClient: RestClient,
) {
    private companion object {
        const val OHLCV = "/charting/ohlcv/{identifier}?resolution=D&from={from}&to={to}"
    }

    fun getOhlcv(identifier: String, from: Long, to: Long): OhlcvDto? =
        restClient.get().uri(OHLCV, identifier, from, to).retrieve().body(OhlcvDto::class.java)
}
