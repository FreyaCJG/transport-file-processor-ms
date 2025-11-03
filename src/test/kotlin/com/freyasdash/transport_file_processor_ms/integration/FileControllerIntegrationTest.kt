package com.freyasdash.transport_file_processor_ms.integration

import org.hamcrest.Matchers.`is`
import org.hamcrest.Matchers.hasSize
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.mock.web.MockMultipartFile
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.io.IOException
import java.io.InputStream

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class FileControllerIntegrationTest  @Autowired constructor(
     private val mockMvc: MockMvc
) {
    val fileContents = "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1 \\n3ce2d17b-e66a-4c1e-bca3-40eb1c9222c7|2X2D24|Mike Smith|Likes Grape|Drives an SUV|35.0|95.5 \\n1afb6f5d-a7c2-4311-a92d-974f3180ff5e|3X3D35|Jenny Walters|Likes Avocados|Rides A Scooter|8.5|15.3"

    @Test
    fun `upload returns ok`() {
        val file = MockMultipartFile(
            "file",
            "test.txt",
            MediaType.TEXT_PLAIN_VALUE,
            fileContents.toByteArray()
        )

        mockMvc.perform(
            multipart("/files/upload")
                .file(file)
                .contentType(MediaType.MULTIPART_FORM_DATA)
        ).andExpect(status().isOk)
    }

    @Test
    fun `upload multipart file returns parsed personal transport details`() {
        val content = "f0|f1|Alice|f3|Bicycle|f5|12.5\\f0|f1|Bob|f3|Car|f5|150.0"
        val file = MockMultipartFile(
            "file",
            "test.txt",
            MediaType.TEXT_PLAIN_VALUE,
            content.toByteArray()
        )

        mockMvc.perform(
            multipart("/files/upload")
                .file(file)
                .contentType(MediaType.MULTIPART_FORM_DATA)
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$", hasSize<String>(2)))
            .andExpect(jsonPath("$[0].name", `is`("Alice")))
            .andExpect(jsonPath("$[0].transport", `is`("Bicycle")))
            .andExpect(jsonPath("$[0].topSpeed", `is`(12.5)))
            .andExpect(jsonPath("$[1].name", `is`("Bob")))
            .andExpect(jsonPath("$[1].transport", `is`("Car")))
            .andExpect(jsonPath("$[1].topSpeed", `is`(150.0)))
    }

    @Test
    fun `upload empty file returns empty list`() {
        val emptyFile = MockMultipartFile(
            "file",
            "empty.txt",
            MediaType.TEXT_PLAIN_VALUE,
            ByteArray(0)
        )

        mockMvc.perform(
            multipart("/files/upload")
                .file(emptyFile)
                .contentType(MediaType.MULTIPART_FORM_DATA)
        )
            .andExpect(status().isUnprocessableEntity)
    }

    @Test
    fun `upload unreadable file returns 422`() {
        // subclass MockMultipartFile to throw IOException when the controller tries to read the stream
        val unreadable = object : MockMultipartFile(
            "file",
            "test.txt",
            MediaType.TEXT_PLAIN_VALUE,
            ByteArray(0)
        ) {
            override fun getInputStream(): InputStream {
                throw IOException("cannot read file")
            }
        }

        mockMvc.perform(
            multipart("/files/upload")
                .file(unreadable)
                .contentType(MediaType.MULTIPART_FORM_DATA)
        )
            .andExpect(status().isUnprocessableEntity)
    }

    @Test
    fun `upload incomplete details for some people returns 422`() {
        // subclass MockMultipartFile to throw IOException when the controller tries to read the stream
        val unreadable = object : MockMultipartFile(
            "file",
            "test.txt",
            MediaType.TEXT_PLAIN_VALUE,
            "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14Likes Apricots|Rides A Bike|6.2|12.1 \\n3ce2d17b-e66a-4c1e-bca3-40eb1c9222c7|2X2D24|Mike Smith|Likes Grape|Drives an SUV|35.0|95.5 \\n1afb6f5d-a7c2-4311-a92d-974f3180ff5e|3X3D35|Jenny Walters|Likes Avocados|Rides A Scooter|8.5|15.3".toByteArray()
        ) {
            override fun getInputStream(): InputStream {
                throw IOException("cannot read file")
            }
        }

        mockMvc.perform(
            multipart("/files/upload")
                .file(unreadable)
                .contentType(MediaType.MULTIPART_FORM_DATA)
        )
            .andExpect(status().isUnprocessableEntity)
    }
}
