package com.freyasdash.transport_file_processor_ms.validation

import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Component
import org.springframework.web.multipart.MultipartFile


@Component
@ConditionalOnProperty(name = [ "transport-file-processor.validation.enabled"], havingValue = "false")
class TransportFileValidatorStub: TransportFileValidator {

    override fun validateGeneralFile(file: MultipartFile?){
        logger.debug("Validation disabled - skipping general file validation")
    }

    companion object {
        @Suppress("JAVA_CLASS_ON_COMPANION")
        private val logger = LoggerFactory.getLogger(javaClass)
    }
}