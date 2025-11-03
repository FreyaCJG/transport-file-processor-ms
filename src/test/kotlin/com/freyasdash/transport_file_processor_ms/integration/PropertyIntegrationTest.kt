package com.freyasdash.transport_file_processor_ms.integration

import com.freyasdash.transport_file_processor_ms.validation.TransportFileValidator
import com.freyasdash.transport_file_processor_ms.validation.TransportFileValidatorStub
import com.ninjasquad.springmockk.SpykBean
import io.kotest.matchers.shouldBe
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.mock.web.MockMultipartFile
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.io.IOException
import java.io.InputStream

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class PropertyIntegrationTest @Autowired constructor(
    private val mockMvc: MockMvc
) {

    @SpykBean
    private lateinit var transportFileValidatorService: TransportFileValidator


    @Test
    fun `upload unreadable file returns 422`() {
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
        transportFileValidatorService::class shouldBe TransportFileValidatorStub::class
        verify (exactly = 1){ transportFileValidatorService.validateGeneralFile(any()) }
    }
}
