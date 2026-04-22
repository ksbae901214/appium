package com.example.appium.management.controller

import com.example.appium.common.dto.DeviceCreateRequest
import com.example.appium.common.dto.DeviceResponse
import com.example.appium.common.dto.DeviceUpdateRequest
import com.example.appium.management.service.DeviceService
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/devices")
class DeviceController(private val deviceService: DeviceService) {

    @GetMapping
    fun list(): List<DeviceResponse> = deviceService.list()

    @PostMapping
    fun create(@RequestBody req: DeviceCreateRequest): DeviceResponse = deviceService.create(req)

    @PutMapping("/{deviceId}")
    fun update(@PathVariable deviceId: String, @RequestBody req: DeviceUpdateRequest): DeviceResponse =
        deviceService.update(deviceId, req)

    @DeleteMapping("/{deviceId}")
    fun delete(@PathVariable deviceId: String) = deviceService.delete(deviceId)
}
