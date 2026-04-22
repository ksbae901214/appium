package com.example.appium.management.service

import com.example.appium.common.dto.LocatorCreateRequest
import com.example.appium.common.dto.LocatorResponse
import com.example.appium.common.dto.LocatorUpdateRequest
import com.example.appium.common.entity.LocatorEntity
import com.example.appium.common.repository.LocatorRepository
import com.example.appium.common.util.IdGenerator
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Service
@Transactional
class LocatorService(
    private val locatorRepository: LocatorRepository,
    private val idGenerator: IdGenerator
) {

    @Transactional(readOnly = true)
    fun listByApp(appId: String): List<LocatorResponse> =
        locatorRepository.findByAppId(appId).map(::toResponse)

    @Transactional(readOnly = true)
    fun listAll(): List<LocatorResponse> =
        locatorRepository.findAll().map(::toResponse)

    fun create(req: LocatorCreateRequest): LocatorResponse {
        val entity = LocatorEntity(
            locatorId = idGenerator.nextLocatorId(),
            locatorName = req.locatorName,
            appId = req.appId,
            locatorType = req.locatorType,
            aosValue = req.aosValue,
            iosValue = req.iosValue,
            locatorDesc = req.locatorDesc,
            createdBy = req.createdBy,
            createdAt = Instant.now()
        )
        return toResponse(locatorRepository.save(entity))
    }

    fun update(locatorId: String, req: LocatorUpdateRequest): LocatorResponse {
        val entity = locatorRepository.findById(locatorId).orElseThrow { IllegalArgumentException("locator not found: $locatorId") }
        req.locatorName?.let { entity.locatorName = it }
        req.locatorType?.let { entity.locatorType = it }
        req.aosValue?.let { entity.aosValue = it }
        req.iosValue?.let { entity.iosValue = it }
        req.locatorDesc?.let { entity.locatorDesc = it }
        entity.updatedBy = req.updatedBy
        entity.updatedAt = Instant.now()
        return toResponse(locatorRepository.save(entity))
    }

    fun delete(locatorId: String) {
        locatorRepository.deleteById(locatorId)
    }

    private fun toResponse(e: LocatorEntity) = LocatorResponse(
        locatorId = e.locatorId,
        locatorName = e.locatorName,
        appId = e.appId,
        locatorType = e.locatorType,
        aosValue = e.aosValue,
        iosValue = e.iosValue,
        locatorDesc = e.locatorDesc
    )
}
