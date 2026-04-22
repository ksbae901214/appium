package com.example.appium.common.repository

import com.example.appium.common.entity.ScenarioEntity
import org.springframework.data.jpa.repository.JpaRepository

interface ScenarioRepository : JpaRepository<ScenarioEntity, String> {
    fun findByAppId(appId: String): List<ScenarioEntity>
    fun findByDeviceId(deviceId: String): List<ScenarioEntity>
    fun findByAppIdAndDeviceId(appId: String, deviceId: String): List<ScenarioEntity>
}
