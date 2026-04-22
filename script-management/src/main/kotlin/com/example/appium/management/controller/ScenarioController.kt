package com.example.appium.management.controller

import com.example.appium.common.dto.JobCreateRequest
import com.example.appium.common.dto.JobResponse
import com.example.appium.common.dto.JobUpdateRequest
import com.example.appium.common.dto.ScenarioCreateRequest
import com.example.appium.common.dto.ScenarioResponse
import com.example.appium.common.dto.ScenarioUpdateRequest
import com.example.appium.common.dto.StepCreateRequest
import com.example.appium.common.dto.StepResponse
import com.example.appium.common.dto.StepUpdateRequest
import com.example.appium.management.service.ScenarioService
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/scenarios")
class ScenarioController(private val scenarioService: ScenarioService) {

    // ---- Scenario ----
    @GetMapping
    fun list(): List<ScenarioResponse> = scenarioService.listAll()

    @GetMapping("/{scId}")
    fun get(@PathVariable scId: String): ScenarioResponse = scenarioService.get(scId)

    @PostMapping
    fun createScenario(@RequestBody req: ScenarioCreateRequest): ScenarioResponse =
        scenarioService.createScenario(req)

    @PutMapping("/{scId}")
    fun updateScenario(@PathVariable scId: String, @RequestBody req: ScenarioUpdateRequest): ScenarioResponse =
        scenarioService.updateScenario(scId, req)

    @DeleteMapping("/{scId}")
    fun deleteScenario(@PathVariable scId: String) = scenarioService.deleteScenario(scId)

    // ---- Job ----
    @PostMapping("/jobs")
    fun createJob(@RequestBody req: JobCreateRequest): JobResponse = scenarioService.createJob(req)

    @PutMapping("/jobs/{jobId}")
    fun updateJob(@PathVariable jobId: String, @RequestBody req: JobUpdateRequest): JobResponse =
        scenarioService.updateJob(jobId, req)

    @DeleteMapping("/jobs/{jobId}")
    fun deleteJob(@PathVariable jobId: String) = scenarioService.deleteJob(jobId)

    // ---- Step ----
    @PostMapping("/steps")
    fun createStep(@RequestBody req: StepCreateRequest): StepResponse = scenarioService.createStep(req)

    @PutMapping("/steps/{stepId}")
    fun updateStep(@PathVariable stepId: String, @RequestBody req: StepUpdateRequest): StepResponse =
        scenarioService.updateStep(stepId, req)

    @DeleteMapping("/steps/{stepId}")
    fun deleteStep(@PathVariable stepId: String) = scenarioService.deleteStep(stepId)
}
