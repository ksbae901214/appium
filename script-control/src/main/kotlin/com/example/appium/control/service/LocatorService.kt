package com.example.appium.control.service

import com.example.appium.common.dto.LocatorDto
import com.example.appium.common.exception.ApiException
import com.example.appium.common.exception.ErrorCode
import com.example.appium.common.repository.AppRepository
import com.example.appium.common.repository.LocatorRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class LocatorService(
    private val appRepository: AppRepository,
    private val locatorRepository: LocatorRepository
) {

    fun getLocators(appId: String): List<LocatorDto> {
        if (!appRepository.existsById(appId)) throw ApiException(ErrorCode.APP_NOT_FOUND)
        val locators = locatorRepository.findByAppId(appId)
        if (locators.isEmpty()) throw ApiException(ErrorCode.LOCATOR_EMPTY)

        return locators.map {
            LocatorDto(
                locatorId = it.locatorId,
                type = when (it.locatorType) {
                    "0" -> "ID"
                    "1" -> "XPATH"
                    else -> it.locatorType ?: "ID"
                },
                aosValue = it.aosValue,
                iosValue = it.iosValue
            )
        }
    }
}
