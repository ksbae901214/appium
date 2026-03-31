package com.example.appium.control.controller

import com.example.appium.common.dto.*
import com.example.appium.control.service.ExecutionService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/execution")
class ExecutionController(
    private val executionService: ExecutionService
) {

    @PostMapping("/run")
    fun executeTest(@RequestBody request: ExecuteRequest): ResponseEntity<Any> {
        val result = executionService.execute(request)
            ?: return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse(404, "Suite or Scenario not found"))
        return ResponseEntity.ok(
            ExecuteResponse(
                resultId = result.id,
                status = result.status.name,
                message = "Test execution started"
            )
        )
    }

    @PostMapping("/stop/{resultId}")
    fun stopExecution(@PathVariable resultId: String): ResponseEntity<Any> {
        val result = executionService.stopExecution(resultId)
            ?: return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse(404, "Result not found: $resultId"))
        return ResponseEntity.ok(result)
    }

    @GetMapping("/results")
    fun listResults(): ResponseEntity<TestResultListResponse> {
        val results = executionService.findAllResults()
        return ResponseEntity.ok(TestResultListResponse(results = results, total = results.size))
    }

    @GetMapping("/results/{id}")
    fun getResult(@PathVariable id: String): ResponseEntity<Any> {
        val result = executionService.findResultById(id)
            ?: return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse(404, "Result not found: $id"))
        return ResponseEntity.ok(result)
    }

    @GetMapping("/results/suite/{suiteId}")
    fun getResultsBySuite(@PathVariable suiteId: String): ResponseEntity<TestResultListResponse> {
        val results = executionService.findResultsBySuiteId(suiteId)
        return ResponseEntity.ok(TestResultListResponse(results = results, total = results.size))
    }
}
