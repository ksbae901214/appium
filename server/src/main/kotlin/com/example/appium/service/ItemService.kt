package com.example.appium.service

import com.example.appium.dto.CreateItemRequest
import com.example.appium.dto.UpdateItemRequest
import com.example.appium.model.Item
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap

@Service
class ItemService {

    private val items = ConcurrentHashMap<String, Item>()

    fun findAll(): List<Item> =
        items.values.sortedByDescending { it.createdAt }

    fun findById(id: String): Item? =
        items[id]

    fun create(request: CreateItemRequest): Item {
        val item = Item(
            name = request.name,
            description = request.description,
            price = request.price
        )
        items[item.id] = item
        return item
    }

    fun update(id: String, request: UpdateItemRequest): Item? {
        val existing = items[id] ?: return null
        val updated = existing.copy(
            name = request.name ?: existing.name,
            description = request.description ?: existing.description,
            price = request.price ?: existing.price,
            updatedAt = Instant.now()
        )
        items[id] = updated
        return updated
    }

    fun delete(id: String): Boolean =
        items.remove(id) != null

    fun deleteAll() {
        items.clear()
    }
}
