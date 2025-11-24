package com.freyasdash.transport_file_processor_ms

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication
import org.springframework.cloud.openfeign.EnableFeignClients

@SpringBootApplication
@EnableFeignClients
@ConfigurationPropertiesScan(basePackages = ["com.freyasdash.transport_file_processor_ms.*"])
class TransportFileProcessorMsApplication

fun main(args: Array<String>) {
	runApplication<TransportFileProcessorMsApplication>(*args)
}
