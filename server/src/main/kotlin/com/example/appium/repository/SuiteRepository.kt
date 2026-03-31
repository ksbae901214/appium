package com.example.appium.repository

import com.example.appium.entity.SuiteEntity
import org.springframework.data.jpa.repository.JpaRepository

interface SuiteRepository : JpaRepository<SuiteEntity, String> {
    fun findAllByOrderByCreatedAtDesc(): List<SuiteEntity>
}
