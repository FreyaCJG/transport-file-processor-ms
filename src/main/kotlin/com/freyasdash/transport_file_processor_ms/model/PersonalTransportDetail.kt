package com.freyasdash.transport_file_processor_ms.model

import com.fasterxml.jackson.annotation.JsonProperty

data class PersonalTransportDetail(
    val name: String,
    @JsonProperty("transport")
    val chosenTransport: String,
    val topSpeed: Double
)
