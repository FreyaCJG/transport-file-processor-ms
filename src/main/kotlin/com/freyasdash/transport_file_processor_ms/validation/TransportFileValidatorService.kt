package com.freyasdash.transport_file_processor_ms.validation

import com.freyasdash.transport_file_processor_ms.exception.FileValidationException
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile

@Service
@ConditionalOnProperty(name = [ "transport-file-processor.validation.enabled"], havingValue = "true")
class TransportFileValidatorService : TransportFileValidator {

    private val MAX_FILE_SIZE_BYTES = 5 * 1024 * 1024L
    private val acceptedMimeTypes = listOf("text/plain")

    override fun validateGeneralFile(file: MultipartFile?) {
        file?.let {
            if (file.isEmpty) {
                throw FileValidationException("File is empty or not provided.")
            }

            if (file.contentType !in acceptedMimeTypes) {
                throw FileValidationException("Unsupported file type: ${file.contentType}. Expected a text-based file.")
            }

            if (file.size > MAX_FILE_SIZE_BYTES) {
                throw FileValidationException("File size exceeds the 5MB limit.")
            }
        } ?: run {
            throw FileValidationException("Uploaded file cannot be null or empty.")
        }
    }
}
