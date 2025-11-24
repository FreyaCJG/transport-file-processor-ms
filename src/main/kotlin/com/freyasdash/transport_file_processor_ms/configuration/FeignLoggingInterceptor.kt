package com.freyasdash.transport_file_processor_ms.configuration

import feign.RequestInterceptor
import feign.RequestTemplate
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import java.nio.charset.StandardCharsets

@Component
class FeignLoggingInterceptor : RequestInterceptor {
    private val logger = LoggerFactory.getLogger(javaClass)

    override fun apply(template: RequestTemplate) {
        try {
            val method = template.method()
            val url = template.url()
            val headers = template.headers().mapValues { it.value.joinToString(",") }
            val body = template.requestBody()?.asBytes()?.let { String(it, StandardCharsets.UTF_8) } ?: ""

            logger.info(
                "Feign call -> method: $method, url: $url, headers: $headers" +
                        if (body.isNotEmpty()) ", body: $body" else ""
            )
        } catch (ex: Exception) {
            logger.warn("Failed to log Feign request", ex)
        }
    }
}
