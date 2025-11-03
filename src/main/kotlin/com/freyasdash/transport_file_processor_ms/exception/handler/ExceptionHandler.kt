package com.freyasdash.transport_file_processor_ms.exception.handler

import com.freyasdash.transport_file_processor_ms.exception.FileValidationException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.context.request.WebRequest
import java.io.IOException

@ControllerAdvice
class ExceptionHandler {

    @ExceptionHandler(IOException::class, FileValidationException::class)
    fun handleUnprocessable(e: Exception, request: WebRequest): ResponseEntity<Void> =
        ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).build()

}