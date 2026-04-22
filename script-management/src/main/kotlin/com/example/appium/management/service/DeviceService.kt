package com.example.appium.management.service

import com.example.appium.common.dto.DeviceCreateRequest
import com.example.appium.common.dto.DeviceResponse
import com.example.appium.common.dto.DeviceUpdateRequest
import com.example.appium.common.entity.DeviceEntity
import com.example.appium.common.repository.DeviceRepository
import com.example.appium.common.util.IdGenerator
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Service
@Transactional
class DeviceService(
    private val deviceRepository: DeviceRepository,
    private val idGenerator: IdGenerator
) {

    @Transactional(readOnly = true)
    fun list(): List<DeviceResponse> = deviceRepository.findAll().map(::toResponse)

    fun create(req: DeviceCreateRequest): DeviceResponse {
        val entity = DeviceEntity(
            deviceId = idGenerator.nextDeviceId(),
            deviceName = req.deviceName,
            udid = req.udid,
            osType = req.osType,
            deviceType = req.deviceType,
            osVersion = req.osVersion,
            oneuiVersion = req.oneuiVersion,
            createdBy = req.createdBy,
            createdAt = Instant.now()
        )
        return toResponse(deviceRepository.save(entity))
    }

    fun update(deviceId: String, req: DeviceUpdateRequest): DeviceResponse {
        val entity = deviceRepository.findById(deviceId).orElseThrow { IllegalArgumentException("device not found: $deviceId") }
        req.deviceName?.let { entity.deviceName = it }
        req.udid?.let { entity.udid = it }
        req.osType?.let { entity.osType = it }
        req.deviceType?.let { entity.deviceType = it }
        req.osVersion?.let { entity.osVersion = it }
        req.oneuiVersion?.let { entity.oneuiVersion = it }
        entity.updatedBy = req.updatedBy
        entity.updatedAt = Instant.now()
        return toResponse(deviceRepository.save(entity))
    }

    fun delete(deviceId: String) {
        deviceRepository.deleteById(deviceId)
    }

    private fun toResponse(e: DeviceEntity) = DeviceResponse(
        deviceId = e.deviceId,
        deviceName = e.deviceName,
        udid = e.udid,
        osType = e.osType,
        deviceType = e.deviceType,
        osVersion = e.osVersion,
        oneuiVersion = e.oneuiVersion
    )
}
