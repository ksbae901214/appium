package com.example.appium.dto

import com.example.appium.model.Item
import java.time.Instant

data class ItemResponse(
    val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val createdAt: Instant,
    val updatedAt: Instant
) {
    companion object {
        fun from(item: Item): ItemResponse = ItemResponse(
            id = item.id,
            name = item.name,
            description = item.description,
            price = item.price,
            createdAt = item.createdAt,
            updatedAt = item.updatedAt
        )
    }
}

data class ItemListResponse(
    val items: List<ItemResponse>,
    val total: Int
)
