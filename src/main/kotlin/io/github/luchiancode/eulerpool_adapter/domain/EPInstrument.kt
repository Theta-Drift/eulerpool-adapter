package io.github.luchiancode.eulerpool_adapter.domain

import com.fasterxml.jackson.annotation.JsonIgnore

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
    @get:JsonIgnore
    val id: Long? = null,
)
