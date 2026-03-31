package com.example.appium.management.controller

import com.example.appium.common.dto.ErrorResponse
import com.example.appium.common.dto.TestResultListResponse
import com.example.appium.common.entity.TestResultEntity
import com.example.appium.common.model.*
import com.example.appium.common.repository.TestResultRepository
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/results")
class ResultController(
    private val testResultRepository: TestResultRepository
) {

    @GetMapping
    fun listResults(): ResponseEntity<TestResultListResponse> {
        val results = testResultRepository.findAllByOrderByExecStartTimeDesc().map { it.toResultModel() }
        return ResponseEntity.ok(TestResultListResponse(results = results, total = results.size))
    }

    @GetMapping("/{id}")
    fun getResult(@PathVariable id: String): ResponseEntity<Any> {
        val entity = testResultRepository.findById(id).orElse(null)
            ?: return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse(404, "Result not found: $id"))
        return ResponseEntity.ok(entity.toResultModel())
    }
}

private fun TestResultEntity.toResultModel(): TestResult = TestResult(
    id = resultId,
    suiteId = suId ?: "",
    suiteName = "",
    scenarioId = scId ?: "",
    scenarioName = "",
    status = when (resultStatus) {
        "RUNNING" -> TestStatus.RUNNING
        "S" -> TestStatus.PASSED
        "F" -> TestStatus.FAILED
        "ERROR" -> TestStatus.ERROR
        "STOPPED" -> TestStatus.STOPPED
        else -> TestStatus.PENDING
    },
    platform = try { Platform.valueOf(platform) } catch (_: Exception) { Platform.IOS },
    deviceName = deviceName,
    startedAt = execStartTime,
    completedAt = execEndTime,
    executedBy = executedBy
)
