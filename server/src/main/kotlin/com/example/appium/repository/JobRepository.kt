package com.example.appium.repository

import com.example.appium.entity.JobEntity
import org.springframework.data.jpa.repository.JpaRepository

interface JobRepository : JpaRepository<JobEntity, String> {
    fun findByScIdOrderBySortOrder(scId: String): List<JobEntity>
}
