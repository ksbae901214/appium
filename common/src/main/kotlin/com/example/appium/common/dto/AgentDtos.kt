package com.example.appium.common.dto

// ============================================================
// 01. 에이전트 로그인
// ============================================================

data class LoginRequest(
    val agentUserKey: String,
    val agentOS: String  // WIN / MAC
)

data class LoginData(
    val agentInfo: AgentInfo,
    val deviceList: List<DeviceInfo>,
    val appList: List<AppInfo>
)

data class AgentInfo(
    val userId: String,
    val userName: String,
    val xcodeOrgId: String? = null,
    val xcodeSigningId: String? = null,
    val updatedWDABundleId: String? = null,
    val authToken: String
)

data class DeviceInfo(
    val deviceId: String,
    val deviceName: String?,
    val udid: String?
)

data class AppInfo(
    val appId: String,
    val appName: String?
)

// ============================================================
// 02. 앱 별 화면 구성요소 조회
// ============================================================

data class GetLocatorsRequest(
    val authToken: String,
    val userId: String,
    val appId: String
)

data class LocatorDto(
    val locatorId: String,
    val type: String,      // ID / XPATH / ACCESSIBILITY_ID
    val aosValue: String?,
    val iosValue: String?
)

// ============================================================
// 03. 테스트 작업 조회 (fetchNextScenario)
// ============================================================

data class FetchNextScenarioRequest(
    val authToken: String,
    val userId: String,
    val appId: String? = null,
    val deviceIds: List<String>
)

data class FetchNextScenarioData(
    val planGroupID: String,
    val planID: String,
    val planCount: String,        // 001 ~ 999
    val scenarioID: String,
    val targetDeviceId: String,
    val job: JobDto,
    val appLaunch: AppLaunchDto
)

data class JobDto(
    val id: String,
    val name: String,
    val steps: List<StepDto>
)

data class StepDto(
    val stepId: String,
    val order: String,         // 001 ~ 999
    val type: String,          // TAP, INPUT, MANUAL, CHECK, ENTER_SECURE_PIN, VISIBLE, ...
    val target: String? = null,
    val value: String? = null,
    val expected: String? = null
)

data class AppLaunchDto(
    val platform: String,      // ANDROID / iOS / WEB
    val appId: String,
    val appActivity: String? = null,
    val mode: String,          // Installed / Install
    val appPath: String? = null
)

// ============================================================
// 04. 테스트 시작 (startTestPlan)
// ============================================================

data class StartTestPlanRequest(
    val authToken: String,
    val userId: String,
    val planGroupId: String,
    val planId: String,
    val jobId: String? = null
)

// ============================================================
// 05. 테스트 종료 (endTestPlan)
// ============================================================

data class EndTestPlanRequest(
    val authToken: String,
    val userId: String,
    val planGroupId: String,
    val planId: String,
    val jobId: String? = null,
    val success: String,                    // Y / N
    val lastFailedStepId: String? = null,
    val failedReason: String? = null
)
