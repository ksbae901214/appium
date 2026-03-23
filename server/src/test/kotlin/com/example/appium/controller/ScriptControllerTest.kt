package com.example.appium.controller

import com.example.appium.service.ExecutionService
import com.example.appium.service.ScriptService
import com.fasterxml.jackson.databind.ObjectMapper
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*

@SpringBootTest
@AutoConfigureMockMvc
class ScriptControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Autowired
    private lateinit var scriptService: ScriptService

    @Autowired
    private lateinit var executionService: ExecutionService

    @BeforeEach
    fun setUp() {
        scriptService.deleteAll()
        executionService.deleteAll()
    }

    @Test
    fun `GET health returns UP`() {
        mockMvc.perform(get("/api/health"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.status").value("UP"))
    }

    @Test
    fun `GET root returns 200`() {
        mockMvc.perform(get("/"))
            .andExpect(status().isOk)
    }

    @Test
    fun `POST creates suite and returns 201`() {
        val body = mapOf("name" to "Test Suite", "platform" to "IOS", "bundleId" to "com.test")

        mockMvc.perform(
            post("/api/v1/scripts/suites")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body))
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.name").value("Test Suite"))
            .andExpect(jsonPath("$.platform").value("IOS"))
            .andExpect(jsonPath("$.bundleId").value("com.test"))
    }

    @Test
    fun `GET list returns all suites`() {
        scriptService.createSuite(com.example.appium.dto.CreateTestSuiteRequest(name = "A"))
        scriptService.createSuite(com.example.appium.dto.CreateTestSuiteRequest(name = "B"))

        mockMvc.perform(get("/api/v1/scripts/suites"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.total").value(2))
    }

    @Test
    fun `GET suite by id returns 404 when not found`() {
        mockMvc.perform(get("/api/v1/scripts/suites/nonexistent"))
            .andExpect(status().isNotFound)
    }

    @Test
    fun `DELETE suite returns 204`() {
        val suite = scriptService.createSuite(com.example.appium.dto.CreateTestSuiteRequest(name = "Delete"))

        mockMvc.perform(delete("/api/v1/scripts/suites/${suite.id}"))
            .andExpect(status().isNoContent)
    }

    @Test
    fun `POST execution run returns result`() {
        val suite = scriptService.createSuite(com.example.appium.dto.CreateTestSuiteRequest(name = "Run Test"))
        scriptService.addScenario(suite.id, com.example.appium.dto.CreateScenarioRequest(name = "Scenario"))

        val body = mapOf("suiteId" to suite.id, "platform" to "IOS", "deviceName" to "iPhone 16")

        mockMvc.perform(
            post("/api/v1/execution/run")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.resultId").exists())
            .andExpect(jsonPath("$.status").exists())
    }

    @Test
    fun `GET execution results returns list`() {
        mockMvc.perform(get("/api/v1/execution/results"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.total").value(0))
    }

    @Test
    fun `GET unknown path returns 404`() {
        mockMvc.perform(get("/nonexistent"))
            .andExpect(status().isNotFound)
    }
}
