package com.freyasdash.transport_file_processor_ms.filter

import com.freyasdash.transport_file_processor_ms.model.RequestRecord
import com.freyasdash.transport_file_processor_ms.service.RequestLoggingService
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import jakarta.servlet.http.HttpServletResponseWrapper
import org.springframework.core.annotation.Order
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import java.time.Instant
import java.util.UUID

@Component
@Order(2)
class RequestLoggingFilter(
    private val loggingService: RequestLoggingService
) : OncePerRequestFilter() {

    private class StatusCapturingResponse(response: HttpServletResponse) : HttpServletResponseWrapper(response) {
        var capturedStatus: Int = response.status

        override fun setStatus(sc: Int) {
            capturedStatus = sc
            super.setStatus(sc)
        }

        override fun sendError(sc: Int) {
            capturedStatus = sc
            super.sendError(sc)
        }

        override fun sendError(sc: Int, msg: String?) {
            capturedStatus = sc
            super.sendError(sc, msg)
        }
    }

    public override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val startNano = System.nanoTime()
        val requestTimestamp = Instant.now()
        val requestId = UUID.randomUUID().toString()

        val clientIp = request.getHeader("X-Forwarded-For")
            ?.takeIf { it.isNotBlank() }?.split(",")?.first()?.trim()
            ?: request.getHeader("X-Real-IP")?.takeIf { it.isNotBlank() }
            ?: request.remoteAddr

        val requestUri = request.requestURI + (request.queryString?.let { "?$it" } ?: "")

        val wrappedResponse = StatusCapturingResponse(response)

        try {
            filterChain.doFilter(request, wrappedResponse)
        } finally {
            val elapsedMillis = (System.nanoTime() - startNano) / 1_000_000
            val statusCode = wrappedResponse.capturedStatus

            val record = RequestRecord(
                requestId = requestId,
                requestUri = requestUri,
                requestTimestamp = requestTimestamp,
                responseCode = statusCode,
                ipAddress = clientIp,
                countryCode = request.getHeader("country-code"),
                ipProvider = request.getHeader("ip-provider"),
                timeLapsedMillis = elapsedMillis,
            )

            loggingService.log(record)
        }
    }
}