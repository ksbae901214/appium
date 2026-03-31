package com.example.appium.common.repository

import com.example.appium.common.entity.DeviceEntity
import org.springframework.data.jpa.repository.JpaRepository

interface DeviceRepository : JpaRepository<DeviceEntity, String> {
    fun findByStatus(status: String): List<DeviceEntity>
    fun findByUdid(udid: String): DeviceEntity?
}
