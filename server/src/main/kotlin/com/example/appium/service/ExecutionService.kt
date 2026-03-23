package com.example.appium.service

import com.example.appium.dto.ExecuteRequest
import com.example.appium.model.*
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap

@Service
class ExecutionService(
    private val scriptService: ScriptService
) {

    private val results = ConcurrentHashMap<String, TestResult>()

    fun findAllResults(): List<TestResult> =
        results.values.sortedByDescending { it.createdAt }

    fun findResultById(id: String): TestResult? =
        results[id]

    fun findResultsBySuiteId(suiteId: String): List<TestResult> =
        results.values.filter { it.suiteId == suiteId }.sortedByDescending { it.createdAt }

    fun execute(request: ExecuteRequest): TestResult? {
        val suite = scriptService.findSuiteById(request.suiteId) ?: return null

        val scenarios = if (request.scenarioId != null) {
            suite.scenarios.filter { it.id == request.scenarioId }
        } else {
            suite.scenarios
        }

        if (scenarios.isEmpty()) return null

        val scenario = scenarios.first()
        val totalSteps = scenario.jobs.sumOf { it.steps.size }

        val result = TestResult(
            suiteId = suite.id,
            suiteName = suite.name,
            scenarioId = scenario.id,
            scenarioName = scenario.name,
            status = TestStatus.RUNNING,
            platform = Platform.valueOf(request.platform.uppercase()),
            deviceName = request.deviceName,
            osVersion = request.osVersion,
            totalSteps = totalSteps,
            startedAt = Instant.now()
        )

        results[result.id] = result

        // 실제 Appium 실행은 비동기로 처리 (현재는 시뮬레이션)
        simulateExecution(result, scenario)

        return results[result.id]
    }

    fun stopExecution(resultId: String): TestResult? {
        val result = results[resultId] ?: return null
        if (result.status != TestStatus.RUNNING) return result

        val stopped = result.copy(
            status = TestStatus.STOPPED,
            completedAt = Instant.now()
        )
        results[resultId] = stopped
        return stopped
    }

    private fun simulateExecution(result: TestResult, scenario: TestScenario) {
        val stepResults = scenario.jobs.flatMap { job ->
            job.steps.map { step ->
                StepResult(
                    stepId = step.id,
                    stepName = step.name,
                    status = TestStatus.PASSED,
                    duration = (100..2000).random().toLong()
                )
            }
        }

        val allPassed = stepResults.all { it.status == TestStatus.PASSED }
        val updated = result.copy(
            status = if (allPassed) TestStatus.PASSED else TestStatus.FAILED,
            passedSteps = stepResults.count { it.status == TestStatus.PASSED },
            failedSteps = stepResults.count { it.status == TestStatus.FAILED },
            completedAt = Instant.now(),
            stepResults = stepResults
        )
        results[result.id] = updated
    }

    fun deleteAll() {
        results.clear()
    }
}
