package io.github.luchiancode.eulerpool_adapter.db.repositories

import io.github.luchiancode.eulerpool_adapter.db.entities.AssetClass
import io.github.luchiancode.eulerpool_adapter.db.entities.Instrument
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.transaction.annotation.Transactional

internal interface InstrumentRepository : JpaRepository<Instrument, Long> {
    fun findAllByOrderByIdentifierAsc(pageable: Pageable): Page<Instrument>

    fun findByAssetClassOrderByIdentifierAsc(assetClass: AssetClass, pageable: Pageable): Page<Instrument>

    @Modifying
    @Transactional
    @Query(
        value = """
            INSERT INTO instruments (asset_class, identifier, isin, ticker, name, sector, wkn)
            VALUES (:assetClass, :identifier, :isin, :ticker, :name, :sector, :wkn)
            ON CONFLICT (asset_class, identifier) DO UPDATE SET
                isin = EXCLUDED.isin,
                ticker = EXCLUDED.ticker,
                name = EXCLUDED.name,
                sector = EXCLUDED.sector,
                wkn = EXCLUDED.wkn
        """,
        nativeQuery = true,
    )
    fun upsert(
        @Param("assetClass") assetClass: String,
        @Param("identifier") identifier: String,
        @Param("isin") isin: String?,
        @Param("ticker") ticker: String?,
        @Param("name") name: String?,
        @Param("sector") sector: String?,
        @Param("wkn") wkn: String?,
    )
}
