package com.example.appium.common.repository

import com.example.appium.common.entity.TestResultEntity
import org.springframework.data.jpa.repository.JpaRepository

interface TestResultRepository : JpaRepository<TestResultEntity, String> {
    fun findAllByOrderByExecStartTimeDesc(): List<TestResultEntity>
    fun findBySuId(suId: String): List<TestResultEntity>
}
