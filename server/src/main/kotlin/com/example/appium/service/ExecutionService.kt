package com.example.appium.service

import com.example.appium.dto.ExecuteRequest
import com.example.appium.model.*
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap

@Service
class ExecutionService(
    private val scriptService: ScriptService,
    private val appiumService: AppiumService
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

        Thread {
            executeWithAppium(result, suite, scenario)
        }.start()

        return results[result.id]
    }

    fun stopExecution(resultId: String): TestResult? {
        val result = results[resultId] ?: return null
        if (result.status != TestStatus.RUNNING) return result

        try {
            appiumService.deleteSession()
        } catch (_: Exception) {}

        val stopped = result.copy(
            status = TestStatus.STOPPED,
            completedAt = Instant.now()
        )
        results[resultId] = stopped
        return stopped
    }

    private fun executeWithAppium(result: TestResult, suite: TestSuite, scenario: TestScenario) {
        try {
            val sessionId = appiumService.createSession(
                suite,
                result.deviceName.ifEmpty { "배규식의 iPhone" },
                result.osVersion.ifEmpty { "18.6" }
            )

            if (sessionId == null) {
                val failed = result.copy(
                    status = TestStatus.ERROR,
                    errorMessage = "Failed to create Appium session",
                    completedAt = Instant.now()
                )
                results[result.id] = failed
                return
            }

            Thread.sleep(1000)

            val stepResults = mutableListOf<StepResult>()

            for (job in scenario.jobs) {
                for (step in job.steps) {
                    val startTime = System.currentTimeMillis()
                    var stepStatus = TestStatus.PASSED
                    var errorMsg = ""

                    try {
                        for (action in step.actions) {
                            val success = appiumService.executeAction(action)
                            if (!success) {
                                stepStatus = TestStatus.FAILED
                                errorMsg = "Action failed: ${action.type} on '${action.target}'"
                                break
                            }
                            Thread.sleep(100)
                        }

                        if (stepStatus == TestStatus.PASSED) {
                            for (assert in step.asserts) {
                                val success = appiumService.executeAssert(assert)
                                if (!success) {
                                    stepStatus = TestStatus.FAILED
                                    errorMsg = "Assert failed: ${assert.type} on '${assert.target}'"
                                    break
                                }
                            }
                        }
                    } catch (e: Exception) {
                        stepStatus = TestStatus.ERROR
                        errorMsg = e.message ?: "Unknown error"
                    }

                    stepResults.add(
                        StepResult(
                            stepId = step.id,
                            stepName = step.name,
                            status = stepStatus,
                            errorMessage = errorMsg,
                            duration = System.currentTimeMillis() - startTime
                        )
                    )

                    val running = result.copy(
                        passedSteps = stepResults.count { it.status == TestStatus.PASSED },
                        failedSteps = stepResults.count { it.status != TestStatus.PASSED },
                        stepResults = stepResults.toList()
                    )
                    results[result.id] = running
                }
            }

            appiumService.deleteSession()

            val allPassed = stepResults.all { it.status == TestStatus.PASSED }
            val completed = result.copy(
                status = if (allPassed) TestStatus.PASSED else TestStatus.FAILED,
                passedSteps = stepResults.count { it.status == TestStatus.PASSED },
                failedSteps = stepResults.count { it.status != TestStatus.PASSED },
                completedAt = Instant.now(),
                stepResults = stepResults.toList()
            )
            results[result.id] = completed

        } catch (e: Exception) {
            try { appiumService.deleteSession() } catch (_: Exception) {}

            val errored = result.copy(
                status = TestStatus.ERROR,
                errorMessage = e.message ?: "Execution failed",
                completedAt = Instant.now()
            )
            results[result.id] = errored
        }
    }

    fun deleteAll() {
        results.clear()
    }
}
