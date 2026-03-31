package com.example.appium.common.repository

import com.example.appium.common.entity.SuiteEntity
import org.springframework.data.jpa.repository.JpaRepository

interface SuiteRepository : JpaRepository<SuiteEntity, String> {
    fun findAllByOrderByCreatedAtDesc(): List<SuiteEntity>
}
