package com.example.appium.common.repository

import com.example.appium.common.entity.StepResultEntity
import org.springframework.data.jpa.repository.JpaRepository

interface StepResultRepository : JpaRepository<StepResultEntity, String> {
    fun findByResultIdOrderByExecOrder(resultId: String): List<StepResultEntity>
}
