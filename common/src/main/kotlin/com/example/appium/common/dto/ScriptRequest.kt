package com.example.appium.common.dto

import com.example.appium.common.model.ActionType
import com.example.appium.common.model.AssertType
import com.example.appium.common.model.Platform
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
    val platform: Platform = Platform.IOS,
    @field:NotBlank(message = "createdBy is required")
    val createdBy: String
)

data class UpdateTestSuiteRequest(
    @field:Size(max = 255)
    val name: String? = null,
    val description: String? = null,
    val appPackage: String? = null,
    val appActivity: String? = null,
    val bundleId: String? = null,
    val platform: Platform? = null,
    val updatedBy: String? = null
)

data class CreateScenarioRequest(
    @field:NotBlank(message = "Name is required")
    val name: String,
    val description: String = "",
    val platform: Platform = Platform.IOS,
    @field:NotBlank(message = "createdBy is required")
    val createdBy: String
)

data class CreateJobRequest(
    @field:NotBlank(message = "Name is required")
    val name: String,
    @field:NotBlank(message = "createdBy is required")
    val createdBy: String
)

data class CreateStepRequest(
    @field:NotBlank(message = "Name is required")
    val name: String,
    val stepType: String = "action",
    val actions: List<ActionRequest> = emptyList(),
    val asserts: List<AssertRequest> = emptyList(),
    val stepAction: String = "",
    val stepTarget: String = "",
    val stepValue: String = "",
    val stepExpected: String = "",
    val stepDescription: String = "",
    @field:NotBlank(message = "createdBy is required")
    val createdBy: String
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
