package com.example.appium.common.repository

import com.example.appium.common.entity.ExecLogEntity
import org.springframework.data.jpa.repository.JpaRepository

interface ExecLogRepository : JpaRepository<ExecLogEntity, String> {
    fun findByResultIdOrderByCreatedAt(resultId: String): List<ExecLogEntity>
}
