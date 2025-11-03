package com.freyasdash.transport_file_processor_ms.validation

import org.springframework.stereotype.Component
import org.springframework.web.multipart.MultipartFile

@Component
interface TransportFileValidator {
    fun validateGeneralFile(file: MultipartFile?)
}