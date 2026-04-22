package com.example.appium.common.repository

import com.example.appium.common.entity.PlanGroupEntity
import org.springframework.data.jpa.repository.JpaRepository

interface PlanGroupRepository : JpaRepository<PlanGroupEntity, String>
