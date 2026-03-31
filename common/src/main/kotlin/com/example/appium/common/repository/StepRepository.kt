package com.example.appium.common.repository

import com.example.appium.common.entity.StepEntity
import org.springframework.data.jpa.repository.JpaRepository

interface StepRepository : JpaRepository<StepEntity, String> {
    fun findByJobIdOrderBySortOrder(jobId: String): List<StepEntity>
    fun countByJobId(jobId: String): Int
}
