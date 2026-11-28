package io.github.luchiancode.eulerpool_adapter.db.entities

import com.fasterxml.jackson.annotation.JsonIgnore
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint

internal enum class AssetClass {
    EQUITY,
    ETF,
}

@Entity
@Table(name = "instruments", uniqueConstraints = [UniqueConstraint(columnNames = ["asset_class", "identifier"])])
internal class Instrument(
    @Enumerated(EnumType.STRING) val assetClass: AssetClass,
    val identifier: String,
    val isin: String?,
    val ticker: String? = null,
    val name: String? = null,
    val sector: String? = null,
    val wkn: String? = null,
    @get:JsonIgnore
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) val id: Long? = null,
)
