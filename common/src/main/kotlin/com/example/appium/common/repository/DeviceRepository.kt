package com.example.appium.common.repository

import com.example.appium.common.entity.DeviceEntity
import org.springframework.data.jpa.repository.JpaRepository

interface DeviceRepository : JpaRepository<DeviceEntity, String> {
    fun findByUdid(udid: String): DeviceEntity?
    fun findByOsType(osType: Int): List<DeviceEntity>
}
