package com.freyasdash.transport_file_processor_ms.repository

import com.freyasdash.transport_file_processor_ms.model.RequestRecord
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface RequestRecordRepository : JpaRepository<RequestRecord, Long>