package com.example.appium.management.controller

import com.example.appium.common.dto.UserCreateRequest
import com.example.appium.common.dto.UserResponse
import com.example.appium.common.dto.UserUpdateRequest
import com.example.appium.management.service.UserService
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/users")
class UserController(private val userService: UserService) {

    @GetMapping
    fun list(): List<UserResponse> = userService.list()

    @PostMapping
    fun create(@RequestBody req: UserCreateRequest): UserResponse = userService.create(req)

    @PutMapping("/{userId}")
    fun update(@PathVariable userId: String, @RequestBody req: UserUpdateRequest): UserResponse =
        userService.update(userId, req)

    @DeleteMapping("/{userId}")
    fun delete(@PathVariable userId: String) = userService.delete(userId)
}
