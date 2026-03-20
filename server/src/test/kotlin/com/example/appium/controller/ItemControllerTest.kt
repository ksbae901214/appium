package com.example.appium.controller

import com.example.appium.service.ItemService
import com.fasterxml.jackson.databind.ObjectMapper
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest
@AutoConfigureMockMvc
class ItemControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Autowired
    private lateinit var itemService: ItemService

    @BeforeEach
    fun setUp() {
        itemService.deleteAll()
    }

    @Test
    fun `GET health returns UP`() {
        mockMvc.perform(get("/api/health"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.status").value("UP"))
    }

    @Test
    fun `POST creates item and returns 201`() {
        val body = mapOf("name" to "New Item", "description" to "Test", "price" to 19.99)

        mockMvc.perform(
            post("/api/v1/items")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body))
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.name").value("New Item"))
            .andExpect(jsonPath("$.price").value(19.99))
            .andExpect(jsonPath("$.id").exists())
    }

    @Test
    fun `POST with blank name returns 400`() {
        val body = mapOf("name" to "", "price" to 10.0)

        mockMvc.perform(
            post("/api/v1/items")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body))
        )
            .andExpect(status().isBadRequest)
    }

    @Test
    fun `GET list returns all items`() {
        itemService.create(com.example.appium.dto.CreateItemRequest(name = "A"))
        itemService.create(com.example.appium.dto.CreateItemRequest(name = "B"))

        mockMvc.perform(get("/api/v1/items"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.total").value(2))
            .andExpect(jsonPath("$.items").isArray)
    }

    @Test
    fun `GET by id returns item`() {
        val item = itemService.create(com.example.appium.dto.CreateItemRequest(name = "Find"))

        mockMvc.perform(get("/api/v1/items/${item.id}"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.name").value("Find"))
    }

    @Test
    fun `GET by id returns 404 when not found`() {
        mockMvc.perform(get("/api/v1/items/non-existent"))
            .andExpect(status().isNotFound)
    }

    @Test
    fun `PUT updates item`() {
        val item = itemService.create(
            com.example.appium.dto.CreateItemRequest(name = "Old", price = 5.0)
        )
        val body = mapOf("name" to "New", "price" to 15.0)

        mockMvc.perform(
            put("/api/v1/items/${item.id}")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.name").value("New"))
            .andExpect(jsonPath("$.price").value(15.0))
    }

    @Test
    fun `DELETE removes item and returns 204`() {
        val item = itemService.create(com.example.appium.dto.CreateItemRequest(name = "Delete"))

        mockMvc.perform(delete("/api/v1/items/${item.id}"))
            .andExpect(status().isNoContent)
    }

    @Test
    fun `DELETE returns 404 when not found`() {
        mockMvc.perform(delete("/api/v1/items/non-existent"))
            .andExpect(status().isNotFound)
    }

    @Test
    fun `GET root returns 200`() {
        mockMvc.perform(get("/"))
            .andExpect(status().isOk)
    }

    @Test
    fun `GET favicon returns 404 not 500`() {
        mockMvc.perform(get("/favicon.ico"))
            .andExpect(status().isNotFound)
    }

    @Test
    fun `GET unknown path returns 404 not 500`() {
        mockMvc.perform(get("/nonexistent/path"))
            .andExpect(status().isNotFound)
    }
}
