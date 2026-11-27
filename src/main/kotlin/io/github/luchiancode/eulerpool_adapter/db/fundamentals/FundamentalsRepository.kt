package io.github.luchiancode.eulerpool_adapter.db.fundamentals

import io.github.luchiancode.eulerpool_adapter.db.entity.FundamentalsSnapshot
import java.time.OffsetDateTime
import org.springframework.context.annotation.Profile
import org.springframework.data.repository.Repository
import org.springframework.transaction.annotation.Transactional

@Profile("postgres")
internal interface FundamentalsRepository : Repository<FundamentalsSnapshot, String> {
    @Transactional(readOnly = true)
    fun findLatestByRequestKeyAndFetchedAtAfter(key: String, cutoff: OffsetDateTime): FundamentalsSnapshot?
}
