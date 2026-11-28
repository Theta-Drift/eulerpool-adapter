package io.github.luchiancode.eulerpool_adapter.db.repositories

import io.github.luchiancode.eulerpool_adapter.db.entities.Quote
import org.springframework.data.jpa.repository.JpaRepository

internal interface QuoteRepository : JpaRepository<Quote, Long> {
    fun findFirstBySymbolOrderByFetchedAtDescIdDesc(symbol: String): Quote?
}
