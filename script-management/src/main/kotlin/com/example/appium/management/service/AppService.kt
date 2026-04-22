package com.example.appium.management.service

import com.example.appium.common.dto.AppCreateRequest
import com.example.appium.common.dto.AppResponse
import com.example.appium.common.dto.AppUpdateRequest
import com.example.appium.common.entity.AppEntity
import com.example.appium.common.repository.AppRepository
import com.example.appium.common.util.IdGenerator
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Service
@Transactional
class AppService(
    private val appRepository: AppRepository,
    private val idGenerator: IdGenerator
) {

    @Transactional(readOnly = true)
    fun list(): List<AppResponse> = appRepository.findAll().map(::toResponse)

    fun create(req: AppCreateRequest): AppResponse {
        val entity = AppEntity(
            appId = idGenerator.nextAppId(),
            appName = req.appName,
            aosPackageName = req.aosPackageName,
            iosPackageName = req.iosPackageName,
            createdBy = req.createdBy,
            createdAt = Instant.now()
        )
        return toResponse(appRepository.save(entity))
    }

    fun update(appId: String, req: AppUpdateRequest): AppResponse {
        val entity = appRepository.findById(appId).orElseThrow { IllegalArgumentException("app not found: $appId") }
        req.appName?.let { entity.appName = it }
        req.aosPackageName?.let { entity.aosPackageName = it }
        req.iosPackageName?.let { entity.iosPackageName = it }
        req.useYn?.let { entity.useYn = it }
        entity.updatedBy = req.updatedBy
        entity.updatedAt = Instant.now()
        return toResponse(appRepository.save(entity))
    }

    fun delete(appId: String) {
        appRepository.deleteById(appId)
    }

    private fun toResponse(e: AppEntity) = AppResponse(
        appId = e.appId,
        appName = e.appName,
        aosPackageName = e.aosPackageName,
        iosPackageName = e.iosPackageName,
        useYn = e.useYn
    )
}
