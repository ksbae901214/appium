package com.example.appium.repository

import com.example.appium.entity.ScenarioEntity
import org.springframework.data.jpa.repository.JpaRepository

interface ScenarioRepository : JpaRepository<ScenarioEntity, String> {
    fun findBySuIdOrderBySortOrder(suId: String): List<ScenarioEntity>
}
