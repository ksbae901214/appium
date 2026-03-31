package com.example.appium.repository

import com.example.appium.entity.DeviceEntity
import org.springframework.data.jpa.repository.JpaRepository

interface DeviceRepository : JpaRepository<DeviceEntity, String> {
    fun findByStatus(status: String): List<DeviceEntity>
    fun findByUdid(udid: String): DeviceEntity?
}
