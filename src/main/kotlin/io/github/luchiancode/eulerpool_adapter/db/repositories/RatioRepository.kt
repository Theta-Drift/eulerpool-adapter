package io.github.luchiancode.eulerpool_adapter.db.repositories

import io.github.luchiancode.eulerpool_adapter.db.entities.Ratio
import org.springframework.data.jpa.repository.JpaRepository

internal interface RatioRepository : JpaRepository<Ratio, Long> {
    fun findFirstBySymbolOrderByFetchedAtDescIdDesc(symbol: String): Ratio?
}
