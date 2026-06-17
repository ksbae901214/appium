package com.example.appium.management.controller

import com.example.appium.common.dto.PlanGroupCreateRequest
import com.example.appium.common.dto.PlanGroupResponse
import com.example.appium.common.dto.PlanStatusResponse
import com.example.appium.management.service.PlanGroupService
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1")
class PlanGroupController(private val planGroupService: PlanGroupService) {

    @GetMapping("/plan-groups")
    fun list(): List<PlanGroupResponse> = planGroupService.list()

    @PostMapping("/plan-groups")
    fun create(@RequestBody req: PlanGroupCreateRequest): PlanGroupResponse = planGroupService.create(req)

    @PostMapping("/plan-groups/{id}/run")
    fun run(@PathVariable id: String): PlanGroupResponse = planGroupService.run(id)

    @PostMapping("/plan-groups/{id}/set-job/{jobId}")
    fun setJob(@PathVariable id: String, @PathVariable jobId: String): PlanGroupResponse =
        planGroupService.setJob(id, jobId)

    @DeleteMapping("/plan-groups/{id}")
    fun delete(@PathVariable id: String) = planGroupService.delete(id)

    @GetMapping("/plans")
    fun listPlans(): List<PlanStatusResponse> = planGroupService.listPlans()
}
