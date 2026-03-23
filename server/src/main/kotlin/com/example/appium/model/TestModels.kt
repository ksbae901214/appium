package com.example.appium.model

import java.time.Instant
import java.util.UUID

enum class Platform { IOS, ANDROID }
enum class TestStatus { PENDING, RUNNING, PASSED, FAILED, ERROR, STOPPED }
enum class ActionType { TAP, TAP_COORDINATE, SEND_KEYS, SWIPE, SCROLL, WAIT, BACK, LAUNCH_APP }
enum class AssertType { ELEMENT_EXISTS, ELEMENT_TEXT, ELEMENT_VISIBLE, ELEMENT_ENABLED, SCREEN_CONTAINS }

data class TestAction(
    val id: String = UUID.randomUUID().toString(),
    val type: ActionType,
    val target: String = "",
    val value: String = "",
    val description: String = ""
)

data class TestAssert(
    val id: String = UUID.randomUUID().toString(),
    val type: AssertType,
    val target: String,
    val expected: String = "",
    val description: String = ""
)

data class TestStep(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val order: Int = 0,
    val actions: List<TestAction> = emptyList(),
    val asserts: List<TestAssert> = emptyList()
)

data class TestJob(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val order: Int = 0,
    val steps: List<TestStep> = emptyList()
)

data class TestScenario(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String = "",
    val platform: Platform = Platform.IOS,
    val order: Int = 0,
    val jobs: List<TestJob> = emptyList()
)

data class TestSuite(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String = "",
    val appPackage: String = "",
    val appActivity: String = "",
    val bundleId: String = "",
    val platform: Platform = Platform.IOS,
    val scenarios: List<TestScenario> = emptyList(),
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)

data class TestResult(
    val id: String = UUID.randomUUID().toString(),
    val suiteId: String,
    val suiteName: String,
    val scenarioId: String,
    val scenarioName: String,
    val status: TestStatus = TestStatus.PENDING,
    val platform: Platform = Platform.IOS,
    val deviceName: String = "",
    val osVersion: String = "",
    val totalSteps: Int = 0,
    val passedSteps: Int = 0,
    val failedSteps: Int = 0,
    val errorMessage: String = "",
    val startedAt: Instant? = null,
    val completedAt: Instant? = null,
    val createdAt: Instant = Instant.now(),
    val stepResults: List<StepResult> = emptyList()
)

data class StepResult(
    val stepId: String,
    val stepName: String,
    val status: TestStatus,
    val errorMessage: String = "",
    val screenshotPath: String = "",
    val duration: Long = 0
)
