package com.freyasdash.transport

import com.fasterxml.jackson.databind.ObjectMapper
import com.freyasdash.transport_file_processor_ms.exception.FileValidationException
import com.freyasdash.transport_file_processor_ms.exception.TransportDetailMappingException
import com.freyasdash.transport_file_processor_ms.mapper.TransportDetailMapper
import com.freyasdash.transport_file_processor_ms.model.PersonalTransportDetail
import com.freyasdash.transport_file_processor_ms.service.TransportFileService
import com.freyasdash.transport_file_processor_ms.validation.TransportFileValidator
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.mockk.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.core.io.ByteArrayResource
import org.springframework.mock.web.MockMultipartFile
import org.springframework.web.multipart.MultipartFile


class TransportFileServiceTest {

    private val objectMapper = mockk<ObjectMapper>()
    private val transportDetailMapper = mockk<TransportDetailMapper>()
    private val transportFileValidator = mockk<TransportFileValidator>()

    private val transportFileService = TransportFileService(
        objectMapper,
        transportDetailMapper,
        transportFileValidator
    )

    private val validFileContent = "1a\\b2|Alice|c|Bike|d|12.0\n3c\\d4|Bob|e|Car|f|150.0"
    private val validFileLines = validFileContent.split('\n')

    private lateinit var mockFile: MultipartFile

    private val validPersonalDetails = listOf(
        PersonalTransportDetail("Alice", "Bike", 12.0),
        PersonalTransportDetail("Bob", "Car", 150.0)
    )
    private val mockJsonBytes = "{\"data\":\"serialized\"}".toByteArray(Charsets.UTF_8)


    @BeforeEach
    fun setUp() {
        clearAllMocks()

        mockFile = MockMultipartFile(
            "file",
            "test.txt",
            "text/plain",
            validFileContent.toByteArray(Charsets.UTF_8)
        )

        every { transportFileValidator.validateGeneralFile(any()) } just Runs
    }

    @Test
    fun `handleFileProcessing returns resource when successful`() {
        every { transportDetailMapper.convertToPersonalDetails(validFileLines) } returns validPersonalDetails
        every { objectMapper.writeValueAsBytes(validPersonalDetails) } returns mockJsonBytes

        val resultResource = transportFileService.handleFileProcessing(mockFile)

        resultResource.shouldBeInstanceOf<ByteArrayResource>()
        resultResource.byteArray.shouldBe(mockJsonBytes)

        verify(exactly = 1) { transportFileValidator.validateGeneralFile(mockFile) }
        verify(exactly = 1) { transportDetailMapper.convertToPersonalDetails(validFileLines) }
        verify(exactly = 1) { objectMapper.writeValueAsBytes(validPersonalDetails) }
    }

    @Test
    fun `handleFileProcessing calls validator before mapper`() {
        every { transportDetailMapper.convertToPersonalDetails(any()) } returns validPersonalDetails
        every { objectMapper.writeValueAsBytes(any()) } returns mockJsonBytes

        transportFileService.handleFileProcessing(mockFile)

        verifyOrder {
            transportFileValidator.validateGeneralFile(mockFile)
            transportDetailMapper.convertToPersonalDetails(validFileLines)
            objectMapper.writeValueAsBytes(any())
        }
    }

    @Test
    fun `handleFileProcessing calls mapper with file lines`() {
        val linesFromReader = validFileLines

        every { transportDetailMapper.convertToPersonalDetails(linesFromReader) } returns validPersonalDetails
        every { objectMapper.writeValueAsBytes(any()) } returns mockJsonBytes

        transportFileService.handleFileProcessing(mockFile)

        verify(exactly = 1) { transportDetailMapper.convertToPersonalDetails(linesFromReader) }
    }

    @Test
    fun `handleFileProcessing propagates FileValidationException on size limit exceeded`() {
        every { transportFileValidator.validateGeneralFile(any()) } throws FileValidationException("File size exceeds the 5MB limit.")

        shouldThrow<FileValidationException> {
            transportFileService.handleFileProcessing(mockFile)
        }.message shouldBe "File size exceeds the 5MB limit."

        verify(exactly = 0) { transportDetailMapper.convertToPersonalDetails(any()) }
    }

    @Test
    fun `handleFileProcessing propagates TransportDetailMappingException`() {
        every { transportDetailMapper.convertToPersonalDetails(any()) } throws TransportDetailMappingException("Bad data format")

        shouldThrow<TransportDetailMappingException> {
            transportFileService.handleFileProcessing(mockFile)
        }
        verify(exactly = 0) { objectMapper.writeValueAsBytes(any()) }
    }
}
