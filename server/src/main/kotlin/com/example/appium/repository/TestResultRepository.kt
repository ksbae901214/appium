package com.example.appium.repository

import com.example.appium.entity.TestResultEntity
import org.springframework.data.jpa.repository.JpaRepository

interface TestResultRepository : JpaRepository<TestResultEntity, String> {
    fun findAllByOrderByExecStartTimeDesc(): List<TestResultEntity>
    fun findBySuId(suId: String): List<TestResultEntity>
}
