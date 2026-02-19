package com.freyasdash.transport_file_processor_ms.integration

import com.github.tomakehurst.wiremock.client.WireMock.*
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.cloud.contract.wiremock.AutoConfigureWireMock
import org.springframework.core.io.ByteArrayResource
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.context.ActiveProfiles
import org.springframework.util.LinkedMultiValueMap

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("wiremock")
@AutoConfigureWireMock(port = 9002)
class IpFilterWireMockHttpTest @Autowired constructor(
    private val restTemplate: TestRestTemplate
) {

    val fileContents = "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1 \\n3ce2d17b-e66a-4c1e-bca3-40eb1c9222c7|2X2D24|Mike Smith|Likes Grape|Drives an SUV|35.0|95.5 \\n1afb6f5d-a7c2-4311-a92d-974f3180ff5e|3X3D35|Jenny Walters|Likes Avocados|Rides A Scooter|8.5|15.3"

    @Test
    fun `happy path - upload via HTTP with WireMock stubbing ip api`() {

        stubFor(get(urlPathMatching("/json/1.2.3.4"))
            .willReturn(aResponse()
                .withHeader("Content-Type", "application/json")
                .withBody(
                    """
                    {
                      "ip": "1.2.3.4",
                      "countryCode": "IN",
                      "isp": "TestISP",
                      "org": "TestOrg",
                      "ips": null
                    }
                    """.trimIndent()
                )
            )
        )

        val resource = object : ByteArrayResource(fileContents.toByteArray()) {
            override fun getFilename(): String = "test.txt"
        }
        val parts = LinkedMultiValueMap<String, Any>().apply {
            add("file", resource)
        }

        val headers = HttpHeaders().apply {
            contentType = MediaType.MULTIPART_FORM_DATA
            set("X-Real-IP", "1.2.3.4")
        }

        val request = HttpEntity(parts, headers)
        val response = restTemplate.postForEntity("/files/upload", request, String::class.java)

        response.statusCode shouldBe HttpStatus.OK
    }
}