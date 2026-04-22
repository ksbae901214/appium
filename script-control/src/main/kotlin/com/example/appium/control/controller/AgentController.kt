package com.example.appium.control.controller

import com.example.appium.common.dto.ApiResponse
import com.example.appium.common.dto.EndTestPlanRequest
import com.example.appium.common.dto.FetchNextScenarioData
import com.example.appium.common.dto.FetchNextScenarioRequest
import com.example.appium.common.dto.GetLocatorsRequest
import com.example.appium.common.dto.LocatorDto
import com.example.appium.common.dto.LoginData
import com.example.appium.common.dto.LoginRequest
import com.example.appium.common.dto.StartTestPlanRequest
import com.example.appium.control.service.AuthService
import com.example.appium.control.service.LocatorService
import com.example.appium.control.service.PlanQueueService
import com.example.appium.control.service.PlanStatusService
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

@RestController
class AgentController(
    private val authService: AuthService,
    private val locatorService: LocatorService,
    private val planQueueService: PlanQueueService,
    private val planStatusService: PlanStatusService
) {

    @PostMapping("/Login")
    fun login(@RequestBody req: LoginRequest): ApiResponse<LoginData> =
        ApiResponse.ok(authService.login(req.agentUserKey, req.agentOS))

    @PostMapping("/getLocators")
    fun getLocators(@RequestBody req: GetLocatorsRequest): ApiResponse<List<LocatorDto>> {
        authService.verifyToken(req.authToken)
        return ApiResponse.ok(locatorService.getLocators(req.appId))
    }

    @PostMapping("/fetchNextScenario")
    fun fetchNextScenario(@RequestBody req: FetchNextScenarioRequest): ApiResponse<FetchNextScenarioData> {
        authService.verifyToken(req.authToken)
        return ApiResponse.ok(planQueueService.fetchNext(req.deviceIds, req.appId))
    }

    @PostMapping("/startTestPlan")
    fun startTestPlan(@RequestBody req: StartTestPlanRequest): ApiResponse<Unit> {
        authService.verifyToken(req.authToken)
        planStatusService.start(req.planGroupId, req.planId, req.userId)
        return ApiResponse.ok()
    }

    @PostMapping("/endTestPlan")
    fun endTestPlan(@RequestBody req: EndTestPlanRequest): ApiResponse<Unit> {
        authService.verifyToken(req.authToken)
        planStatusService.end(req.planGroupId, req.planId, req.success, req.lastFailedStepId)
        return ApiResponse.ok()
    }
}
