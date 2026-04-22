package com.example.appium.common.repository

import com.example.appium.common.entity.LocatorEntity
import org.springframework.data.jpa.repository.JpaRepository

interface LocatorRepository : JpaRepository<LocatorEntity, String> {
    fun findByAppId(appId: String): List<LocatorEntity>
}
