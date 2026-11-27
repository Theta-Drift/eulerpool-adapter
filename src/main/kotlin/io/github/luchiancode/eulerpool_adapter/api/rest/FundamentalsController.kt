package io.github.luchiancode.eulerpool_adapter.api.rest

import io.github.luchiancode.eulerpool_adapter.service.FundamentalsService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
internal class FundamentalsController(private val fundamentals: FundamentalsService) {
    @GetMapping("/quotes")
    fun quotes(@RequestParam symbols: List<String>) = fundamentals.quotes(symbols)

    @GetMapping("/ratios/{symbol}")
    fun ratios(@PathVariable symbol: String) = fundamentals.ratios(symbol)

    @GetMapping("/instruments")
    fun instruments(
        @RequestParam(defaultValue = "EQUITY") assetClass: String,
        @RequestParam(defaultValue = "0") offset: Int,
        @RequestParam(defaultValue = "250") limit: Int,
    ) = fundamentals.instruments(assetClass, offset, limit)
}
