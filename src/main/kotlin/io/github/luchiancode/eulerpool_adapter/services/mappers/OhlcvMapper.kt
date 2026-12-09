package io.github.luchiancode.eulerpool_adapter.services.mappers

import io.github.luchiancode.eulerpool_adapter.clients.dto.OhlcvDto
import io.github.luchiancode.eulerpool_adapter.domain.EPOhlcv
import java.time.Instant

internal fun OhlcvDto.toOhlcvList(symbol: String): List<EPOhlcv> {
    val timestamps = t ?: return emptyList()
    val opens = o ?: return emptyList()
    val highs = h ?: return emptyList()
    val lows = l ?: return emptyList()
    val closes = c ?: return emptyList()

    val count = minOf(timestamps.size, opens.size, highs.size, lows.size, closes.size)
    if (count == 0) return emptyList()

    val byTimestamp = LinkedHashMap<Instant, EPOhlcv>(count)
    for (i in 0 until count) {
        val rawTimestamp = timestamps[i] ?: continue
        val open = opens[i] ?: continue
        val high = highs[i] ?: continue
        val low = lows[i] ?: continue
        val close = closes[i] ?: continue
        val timestamp = Instant.ofEpochSecond(rawTimestamp)

        byTimestamp[timestamp] = EPOhlcv(
            symbol = symbol,
            timestamp = timestamp,
            open = open,
            high = high,
            low = low,
            close = close,
            volume = v?.getOrNull(i),
        )
    }

    return byTimestamp.values.sortedBy { it.timestamp }
}
