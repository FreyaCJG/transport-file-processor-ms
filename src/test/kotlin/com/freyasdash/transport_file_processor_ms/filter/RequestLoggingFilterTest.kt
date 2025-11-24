// kotlin
package com.freyasdash.transport_file_processor_ms.filter

import com.freyasdash.transport_file_processor_ms.model.RequestRecord
import com.freyasdash.transport_file_processor_ms.service.RequestLoggingService
import io.kotest.matchers.longs.shouldBeGreaterThan
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.mockk.clearAllMocks
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletResponse
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.mock.web.MockHttpServletResponse

class RequestLoggingFilterTest {

    private val loggingService = mockk<RequestLoggingService>(relaxed = true)

    @AfterEach
    fun tearDown() {
        clearAllMocks()
    }

    @Test
    fun `happy case - uses remoteAddr and records uri and response status`() {
        val filter = RequestLoggingFilter(loggingService)

        val request = MockHttpServletRequest().apply {
            remoteAddr = "5.6.7.8"
            requestURI = "/api/test"
            queryString = "a=b"
        }
        val response = MockHttpServletResponse()

        val chain = mockk<FilterChain>()
        every { chain.doFilter(any(), any()) } answers {
            Thread.sleep(1)
            val resp = secondArg<HttpServletResponse>()
            resp.status = HttpServletResponse.SC_CREATED
        }

        val slot = slot<RequestRecord>()
        filter.doFilterInternal(request, response, chain)

        verify { loggingService.log(capture(slot)) }
        val record = slot.captured
        record.requestUri shouldBe "/api/test?a=b"
        record.ipAddress shouldBe "5.6.7.8"
        record.responseCode shouldBe HttpServletResponse.SC_CREATED
        record.requestId.shouldNotBeNull()
        record.requestTimestamp.shouldNotBeNull()
        record.timeLapsedMillis?.shouldBeGreaterThan(0)
        record.countryCode shouldBe null
        record.ipProvider shouldBe null
    }

    @Test
    fun `uses X-Real-IP when present`() {
        val filter = RequestLoggingFilter(loggingService)

        val request = MockHttpServletRequest().apply {
            addHeader("X-Real-IP", "9.9.9.9")
            requestURI = "/r"
        }
        val response = MockHttpServletResponse()

        val chain = mockk<FilterChain>()
        every { chain.doFilter(any(), any()) } answers {
            val resp = secondArg<HttpServletResponse>()
            resp.status = HttpServletResponse.SC_FORBIDDEN
        }

        val slot = slot<RequestRecord>()
        filter.doFilterInternal(request, response, chain)

        verify { loggingService.log(capture(slot)) }
        slot.captured.ipAddress shouldBe "9.9.9.9"
        slot.captured.responseCode shouldBe HttpServletResponse.SC_FORBIDDEN
    }

    @Test
    fun `uses first ip from X-Forwarded-For when present`() {
        val filter = RequestLoggingFilter(loggingService)

        val request = MockHttpServletRequest().apply {
            addHeader("X-Forwarded-For", "2.2.2.2, 3.3.3.3")
            requestURI = "/xff"
        }
        val response = MockHttpServletResponse()

        val chain = mockk<FilterChain>()
        every { chain.doFilter(any(), any()) } answers {
            val resp = secondArg<HttpServletResponse>()
            resp.status = HttpServletResponse.SC_NO_CONTENT
        }

        val slot = slot<RequestRecord>()
        filter.doFilterInternal(request, response, chain)

        verify { loggingService.log(capture(slot)) }
        slot.captured.ipAddress shouldBe "2.2.2.2"
        slot.captured.responseCode shouldBe HttpServletResponse.SC_NO_CONTENT
    }

    @Test
    fun `reads country-code and ip-provider headers`() {
        val filter = RequestLoggingFilter(loggingService)

        val request = MockHttpServletRequest().apply {
            remoteAddr = "7.7.7.7"
            addHeader("country-code", "GB")
            addHeader("ip-provider", "SomeISP")
            requestURI = "/hdr"
        }
        val response = MockHttpServletResponse()

        val chain = mockk<FilterChain>()
        every { chain.doFilter(any(), any()) } answers {
            val resp = secondArg<HttpServletResponse>()
            resp.status = HttpServletResponse.SC_OK
        }

        val slot = slot<RequestRecord>()
        filter.doFilterInternal(request, response, chain)

        verify { loggingService.log(capture(slot)) }
        val record = slot.captured
        record.countryCode shouldBe "GB"
        record.ipProvider shouldBe "SomeISP"
        record.ipAddress shouldBe "7.7.7.7"
        record.responseCode shouldBe HttpServletResponse.SC_OK
    }
}