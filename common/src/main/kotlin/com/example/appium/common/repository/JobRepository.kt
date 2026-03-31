package com.example.appium.common.repository

import com.example.appium.common.entity.JobEntity
import org.springframework.data.jpa.repository.JpaRepository

interface JobRepository : JpaRepository<JobEntity, String> {
    fun findByScIdOrderBySortOrder(scId: String): List<JobEntity>
}
