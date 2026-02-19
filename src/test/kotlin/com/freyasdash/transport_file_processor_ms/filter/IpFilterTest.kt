package com.freyasdash.transport_file_processor_ms.filter

import com.freyasdash.transport_file_processor_ms.client.IpApiClient
import com.freyasdash.transport_file_processor_ms.configuration.CountryCodeConfiguration
import com.freyasdash.transport_file_processor_ms.model.IpDetail
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.mockk.clearAllMocks
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.springframework.mock.web.MockFilterChain
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.mock.web.MockHttpServletResponse
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.ResponseEntity

class IpFilterTest {

    private val ipClient = mockk<IpApiClient>(relaxed = true)
    private val countryConfig = mockk<CountryCodeConfiguration>(relaxed = true)

    @AfterEach
    fun tearDown() {
        clearAllMocks()
    }

    @Test
    fun `happy case - request proceeds when not blocked`() {
        val request = MockHttpServletRequest().apply {
            remoteAddr = "5.6.7.8"
            addHeader("X-Forwarded-For", "")
            addHeader("X-Real-IP", "")
        }
        val response = MockHttpServletResponse()
        val chain = MockFilterChain()

        every { countryConfig.blockedCountryCodes } returns mutableSetOf()
        every { countryConfig.blockedDataCentres } returns mutableSetOf()
        every { ipClient.getClientIpInfo("5.6.7.8") } returns ResponseEntity.ok(IpDetail(
            countryCode = "US",
            isp = "SomeISP",
            org = "SomeOrg",
        ))

        val filter = IpFilter(countryConfig, ipClient)
        filter.doFilterInternal(request, response, chain as FilterChain)

        response.status shouldBe HttpServletResponse.SC_OK
    }

    @Test
    fun `sad case 1 - remoteAddr is blocked by country code`() {
        val request = MockHttpServletRequest().apply { remoteAddr = "1.2.3.4" }
        val response = MockHttpServletResponse()
        val chain = mockk<FilterChain>(relaxed = true)

        every { countryConfig.blockedCountryCodes } returns mutableSetOf("GB")
        every { countryConfig.blockedDataCentres } returns mutableSetOf()
        every { ipClient.getClientIpInfo("1.2.3.4") } returns ResponseEntity.ok(IpDetail(
            countryCode = "GB",
            isp = "SomeISP",
            org = "SomeOrg"
        ))
        val filter = IpFilter(countryConfig, ipClient)
        filter.doFilterInternal(request, response, chain)

        response.status shouldBe HttpServletResponse.SC_FORBIDDEN
        response.contentAsString.shouldContain("Blocked by config-driven IP filter")
        verify(exactly = 0) { chain.doFilter(any(), any()) }
    }

    @Test
    fun `sad case ogranisation is blocoked`() {
        val request = MockHttpServletRequest().apply { remoteAddr = "1.2.3.4" }
        val response = MockHttpServletResponse()
        val chain = mockk<FilterChain>(relaxed = true)

        every { countryConfig.blockedCountryCodes } returns mutableSetOf()
        every { countryConfig.blockedDataCentres } returns mutableSetOf("Google", "Amazon", "Azure")
        every { ipClient.getClientIpInfo("1.2.3.4") } returns ResponseEntity.ok(IpDetail(
            countryCode = "GB",
            isp = "Google",
            org = "SomeOrg"
        ))

        val filter = IpFilter(countryConfig, ipClient)
        filter.doFilterInternal(request, response, chain)

        response.status shouldBe HttpServletResponse.SC_FORBIDDEN
        response.contentAsString.shouldContain("Blocked by config-driven IP filter")
        verify(exactly = 0) { chain.doFilter(any(), any()) }

        every { ipClient.getClientIpInfo("1.2.3.4") } returns ResponseEntity.ok(IpDetail(
            countryCode = "GB",
            isp = "SomeISP",
            org = "Google"
        ))

        filter.doFilterInternal(request, response, chain)

        response.status shouldBe HttpServletResponse.SC_FORBIDDEN
        response.contentAsString.shouldContain("Blocked by config-driven IP filter")
        verify(exactly = 0) { chain.doFilter(any(), any()) }
    }

    @Test
    fun `sad case 2 - X-Real-IP is blocked and sad case 3 - X-Forwarded-For is blocked`() {
        val reqReal = MockHttpServletRequest().apply {
            addHeader("X-Real-IP", "9.9.9.9")
            addHeader("X-Forwarded-For","")
        }
        val respReal = MockHttpServletResponse()
        val chainReal = mockk<FilterChain>(relaxed = true)

        every { countryConfig.blockedCountryCodes } returns mutableSetOf("US")
        every { countryConfig.blockedDataCentres } returns mutableSetOf()


        every { ipClient.getClientIpInfo("9.9.9.9") } returns ResponseEntity.ok(IpDetail(
            countryCode = "US",
            isp = "Google LLC",
            org = "Google Cloud"
        ))

        val filter = IpFilter(countryConfig, ipClient)
        filter.doFilterInternal(reqReal, respReal, chainReal)

        respReal.status shouldBe HttpServletResponse.SC_FORBIDDEN
        respReal.contentAsString.shouldContain("Blocked by config-driven IP filter")
        verify(exactly = 0) { chainReal.doFilter(any(), any()) }

        val reqXff = MockHttpServletRequest().apply {
            addHeader("X-Forwarded-For", "2.2.2.2, 3.3.3.3")
            addHeader("X-Real-IP", "")
        }
        val respXff = MockHttpServletResponse()
        val chainXff = mockk<FilterChain>(relaxed = true)

        every { ipClient.getClientIpInfo("2.2.2.2") } returns ResponseEntity.ok(IpDetail(
            countryCode = "US",
            isp = "Amazon EC2",
            org = "Amazon Web Services"
        ))

        filter.doFilterInternal(reqXff, respXff, chainXff)

        respXff.status shouldBe HttpServletResponse.SC_FORBIDDEN
        respXff.contentAsString.shouldContain("Blocked by config-driven IP filter")
        verify(exactly = 0) { chainXff.doFilter(any(), any()) }
    }
}