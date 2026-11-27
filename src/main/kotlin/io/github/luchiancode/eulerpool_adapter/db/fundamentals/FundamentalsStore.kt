package io.github.luchiancode.eulerpool_adapter.db.fundamentals

import io.github.luchiancode.eulerpool_adapter.db.entity.FundamentalsSnapshot
import jakarta.persistence.EntityManager
import jakarta.persistence.LockModeType
import java.time.OffsetDateTime
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional

@Repository
@Profile("postgres")
internal class FundamentalsStore(private val entityManager: EntityManager) {
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    fun save(key: String, contentType: String, payload: ByteArray, fetchedAt: OffsetDateTime) {
        val snapshot = entityManager.find(FundamentalsSnapshot::class.java, key, LockModeType.PESSIMISTIC_WRITE)
        if (snapshot == null) {
            entityManager.persist(FundamentalsSnapshot(key, contentType, payload, fetchedAt))
        } else if (!snapshot.fetchedAt.isAfter(fetchedAt)) {
            snapshot.contentType = contentType
            snapshot.payload = payload
            snapshot.fetchedAt = fetchedAt
        }
    }
}
