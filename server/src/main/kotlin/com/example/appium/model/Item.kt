package com.example.appium.model

import java.time.Instant
import java.util.UUID

data class Item(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String = "",
    val price: Double = 0.0,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)
