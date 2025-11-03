package com.freyasdash.transport_file_processor_ms.mapper

import com.freyasdash.transport_file_processor_ms.exception.TransportDetailMappingException
import com.freyasdash.transport_file_processor_ms.model.PersonalTransportDetail
import org.springframework.stereotype.Component

@Component
class TransportDetailMapper {

    fun convertToPersonalDetails(transportDetailsByPerson: List<String>): List<PersonalTransportDetail> {
        return try {
            transportDetailsByPerson.flatMap { it.split("\\") }
                .map { it.split("|") }
                .map { personalTransportDetails ->
                    if (personalTransportDetails.size != 7)
                        throw TransportDetailMappingException("Incomplete details for a personal record: $personalTransportDetails")

                    PersonalTransportDetail(
                        name = personalTransportDetails[2],
                        chosenTransport = personalTransportDetails[4],
                        topSpeed = personalTransportDetails[6].toDouble()   // parse or provide fallback
                    )
                }
        } catch (e: Exception) {
            throw TransportDetailMappingException("Error while mapping transport details: ${e.javaClass.name} :: ${e.message}")
        }
    }
}