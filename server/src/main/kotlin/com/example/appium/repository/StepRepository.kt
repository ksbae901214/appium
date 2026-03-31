package com.example.appium.repository

import com.example.appium.entity.StepEntity
import org.springframework.data.jpa.repository.JpaRepository

interface StepRepository : JpaRepository<StepEntity, String> {
    fun findByJobIdOrderBySortOrder(jobId: String): List<StepEntity>
    fun countByJobId(jobId: String): Int
}
