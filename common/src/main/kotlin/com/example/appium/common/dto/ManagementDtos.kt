package com.example.appium.common.dto

// ============================================================
// User
// ============================================================
data class UserCreateRequest(val userName: String, val userKey: String, val createdBy: String? = null)
data class UserUpdateRequest(val userName: String?, val useYn: String?, val updatedBy: String? = null)
data class UserResponse(
    val userId: String,
    val userName: String,
    val userKey: String,
    val authToken: String?,
    val useYn: String
)

// ============================================================
// App
// ============================================================
data class AppCreateRequest(
    val appName: String?,
    val aosPackageName: String?,
    val iosPackageName: String?,
    val createdBy: String? = null
)
data class AppUpdateRequest(
    val appName: String?,
    val aosPackageName: String?,
    val iosPackageName: String?,
    val useYn: String?,
    val updatedBy: String? = null
)
data class AppResponse(
    val appId: String,
    val appName: String?,
    val aosPackageName: String?,
    val iosPackageName: String?,
    val useYn: String
)

// ============================================================
// Device
// ============================================================
data class DeviceCreateRequest(
    val deviceName: String?,
    val udid: String?,
    val osType: Int?,          // 0: android, 1: iOS
    val deviceType: Int?,      // 0: phone, 1: tablet
    val osVersion: String?,
    val oneuiVersion: String?,
    val createdBy: String? = null
)
data class DeviceUpdateRequest(
    val deviceName: String?,
    val udid: String?,
    val osType: Int?,
    val deviceType: Int?,
    val osVersion: String?,
    val oneuiVersion: String?,
    val updatedBy: String? = null
)
data class DeviceResponse(
    val deviceId: String,
    val deviceName: String?,
    val udid: String?,
    val osType: Int?,
    val deviceType: Int?,
    val osVersion: String?,
    val oneuiVersion: String?
)

// ============================================================
// Locator
// ============================================================
data class LocatorCreateRequest(
    val locatorName: String?,
    val appId: String,
    val locatorType: String?,  // "0": ID, "1": XPATH
    val aosValue: String?,
    val iosValue: String?,
    val locatorDesc: String?,
    val createdBy: String? = null
)
data class LocatorUpdateRequest(
    val locatorName: String?,
    val locatorType: String?,
    val aosValue: String?,
    val iosValue: String?,
    val locatorDesc: String?,
    val updatedBy: String? = null
)
data class LocatorResponse(
    val locatorId: String,
    val locatorName: String?,
    val appId: String,
    val locatorType: String?,
    val aosValue: String?,
    val iosValue: String?,
    val locatorDesc: String?
)

// ============================================================
// Scenario / Job / Step (CRUD)
// ============================================================
data class ScenarioCreateRequest(
    val scName: String?,
    val appId: String,
    val deviceId: String,
    val osType: Int?,
    val appActivity: String?,
    val createdBy: String? = null
)
data class ScenarioUpdateRequest(
    val scName: String?,
    val appId: String?,
    val deviceId: String?,
    val osType: Int?,
    val appActivity: String?,
    val updatedBy: String? = null
)
data class ScenarioResponse(
    val scId: String,
    val scName: String?,
    val appId: String,
    val deviceId: String,
    val osType: Int?,
    val appActivity: String?,
    val jobs: List<JobResponse> = emptyList()
)

data class JobCreateRequest(val jobName: String?, val scId: String, val createdBy: String? = null)
data class JobUpdateRequest(val jobName: String?, val updatedBy: String? = null)
data class JobResponse(
    val jobId: String,
    val jobName: String?,
    val scId: String,
    val steps: List<StepResponse> = emptyList()
)

data class StepCreateRequest(
    val stepName: String?,
    val jobId: String,
    val stepType: String?,       // TAP / INPUT / MANUAL / CHECK
    val locatorId: String?,
    val inputValue: String?,
    val stepSeq: Int?,
    val stepDesc: String?,
    val createdBy: String? = null
)
data class StepUpdateRequest(
    val stepName: String?,
    val stepType: String?,
    val locatorId: String?,
    val inputValue: String?,
    val stepSeq: Int?,
    val stepDesc: String?,
    val updatedBy: String? = null
)
data class StepResponse(
    val stepId: String,
    val stepName: String?,
    val jobId: String,
    val stepType: String?,
    val locatorId: String?,
    val inputValue: String?,
    val stepSeq: Int?,
    val stepDesc: String?
)

// ============================================================
// Plan Group (생성 시 fanout)
// ============================================================
data class PlanGroupCreateRequest(
    val planGroupName: String?,
    val planGroupDesc: String?,
    val scenarioIds: List<String>,      // 포함할 시나리오
    val deviceIds: List<String>,         // 실행할 기기
    val repeat: Int = 1,                 // 반복 실행 횟수
    val createdBy: String? = null
)
data class PlanGroupResponse(
    val planGroupId: String,
    val planGroupName: String?,
    val planCount: Int?,
    val planGroupDesc: String?,
    val plans: List<PlanStatusResponse> = emptyList()
)

data class PlanStatusResponse(
    val planId: String,
    val planGroupId: String?,
    val scId: String?,
    val appId: String?,
    val deviceId: String?,
    val jobId: String?,
    val planStatus: String,
    val planResult: String?,
    val failLastStep: String?,
    val exeDate: String?,
    val exeStartTime: String?,
    val exeEndTime: String?,
    val planBy: String?
)
