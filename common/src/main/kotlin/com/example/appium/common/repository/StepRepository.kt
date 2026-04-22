package com.example.appium.common.repository

import com.example.appium.common.entity.StepEntity
import org.springframework.data.jpa.repository.JpaRepository

interface StepRepository : JpaRepository<StepEntity, String> {
    fun findByJobIdOrderByStepSeq(jobId: String): List<StepEntity>
}
