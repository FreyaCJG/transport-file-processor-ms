package com.freyasdash.transport_file_processor_ms.mapper

import com.freyasdash.transport_file_processor_ms.exception.TransportDetailMappingException
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class TransportDetailMapperTest {

    private val mapper = TransportDetailMapper()

    private val validFileContent = listOf(
        "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1 \\n3ce2d17b-e66a-4c1e-bca3-40eb1c9222c7|2X2D24|Mike Smith|Likes Grape|Drives an SUV|35.0|95.5 \\n1afb6f5d-a7c2-4311-a92d-974f3180ff5e|3X3D35|Jenny Walters|Likes Avocados|Rides A Scooter|8.5|15.3"
    )

    @Test
    fun `should successfully map valid input`() {
        val input = validFileContent

        val result = mapper.convertToPersonalDetails(input)

        result shouldHaveSize 3

        result[0].name shouldBe "John Smith"
        result[0].chosenTransport shouldBe "Rides A Bike"
        result[0].topSpeed shouldBe 12.1

        result[1].name shouldBe "Mike Smith"
        result[1].chosenTransport shouldBe "Drives an SUV"
        result[1].topSpeed shouldBe 95.5

        result[2].name shouldBe "Jenny Walters"
        result[2].chosenTransport shouldBe "Rides A Scooter"
        result[2].topSpeed shouldBe 15.3
    }

    @Test
    fun `should return empty list when input is empty`() {
        val input = emptyList<String>()

        val result = mapper.convertToPersonalDetails(input)

        result.shouldBeEmpty()
    }

    @Test
    fun `should throw exception when record size is not seven`() {
        val inputWithMissingField = listOf(
            "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike"
        )

        shouldThrow<TransportDetailMappingException> {
            mapper.convertToPersonalDetails(inputWithMissingField)
        }.message shouldBe "Error while mapping transport details: com.freyasdash.transport_file_processor_ms.exception.TransportDetailMappingException :: Incomplete details for a personal record: [18148426-89e1-11ee-b9d1-0242ac120002, 1X1D14, John Smith, Likes Apricots, Rides A Bike]"
    }

    @Test
    fun `should throw exception when top speed is not a number`() {
        val inputWithBadSpeed = listOf(
            "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|NOT_A_NUMBER"
        )

        shouldThrow<TransportDetailMappingException> {
            mapper.convertToPersonalDetails(inputWithBadSpeed)
        }.message shouldBe "Error while mapping transport details: java.lang.NumberFormatException :: For input string: \"NOT_A_NUMBER\""
    }

    @Test
    fun `should throw exception when list contains null or empty string`() {
        val inputWithEmptyRecord = listOf(
            "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1",
            "",
            "3ce2d17b-e66a-4c1e-bca3-40eb1c9222c7|2X2D24|Mike Smith|Likes Grape|Drives an SUV|35.0|95.5"
        )

        shouldThrow<TransportDetailMappingException> {
            mapper.convertToPersonalDetails(inputWithEmptyRecord)
        }.message shouldBe "Error while mapping transport details: com.freyasdash.transport_file_processor_ms.exception.TransportDetailMappingException :: Incomplete details for a personal record: []"
    }
}