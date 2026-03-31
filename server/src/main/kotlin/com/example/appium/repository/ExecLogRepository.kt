package com.example.appium.repository

import com.example.appium.entity.ExecLogEntity
import org.springframework.data.jpa.repository.JpaRepository

interface ExecLogRepository : JpaRepository<ExecLogEntity, String> {
    fun findByResultIdOrderByCreatedAt(resultId: String): List<ExecLogEntity>
}
