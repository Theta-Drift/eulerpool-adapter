package io.github.luchiancode.eulerpool_adapter.services.mappers

import io.github.luchiancode.eulerpool_adapter.clients.dto.EulerpoolPageDto
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable

internal fun <T : Any> EulerpoolPageDto<*>.toPage(pageable: Pageable, content: List<T>): Page<T> =
    PageImpl(content, pageable, total ?: (pageable.offset + content.size))
