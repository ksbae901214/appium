package com.example.appium.controller

import com.example.appium.dto.CreateItemRequest
import com.example.appium.dto.ErrorResponse
import com.example.appium.dto.ItemListResponse
import com.example.appium.dto.ItemResponse
import com.example.appium.dto.UpdateItemRequest
import com.example.appium.service.ItemService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/items")
class ItemController(
    private val itemService: ItemService
) {

    @GetMapping
    fun listItems(): ResponseEntity<ItemListResponse> {
        val items = itemService.findAll()
        val response = ItemListResponse(
            items = items.map { ItemResponse.from(it) },
            total = items.size
        )
        return ResponseEntity.ok(response)
    }

    @GetMapping("/{id}")
    fun getItem(@PathVariable id: String): ResponseEntity<Any> {
        val item = itemService.findById(id)
            ?: return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse(404, "Item not found: $id"))
        return ResponseEntity.ok(ItemResponse.from(item))
    }

    @PostMapping
    fun createItem(@Valid @RequestBody request: CreateItemRequest): ResponseEntity<ItemResponse> {
        val item = itemService.create(request)
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ItemResponse.from(item))
    }

    @PutMapping("/{id}")
    fun updateItem(
        @PathVariable id: String,
        @Valid @RequestBody request: UpdateItemRequest
    ): ResponseEntity<Any> {
        val updated = itemService.update(id, request)
            ?: return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse(404, "Item not found: $id"))
        return ResponseEntity.ok(ItemResponse.from(updated))
    }

    @DeleteMapping("/{id}")
    fun deleteItem(@PathVariable id: String): ResponseEntity<Any> {
        val deleted = itemService.delete(id)
        if (!deleted) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse(404, "Item not found: $id"))
        }
        return ResponseEntity.noContent().build()
    }
}
