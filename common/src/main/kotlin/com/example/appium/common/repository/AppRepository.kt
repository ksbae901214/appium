package com.example.appium.common.repository

import com.example.appium.common.entity.AppEntity
import org.springframework.data.jpa.repository.JpaRepository

interface AppRepository : JpaRepository<AppEntity, String> {
    fun findByUseYn(useYn: String): List<AppEntity>
    fun findFirstByIosPackageName(iosPackageName: String): AppEntity?
    fun findFirstByAosPackageName(aosPackageName: String): AppEntity?
}
