package com.example.appium.dto

import com.example.appium.model.TestResult
import com.example.appium.model.TestSuite

data class TestSuiteListResponse(
    val suites: List<TestSuite>,
    val total: Int
)

data class TestResultListResponse(
    val results: List<TestResult>,
    val total: Int
)

data class ExecuteRequest(
    val suiteId: String,
    val scenarioId: String? = null,
    val deviceName: String = "",
    val osVersion: String = "",
    val platform: String = "IOS",
    val executedBy: String = ""
)

data class ExecuteResponse(
    val resultId: String,
    val status: String,
    val message: String
)
