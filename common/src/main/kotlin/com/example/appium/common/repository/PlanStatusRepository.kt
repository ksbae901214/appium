package com.example.appium.common.repository

import com.example.appium.common.entity.PlanStatusEntity
import org.springframework.data.jpa.repository.JpaRepository

interface PlanStatusRepository : JpaRepository<PlanStatusEntity, String> {
    fun findByPlanGroupId(planGroupId: String): List<PlanStatusEntity>
    fun findByPlanStatus(planStatus: String): List<PlanStatusEntity>
    fun findByDeviceIdAndPlanStatus(deviceId: String, planStatus: String): List<PlanStatusEntity>
    fun findFirstByDeviceIdAndPlanStatusOrderByCreatedAtAsc(deviceId: String, planStatus: String): PlanStatusEntity?
    fun deleteByPlanGroupId(planGroupId: String)
}
