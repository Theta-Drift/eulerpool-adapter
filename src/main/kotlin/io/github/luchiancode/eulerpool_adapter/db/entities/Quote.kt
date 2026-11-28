package io.github.luchiancode.eulerpool_adapter.db.entities

import com.fasterxml.jackson.annotation.JsonIgnore
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.Instant

@Entity
@Table(name = "quotes")
internal class Quote(
    val symbol: String,
    val price: BigDecimal?,
    val fetchedAt: Instant,
    @get:JsonIgnore
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) val id: Long? = null,
)
