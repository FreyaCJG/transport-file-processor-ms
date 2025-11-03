package com.freyasdash.transport_file_processor_ms.service

import com.fasterxml.jackson.databind.ObjectMapper
import com.freyasdash.transport_file_processor_ms.mapper.TransportDetailMapper
import com.freyasdash.transport_file_processor_ms.validation.TransportFileValidator
import org.slf4j.LoggerFactory
import org.springframework.core.io.ByteArrayResource
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile

@Service
class TransportFileService(
    private val objectMapper: ObjectMapper,
    private val transportDetailMapper: TransportDetailMapper,
    private val transportFileValidator: TransportFileValidator
) {

    fun handleFileProcessing(file: MultipartFile): ByteArrayResource {
        transportFileValidator.validateGeneralFile(file)
        logger.debug("Processing uploaded transport detail file: ${file.originalFilename}, size: ${file.size} bytes")

        val lines = file.inputStream.bufferedReader().readLines()

        val personalDetails = transportDetailMapper.convertToPersonalDetails(lines)
        return ByteArrayResource(objectMapper.writeValueAsBytes(personalDetails))
    }

    companion object {
        @Suppress("JAVA_CLASS_ON_COMPANION")
        private val logger = LoggerFactory.getLogger(javaClass)
    }
}
