package com.freyasdash.transport_file_processor_ms.filter

import com.freyasdash.transport_file_processor_ms.client.IpApiClient
import com.freyasdash.transport_file_processor_ms.configuration.CountryCodeConfiguration
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.core.annotation.Order
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
@Order(1)
class IpFilter(
    private val countryCodeConfiguration: CountryCodeConfiguration,
    private val ipApiClient: IpApiClient
) : OncePerRequestFilter() {

    public override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {

        val path = request.requestURI.removePrefix(request.contextPath)
        if (path.startsWith("/h2-console") || path.startsWith("/swagger-ui") || path.startsWith("/v3/api-docs")) {
            filterChain.doFilter(request, response)
            return
        }

        val ip = getClientIp(request).replace(':', '.')
        val nonLoopIp = when { //local workaround for IPv4-mapped IPv6 addresses
            ip.startsWith("..ffff.") -> ip.removePrefix("..ffff.")
            ip == "..1" || ip.equals("0.0.0.0.0.0.0.1", ignoreCase = true) -> "79.78.240.215"
            else -> ip
        }

        val ipDetail = ipApiClient.getClientIpInfo(nonLoopIp).body!!
        logger.info("Incoming request from Country: ${ipDetail.countryCode}")


        ipDetail.countryCode?.let { request.setAttribute("country-code", it) }
        request.setAttribute(
            "ip-provider",
            ipDetail.isp.takeIf { it.isNotBlank() } ?: ipDetail.org
        )

        if (ipDetail.countryCode in countryCodeConfiguration.blockedCountryCodes) {
            response.status = HttpServletResponse.SC_FORBIDDEN
            response.writer.write("Blocked by config-driven IP filter")
            return
        }

        if (ipDetail.org in countryCodeConfiguration.blockedDataCentres || ipDetail.isp in countryCodeConfiguration.blockedDataCentres) {
            response.status = HttpServletResponse.SC_FORBIDDEN
            response.writer.write("Blocked by config-driven IP filter")
            return
        }

        filterChain.doFilter(request, response)
    }

    private fun getClientIp(request: HttpServletRequest): String {
        request.getHeader("X-Forwarded-For")
            ?.takeIf { it.isNotBlank() }
            ?.let { header ->
                logger.info("Fetching IP information for address: $header")
                return header.split(",").first().trim()
            }

        request.getHeader("X-Real-IP")
            ?.takeIf { it.isNotBlank() }
            ?.let { header ->
                logger.info("Fetching IP information for address: $header")
                return header.trim()
            }

        logger.info("Fetching IP information for address: ${request.remoteAddr}")
        return request.remoteAddr
    }


    companion object {
        @Suppress("JAVA_CLASS_ON_COMPANION")
        private val logger = LoggerFactory.getLogger(javaClass)
    }
}