package com.freyasdash.transport_file_processor_ms.validation

import com.freyasdash.transport_file_processor_ms.exception.FileValidationException
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Assertions.assertDoesNotThrow
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.http.MediaType
import org.springframework.mock.web.MockMultipartFile
import java.nio.charset.StandardCharsets

class TransportFileValidatorServiceTest {

    private val validator = TransportFileValidatorService()

    // Helper constant for a valid single record
    private val VALID_RECORD = "1|TypeA|John Doe|Address|Car|ModelX|150.5"

    // Helper constant for valid raw content (two records)
    private val VALID_RAW_CONTENT = listOf(VALID_RECORD, VALID_RECORD)

    // --- General File Validation Tests ---

    private fun createMockFile(
        name: String = "test.txt",
        contentType: String = MediaType.TEXT_PLAIN_VALUE,
        content: String = "Valid Content"
    ): MockMultipartFile {
        return MockMultipartFile(
            "file",
            name,
            contentType,
            content.toByteArray(StandardCharsets.UTF_8)
        )
    }

    @Test
    fun `validateGeneralFile should pass for a valid text file`() {
        val file = createMockFile(content = "data\\data|data|data")

        assertDoesNotThrow {
            validator.validateGeneralFile(file)
        }
    }

    @Test
    fun `validateGeneralFile should throw exception when file is null`() {
        val exception = assertThrows<FileValidationException> {
            validator.validateGeneralFile(null)
        }

        assert(exception.message == "Uploaded file cannot be null or empty.")
    }

    @Test
    fun `validateGeneralFile throws exception when file size exceeds limit`() {
        val bytesOverLimit = ByteArray((5 * 1024 * 1024) + 1)
        val fileOverLimit = MockMultipartFile(
            "file",
            "large_file.txt",
            "text/plain",
            bytesOverLimit
        )

        shouldThrow<FileValidationException> {
            validator.validateGeneralFile(fileOverLimit)
        }.message shouldBe "File size exceeds the 5MB limit."

    }

    @Test
    fun `validateGeneralFile should throw exception when file is empty`() {
        val emptyFile = createMockFile(content = "")

        val exception = assertThrows<FileValidationException> {
            validator.validateGeneralFile(emptyFile)
        }

        assert(exception.message == "File is empty or not provided.")
    }

    @Test
    fun `validateGeneralFile should throw exception for incorrect MIME type (e g, image)`() {
        val imageFile = createMockFile(contentType = MediaType.IMAGE_PNG_VALUE, content = "not a text file")

        val exception = assertThrows<FileValidationException> {
            validator.validateGeneralFile(imageFile)
        }

        assert(exception.message == "Unsupported file type: image/png. Expected a text-based file.")
    }
}
