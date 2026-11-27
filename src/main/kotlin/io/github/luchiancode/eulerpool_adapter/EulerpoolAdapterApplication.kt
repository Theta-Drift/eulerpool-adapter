package io.github.luchiancode.eulerpool_adapter

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class EulerpoolAdapterApplication

fun main(args: Array<String>) {
	runApplication<EulerpoolAdapterApplication>(*args)
	print("test")
}
