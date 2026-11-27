package io.github.luchiancode.eulerpool_adapter.db.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.OffsetDateTime

@Entity
@Table(name = "fundamentals_snapshots")
internal class FundamentalsSnapshot(
    @Id
    @Column(name = "request_key", columnDefinition = "text")
    var requestKey: String,
    @Column(name = "content_type", columnDefinition = "text", nullable = false)
    var contentType: String,
    @Column(nullable = false)
    var payload: ByteArray,
    @Column(name = "fetched_at", nullable = false)
    var fetchedAt: OffsetDateTime,
)
