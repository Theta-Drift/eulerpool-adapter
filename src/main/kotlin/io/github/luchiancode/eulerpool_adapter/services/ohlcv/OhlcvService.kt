package io.github.luchiancode.eulerpool_adapter.services.ohlcv

import io.github.luchiancode.eulerpool_adapter.clients.OhlcvClient
import io.github.luchiancode.eulerpool_adapter.domain.EPOhlcv
import io.github.luchiancode.eulerpool_adapter.services.mappers.toOhlcvList
import java.time.Instant
import org.springframework.stereotype.Service

@Service("eulerpoolOhlcvService")
class OhlcvService internal constructor(
    private val ohlcvClient: OhlcvClient,
) {
    fun getOhlcv(symbol: String, from: Instant, to: Instant): List<EPOhlcv> =
        ohlcvClient.getOhlcv(symbol, from.epochSecond, to.epochSecond)
            ?.toOhlcvList(symbol)
            .orEmpty()
}
