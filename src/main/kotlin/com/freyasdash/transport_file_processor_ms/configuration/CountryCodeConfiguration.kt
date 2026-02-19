package com.freyasdash.transport_file_processor_ms.configuration

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "transport-file-processor")
class CountryCodeConfiguration(
        val blockedCountryCodes: MutableSet<String> = mutableSetOf(),
        val blockedDataCentres: MutableSet<String> = mutableSetOf()
) {
        init {
                blockedCountryCodes.addAll(setOf("CN", "US", "ES"))
                blockedDataCentres.addAll(
                        setOf(
                                "Amazon Technologies Inc",
                                "Amazon.com, Inc",
                                "Amazon Data Services",
                                "Google LLC",
                                "Google Fiber",
                                "Microsoft Corp",
                                "Microsoft Corporation",
                        )
                )





        }
}