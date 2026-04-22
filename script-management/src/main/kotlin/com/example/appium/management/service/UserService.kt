package com.example.appium.management.service

import com.example.appium.common.dto.UserCreateRequest
import com.example.appium.common.dto.UserResponse
import com.example.appium.common.dto.UserUpdateRequest
import com.example.appium.common.entity.UserEntity
import com.example.appium.common.repository.UserRepository
import com.example.appium.common.util.IdGenerator
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Service
@Transactional
class UserService(
    private val userRepository: UserRepository,
    private val idGenerator: IdGenerator
) {

    @Transactional(readOnly = true)
    fun list(): List<UserResponse> = userRepository.findAll().map(::toResponse)

    fun create(req: UserCreateRequest): UserResponse {
        val entity = UserEntity(
            userId = idGenerator.nextUserId(),
            userName = req.userName,
            userKey = req.userKey,
            createdBy = req.createdBy,
            createdAt = Instant.now()
        )
        return toResponse(userRepository.save(entity))
    }

    fun update(userId: String, req: UserUpdateRequest): UserResponse {
        val entity = userRepository.findById(userId).orElseThrow { IllegalArgumentException("user not found: $userId") }
        req.userName?.let { entity.userName = it }
        req.useYn?.let { entity.useYn = it }
        entity.updatedBy = req.updatedBy
        entity.updatedAt = Instant.now()
        return toResponse(userRepository.save(entity))
    }

    fun delete(userId: String) {
        userRepository.deleteById(userId)
    }

    private fun toResponse(e: UserEntity) = UserResponse(
        userId = e.userId,
        userName = e.userName,
        userKey = e.userKey,
        authToken = e.authToken,
        useYn = e.useYn
    )
}
