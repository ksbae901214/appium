package com.example.appium.dto

import com.example.appium.model.ActionType
import com.example.appium.model.AssertType
import com.example.appium.model.Platform
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class CreateTestSuiteRequest(
    @field:NotBlank(message = "Name is required")
    @field:Size(max = 255)
    val name: String,
    val description: String = "",
    val appPackage: String = "",
    val appActivity: String = "",
    val bundleId: String = "",
    val platform: Platform = Platform.IOS
)

data class UpdateTestSuiteRequest(
    @field:Size(max = 255)
    val name: String? = null,
    val description: String? = null,
    val appPackage: String? = null,
    val appActivity: String? = null,
    val bundleId: String? = null,
    val platform: Platform? = null
)

data class CreateScenarioRequest(
    @field:NotBlank(message = "Name is required")
    val name: String,
    val description: String = "",
    val platform: Platform = Platform.IOS
)

data class CreateJobRequest(
    @field:NotBlank(message = "Name is required")
    val name: String
)

data class CreateStepRequest(
    @field:NotBlank(message = "Name is required")
    val name: String,
    val actions: List<ActionRequest> = emptyList(),
    val asserts: List<AssertRequest> = emptyList()
)

data class ActionRequest(
    val type: ActionType,
    val target: String = "",
    val value: String = "",
    val description: String = ""
)

data class AssertRequest(
    val type: AssertType,
    val target: String,
    val expected: String = "",
    val description: String = ""
)
