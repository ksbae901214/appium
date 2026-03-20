package com.example.appium.dto

import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class CreateItemRequest(
    @field:NotBlank(message = "Name is required")
    @field:Size(min = 1, max = 255, message = "Name must be between 1 and 255 characters")
    val name: String,

    @field:Size(max = 1000, message = "Description must be at most 1000 characters")
    val description: String = "",

    @field:Min(value = 0, message = "Price must be non-negative")
    val price: Double = 0.0
)

data class UpdateItemRequest(
    @field:Size(min = 1, max = 255, message = "Name must be between 1 and 255 characters")
    val name: String? = null,

    @field:Size(max = 1000, message = "Description must be at most 1000 characters")
    val description: String? = null,

    @field:Min(value = 0, message = "Price must be non-negative")
    val price: Double? = null
)
