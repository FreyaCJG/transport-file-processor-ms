package com.freyasdash.transport_file_processor_ms.model

import java.time.Instant
import jakarta.persistence.*
import java.util.*

@Entity
@Table(name = "REQUEST_RECORD")
data class RequestRecord(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(name = "request_id", nullable = false, unique = true, updatable = false)
    val requestId: String = UUID.randomUUID().toString(),

    @Column(name = "request_uri", nullable = false)
    val requestUri: String,

    @Column(name = "request_timestamp", nullable = false)
    val requestTimestamp: Instant = Instant.now(),

    @Column(name = "response_code")
    val responseCode: Int? = null,

    @Column(name = "ip_address")
    val ipAddress: String? = null,

    @Column(name = "country_code", length = 8)
    val countryCode: String? = null,

    @Column(name = "ip_provider")
    val ipProvider: String? = null,

    @Column(name = "time_lapsed_millis")
    val timeLapsedMillis: Long? = null
)