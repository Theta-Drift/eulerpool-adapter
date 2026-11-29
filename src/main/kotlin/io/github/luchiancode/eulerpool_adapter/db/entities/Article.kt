package io.github.luchiancode.eulerpool_adapter.db.entities

import com.fasterxml.jackson.annotation.JsonIgnore
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import java.time.Instant

@Entity
@Table(name = "articles", uniqueConstraints = [UniqueConstraint(columnNames = ["guid", "pub_date"])])
internal class Article(
    val guid: String,
    val pubDate: Instant,
    val title: String,
    val description: String,
    val link: String? = null,
    val category: String? = null,
    val fetchedAt: Instant,
    @get:JsonIgnore
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) val id: Long? = null,
)
