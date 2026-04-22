package com.example.appium.control.service

import com.example.appium.common.dto.AgentInfo
import com.example.appium.common.dto.AppInfo
import com.example.appium.common.dto.DeviceInfo
import com.example.appium.common.dto.LoginData
import com.example.appium.common.entity.UserEntity
import com.example.appium.common.exception.ApiException
import com.example.appium.common.exception.ErrorCode
import com.example.appium.common.repository.AppRepository
import com.example.appium.common.repository.DeviceRepository
import com.example.appium.common.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

@Service
class AuthService(
    private val userRepository: UserRepository,
    private val deviceRepository: DeviceRepository,
    private val appRepository: AppRepository
) {

    @Transactional
    fun login(userKey: String, agentOS: String): LoginData {
        val user = userRepository.findByUserKey(userKey)
            ?: throw ApiException(ErrorCode.INVALID_TOKEN)
        if (user.useYn != "Y") throw ApiException(ErrorCode.INVALID_TOKEN)

        val token = issueToken()
        user.authToken = token
        user.updatedAt = Instant.now()
        userRepository.save(user)

        val devices = deviceRepository.findAll()
            .filter { filterByAgentOS(it.osType, agentOS) }
            .map { DeviceInfo(deviceId = it.deviceId, deviceName = it.deviceName, udid = it.udid) }

        val apps = appRepository.findByUseYn("Y")
            .map { AppInfo(appId = it.appId, appName = it.appName) }

        return LoginData(
            agentInfo = AgentInfo(
                userId = user.userId,
                userName = user.userName,
                authToken = token
            ),
            deviceList = devices,
            appList = apps
        )
    }

    fun verifyToken(authToken: String): UserEntity {
        return userRepository.findByAuthToken(authToken)
            ?: throw ApiException(ErrorCode.INVALID_TOKEN)
    }

    /** 6자 16진수 토큰 */
    private fun issueToken(): String =
        UUID.randomUUID().toString().replace("-", "").take(6)

    /** MAC = iOS(1) only, WIN = android(0) only, etc. */
    private fun filterByAgentOS(osType: Int?, agentOS: String): Boolean = when (agentOS) {
        "MAC" -> osType == 1
        "WIN" -> osType == 0
        else -> true
    }
}
