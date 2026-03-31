package com.example.appium.service

import com.example.appium.dto.ExecuteRequest
import com.example.appium.entity.StepResultEntity
import com.example.appium.entity.TestResultEntity
import com.example.appium.model.*
import com.example.appium.repository.StepResultRepository
import com.example.appium.repository.TestResultRepository
import com.example.appium.util.IdGenerator
import org.springframework.stereotype.Service
import org.springframework.transaction.support.TransactionTemplate
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

@Service
class ExecutionService(
    private val scriptService: ScriptService,
    private val appiumService: AppiumService,
    private val testResultRepository: TestResultRepository,
    private val stepResultRepository: StepResultRepository,
    private val idGenerator: IdGenerator,
    private val transactionTemplate: TransactionTemplate
) {

    fun findAllResults(): List<TestResult> =
        testResultRepository.findAllByOrderByExecStartTimeDesc().map { it.toModel() }

    fun findResultById(id: String): TestResult? =
        testResultRepository.findById(id).orElse(null)?.toModel()

    fun findResultsBySuiteId(suiteId: String): List<TestResult> =
        testResultRepository.findBySuId(suiteId).map { it.toModel() }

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

        val resultId = idGenerator.nextResultId()
        val entity = TestResultEntity(
            resultId = resultId,
            suId = suite.id,
            scId = scenario.id,
            resultStatus = "RUNNING",
            deviceName = request.deviceName,
            platform = request.platform.uppercase(),
            execDate = LocalDate.now(),
            execStartTime = Instant.now(),
            executedBy = request.executedBy.ifEmpty { "unknown" }
        )

        val saved = testResultRepository.save(entity)

        Thread {
            executeWithAppium(saved.resultId, suite, scenario)
        }.start()

        return saved.toModel(totalSteps = totalSteps)
    }

    fun stopExecution(resultId: String): TestResult? {
        val entity = testResultRepository.findById(resultId).orElse(null) ?: return null
        if (entity.resultStatus != "RUNNING") return entity.toModel()

        try {
            appiumService.deleteSession()
        } catch (_: Exception) { }

        entity.resultStatus = "STOPPED"
        entity.execEndTime = Instant.now()
        return testResultRepository.save(entity).toModel()
    }

    private fun executeWithAppium(resultId: String, suite: TestSuite, scenario: TestScenario) {
        try {
            val sessionId = appiumService.createSession(
                suite,
                findResultDeviceName(resultId),
                findResultOsVersion(resultId)
            )

            if (sessionId == null) {
                updateResultStatus(resultId, "ERROR", "Failed to create Appium session")
                return
            }

            Thread.sleep(1000)

            var orderCounter = 0
            var lastFailedStepId: String? = null

            for (job in scenario.jobs) {
                for (step in job.steps) {
                    val startTime = System.currentTimeMillis()
                    var stepStatus = "S"
                    var errorMsg = ""

                    try {
                        val success = executeStepByType(step)
                        if (!success) {
                            stepStatus = "F"
                            errorMsg = "Step failed: ${step.name}"
                            lastFailedStepId = step.id
                        }
                    } catch (e: Exception) {
                        stepStatus = "E"
                        errorMsg = e.message ?: "Unknown error"
                        lastFailedStepId = step.id
                    }

                    val duration = System.currentTimeMillis() - startTime
                    saveStepResult(resultId, step.id, stepStatus, errorMsg, duration, orderCounter++)
                }
            }

            appiumService.deleteSession()

            val finalStatus = if (lastFailedStepId == null) "S" else "F"
            updateResultFinal(resultId, finalStatus, lastFailedStepId)

        } catch (e: Exception) {
            try { appiumService.deleteSession() } catch (_: Exception) { }
            updateResultStatus(resultId, "ERROR", e.message ?: "Execution failed")
        }
    }

    private fun executeStepByType(step: TestStep): Boolean {
        val action = TestAction(
            type = try { ActionType.valueOf(step.stepAction.uppercase()) } catch (_: Exception) { ActionType.TAP },
            target = step.stepTarget,
            value = step.stepValue
        )

        return when (step.stepType.lowercase()) {
            "action" -> appiumService.executeAction(action)
            "assert" -> {
                val assert = TestAssert(
                    type = try { AssertType.valueOf(step.stepAction.uppercase()) } catch (_: Exception) { AssertType.ELEMENT_EXISTS },
                    target = step.stepTarget,
                    expected = step.stepExpected
                )
                appiumService.executeAssert(assert)
            }
            "manual" -> {
                Thread.sleep(step.stepValue.toLongOrNull() ?: 1000)
                true
            }
            else -> true
        }
    }

    private fun saveStepResult(
        resultId: String, stepId: String, status: String,
        errorMessage: String, durationMs: Long, execOrder: Int
    ) {
        transactionTemplate.execute {
            val result = testResultRepository.findById(resultId).orElse(null) ?: return@execute
            val stepResult = StepResultEntity(
                stepResultId = UUID.randomUUID().toString().take(20),
                testResult = result,
                stepId = stepId,
                stepStatus = status,
                errorMessage = errorMessage,
                durationMs = durationMs,
                execOrder = execOrder
            )
            stepResultRepository.save(stepResult)
        }
    }

    private fun updateResultStatus(resultId: String, status: String, errorMessage: String = "") {
        transactionTemplate.execute {
            val entity = testResultRepository.findById(resultId).orElse(null) ?: return@execute
            entity.resultStatus = status
            entity.execEndTime = Instant.now()
            testResultRepository.save(entity)
        }
    }

    private fun updateResultFinal(resultId: String, status: String, lastStepId: String?) {
        transactionTemplate.execute {
            val entity = testResultRepository.findById(resultId).orElse(null) ?: return@execute
            entity.resultStatus = status
            entity.lastStepId = lastStepId
            entity.execEndTime = Instant.now()
            testResultRepository.save(entity)
        }
    }

    private fun findResultDeviceName(resultId: String): String =
        testResultRepository.findById(resultId).orElse(null)?.deviceName ?: "배규식의 iPhone"

    private fun findResultOsVersion(resultId: String): String =
        testResultRepository.findById(resultId).orElse(null)?.platform ?: "18.6"
}

fun TestResultEntity.toModel(totalSteps: Int = 0): TestResult {
    val stepResultModels = stepResults.map {
        StepResult(
            stepId = it.stepId ?: "",
            stepName = "",
            status = when (it.stepStatus) {
                "S" -> TestStatus.PASSED
                "F" -> TestStatus.FAILED
                "E" -> TestStatus.ERROR
                else -> TestStatus.PENDING
            },
            errorMessage = it.errorMessage,
            screenshotPath = it.screenshotPath,
            duration = it.durationMs
        )
    }

    return TestResult(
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
            "WAITING_MANUAL" -> TestStatus.WAITING_MANUAL
            else -> TestStatus.PENDING
        },
        platform = try { Platform.valueOf(platform) } catch (_: Exception) { Platform.IOS },
        deviceName = deviceName,
        totalSteps = totalSteps,
        passedSteps = stepResultModels.count { it.status == TestStatus.PASSED },
        failedSteps = stepResultModels.count { it.status != TestStatus.PASSED },
        startedAt = execStartTime,
        completedAt = execEndTime,
        stepResults = stepResultModels,
        executedBy = executedBy
    )
}
