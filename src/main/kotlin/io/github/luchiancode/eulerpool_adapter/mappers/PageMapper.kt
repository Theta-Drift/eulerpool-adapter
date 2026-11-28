package io.github.luchiancode.eulerpool_adapter.mappers

import io.github.luchiancode.eulerpool_adapter.eulerpool.dtos.EtfPageDto
import io.github.luchiancode.eulerpool_adapter.eulerpool.dtos.EulerpoolPageDto
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable

internal fun <T : Any> EulerpoolPageDto<*>.toPage(pageable: Pageable, content: List<T>): Page<T> =
    PageImpl(content, pageable, total ?: (pageable.offset + content.size))

internal fun <T : Any> EtfPageDto.toPage(pageable: Pageable, content: List<T>): Page<T> =
    PageImpl(content, pageable, total ?: (pageable.offset + content.size))
