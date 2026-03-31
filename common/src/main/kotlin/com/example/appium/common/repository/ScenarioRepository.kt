package com.example.appium.common.repository

import com.example.appium.common.entity.ScenarioEntity
import org.springframework.data.jpa.repository.JpaRepository

interface ScenarioRepository : JpaRepository<ScenarioEntity, String> {
    fun findBySuIdOrderBySortOrder(suId: String): List<ScenarioEntity>
}
