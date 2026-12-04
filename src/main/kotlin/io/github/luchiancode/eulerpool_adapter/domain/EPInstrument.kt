package io.github.luchiancode.eulerpool_adapter.domain

enum class AssetClass {
    EQUITY,
    ETF,
}

data class EPInstrument(
    val assetClass: AssetClass,
    val identifier: String,
    val isin: String?,
    val ticker: String? = null,
    val name: String? = null,
    val sector: String? = null,
    val wkn: String? = null,
)
