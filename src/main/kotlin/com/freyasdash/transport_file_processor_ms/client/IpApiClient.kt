package com.freyasdash.transport_file_processor_ms.client

import com.freyasdash.transport_file_processor_ms.model.IpDetail
import org.springframework.cloud.openfeign.FeignClient
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable

@FeignClient(
    name = "IpApiClient",
    url = "\${remoteServices.ip-address}"
)
interface IpApiClient {

    @GetMapping(produces = [MediaType.APPLICATION_JSON_VALUE], value = ["/json/{ip-address}"])
    fun getClientIpInfo(@PathVariable(value = "ip-address") ipAddress: String): ResponseEntity<IpDetail>

//    fun getClientIpInfo(ipAddress: String): ResponseEntity<ResponseBody> {
//        val url = "$ipApiUrl/$ipAddress"
//        return restTemplate.getForEntity(url, HttpMethod.GET, HttpEntity(ipAddress), ResponseBody::class)
//    }
}