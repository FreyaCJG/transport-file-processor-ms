package com.freyasdash.transport_file_processor_ms.controller

import com.freyasdash.transport_file_processor_ms.service.TransportFileService
import io.swagger.v3.oas.annotations.tags.Tag
import org.slf4j.LoggerFactory
import org.springframework.core.io.ByteArrayResource
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile

const val outPutFileName = "OutcomeFile.json"

@RestController
@Tag(name = "File Controller", description = "APIs for file processing")
@RequestMapping(
    "/files",
    produces = [MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_OCTET_STREAM_VALUE],
    consumes = [MediaType.MULTIPART_FORM_DATA_VALUE]
)
class FileController(
    private val transportFileService: TransportFileService,
) {

    @PostMapping(
        "/upload",
        produces = [MediaType.APPLICATION_OCTET_STREAM_VALUE]
    )
    fun handleFileUpload(@RequestParam("file") file: MultipartFile): ResponseEntity<ByteArrayResource> {
        logger.info("Request received.")
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_JSON)
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"$outPutFileName\"")
            .body(transportFileService.handleFileProcessing(file))
    }

    companion object {
        @Suppress("JAVA_CLASS_ON_COMPANION")
        private val logger = LoggerFactory.getLogger(javaClass)
    }
}
