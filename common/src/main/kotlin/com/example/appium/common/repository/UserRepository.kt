package com.example.appium.common.repository

import com.example.appium.common.entity.UserEntity
import org.springframework.data.jpa.repository.JpaRepository

interface UserRepository : JpaRepository<UserEntity, String> {
    fun findByUserKey(userKey: String): UserEntity?
    fun findByAuthToken(authToken: String): UserEntity?
}
