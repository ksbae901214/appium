package com.example.appium.management.controller

import com.example.appium.common.dto.*
import com.example.appium.management.service.ScriptService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/scripts")
class ScriptController(
    private val scriptService: ScriptService
) {

    @GetMapping("/suites")
    fun listSuites(): ResponseEntity<TestSuiteListResponse> {
        val suites = scriptService.findAllSuites()
        return ResponseEntity.ok(TestSuiteListResponse(suites = suites, total = suites.size))
    }

    @GetMapping("/suites/{id}")
    fun getSuite(@PathVariable id: String): ResponseEntity<Any> {
        val suite = scriptService.findSuiteById(id)
            ?: return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse(404, "Suite not found: $id"))
        return ResponseEntity.ok(suite)
    }

    @PostMapping("/suites")
    fun createSuite(@Valid @RequestBody request: CreateTestSuiteRequest): ResponseEntity<Any> {
        val suite = scriptService.createSuite(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(suite)
    }

    @PutMapping("/suites/{id}")
    fun updateSuite(
        @PathVariable id: String,
        @Valid @RequestBody request: UpdateTestSuiteRequest
    ): ResponseEntity<Any> {
        val updated = scriptService.updateSuite(id, request)
            ?: return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse(404, "Suite not found: $id"))
        return ResponseEntity.ok(updated)
    }

    @DeleteMapping("/suites/{id}")
    fun deleteSuite(@PathVariable id: String): ResponseEntity<Any> {
        if (!scriptService.deleteSuite(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse(404, "Suite not found: $id"))
        }
        return ResponseEntity.noContent().build()
    }

    @PostMapping("/suites/{suiteId}/scenarios")
    fun addScenario(
        @PathVariable suiteId: String,
        @Valid @RequestBody request: CreateScenarioRequest
    ): ResponseEntity<Any> {
        val updated = scriptService.addScenario(suiteId, request)
            ?: return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse(404, "Suite not found: $suiteId"))
        return ResponseEntity.status(HttpStatus.CREATED).body(updated)
    }

    @PostMapping("/suites/{suiteId}/scenarios/{scenarioId}/jobs")
    fun addJob(
        @PathVariable suiteId: String,
        @PathVariable scenarioId: String,
        @Valid @RequestBody request: CreateJobRequest
    ): ResponseEntity<Any> {
        val updated = scriptService.addJob(suiteId, scenarioId, request)
            ?: return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse(404, "Suite or Scenario not found"))
        return ResponseEntity.status(HttpStatus.CREATED).body(updated)
    }

    @PostMapping("/suites/{suiteId}/scenarios/{scenarioId}/jobs/{jobId}/steps")
    fun addStep(
        @PathVariable suiteId: String,
        @PathVariable scenarioId: String,
        @PathVariable jobId: String,
        @Valid @RequestBody request: CreateStepRequest
    ): ResponseEntity<Any> {
        val updated = scriptService.addStep(suiteId, scenarioId, jobId, request)
            ?: return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse(404, "Suite, Scenario, or Job not found"))
        return ResponseEntity.status(HttpStatus.CREATED).body(updated)
    }

    @PutMapping("/suites/{suiteId}/scenarios/{scenarioId}/jobs/{jobId}/steps/{stepId}")
    fun updateStep(
        @PathVariable suiteId: String,
        @PathVariable scenarioId: String,
        @PathVariable jobId: String,
        @PathVariable stepId: String,
        @Valid @RequestBody request: CreateStepRequest
    ): ResponseEntity<Any> {
        val updated = scriptService.updateStep(suiteId, scenarioId, jobId, stepId, request)
            ?: return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse(404, "Step not found"))
        return ResponseEntity.ok(updated)
    }

    @DeleteMapping("/suites/{suiteId}/scenarios/{scenarioId}/jobs/{jobId}/steps/{stepId}")
    fun deleteStep(
        @PathVariable suiteId: String,
        @PathVariable scenarioId: String,
        @PathVariable jobId: String,
        @PathVariable stepId: String
    ): ResponseEntity<Any> {
        val updated = scriptService.deleteStep(suiteId, scenarioId, jobId, stepId)
            ?: return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse(404, "Step not found"))
        return ResponseEntity.ok(updated)
    }
}
