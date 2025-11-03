package com.freyasdash.transport_file_processor_ms.configuration

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder

@Configuration
class Configuration {
    @Bean
    fun objectMapper(builder: Jackson2ObjectMapperBuilder):ObjectMapper{
        return builder.createXmlMapper(false).failOnUnknownProperties(false).build()
    }
}