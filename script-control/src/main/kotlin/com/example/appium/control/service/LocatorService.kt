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
        // appId는 DB 기본키(AP000001) 또는 번들 ID(kr.co.nicevan...) 모두 허용
        val resolvedAppId = when {
            appRepository.existsById(appId) -> appId
            else -> appRepository.findFirstByIosPackageName(appId)?.appId
                ?: appRepository.findFirstByAosPackageName(appId)?.appId
                ?: throw ApiException(ErrorCode.APP_NOT_FOUND)
        }
        val locators = locatorRepository.findByAppId(resolvedAppId)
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
