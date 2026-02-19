package com.freyasdash.transport_file_processor_ms.service

import com.freyasdash.transport_file_processor_ms.model.RequestRecord
import com.freyasdash.transport_file_processor_ms.repository.RequestRecordRepository
import org.springframework.stereotype.Service

@Service
class RequestLoggingService(private val repo: RequestRecordRepository) {

    fun log(record: RequestRecord) {
        repo.save(record)
    }
}