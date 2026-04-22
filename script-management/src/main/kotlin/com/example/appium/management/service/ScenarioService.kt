package com.example.appium.management.service

import com.example.appium.common.dto.JobCreateRequest
import com.example.appium.common.dto.JobResponse
import com.example.appium.common.dto.JobUpdateRequest
import com.example.appium.common.dto.ScenarioCreateRequest
import com.example.appium.common.dto.ScenarioResponse
import com.example.appium.common.dto.ScenarioUpdateRequest
import com.example.appium.common.dto.StepCreateRequest
import com.example.appium.common.dto.StepResponse
import com.example.appium.common.dto.StepUpdateRequest
import com.example.appium.common.entity.JobEntity
import com.example.appium.common.entity.ScenarioEntity
import com.example.appium.common.entity.StepEntity
import com.example.appium.common.repository.JobRepository
import com.example.appium.common.repository.ScenarioRepository
import com.example.appium.common.repository.StepRepository
import com.example.appium.common.util.IdGenerator
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Service
@Transactional
class ScenarioService(
    private val scenarioRepository: ScenarioRepository,
    private val jobRepository: JobRepository,
    private val stepRepository: StepRepository,
    private val idGenerator: IdGenerator
) {

    @Transactional(readOnly = true)
    fun listAll(): List<ScenarioResponse> {
        val scenarios = scenarioRepository.findAll()
        return scenarios.map { sc ->
            val jobs = jobRepository.findByScId(sc.scId).map { j ->
                val steps = stepRepository.findByJobIdOrderByStepSeq(j.jobId).map(::toStep)
                toJob(j, steps)
            }
            toScenario(sc, jobs)
        }
    }

    @Transactional(readOnly = true)
    fun get(scId: String): ScenarioResponse {
        val sc = scenarioRepository.findById(scId).orElseThrow { IllegalArgumentException("scenario not found: $scId") }
        val jobs = jobRepository.findByScId(sc.scId).map { j ->
            val steps = stepRepository.findByJobIdOrderByStepSeq(j.jobId).map(::toStep)
            toJob(j, steps)
        }
        return toScenario(sc, jobs)
    }

    fun createScenario(req: ScenarioCreateRequest): ScenarioResponse {
        val entity = ScenarioEntity(
            scId = idGenerator.nextScenarioId(),
            scName = req.scName,
            appId = req.appId,
            deviceId = req.deviceId,
            osType = req.osType,
            appActivity = req.appActivity,
            createdBy = req.createdBy,
            createdAt = Instant.now()
        )
        return toScenario(scenarioRepository.save(entity), emptyList())
    }

    fun updateScenario(scId: String, req: ScenarioUpdateRequest): ScenarioResponse {
        val entity = scenarioRepository.findById(scId).orElseThrow { IllegalArgumentException("scenario not found: $scId") }
        req.scName?.let { entity.scName = it }
        req.appId?.let { entity.appId = it }
        req.deviceId?.let { entity.deviceId = it }
        req.osType?.let { entity.osType = it }
        req.appActivity?.let { entity.appActivity = it }
        entity.updatedBy = req.updatedBy
        entity.updatedAt = Instant.now()
        return get(scenarioRepository.save(entity).scId)
    }

    fun deleteScenario(scId: String) {
        jobRepository.findByScId(scId).forEach { j ->
            stepRepository.findByJobIdOrderByStepSeq(j.jobId).forEach { stepRepository.delete(it) }
            jobRepository.delete(j)
        }
        scenarioRepository.deleteById(scId)
    }

    // ---- Job ----

    fun createJob(req: JobCreateRequest): JobResponse {
        val entity = JobEntity(
            jobId = idGenerator.nextJobId(),
            jobName = req.jobName,
            scId = req.scId,
            createdBy = req.createdBy,
            createdAt = Instant.now()
        )
        return toJob(jobRepository.save(entity), emptyList())
    }

    fun updateJob(jobId: String, req: JobUpdateRequest): JobResponse {
        val entity = jobRepository.findById(jobId).orElseThrow { IllegalArgumentException("job not found: $jobId") }
        req.jobName?.let { entity.jobName = it }
        entity.updatedBy = req.updatedBy
        entity.updatedAt = Instant.now()
        val saved = jobRepository.save(entity)
        val steps = stepRepository.findByJobIdOrderByStepSeq(saved.jobId).map(::toStep)
        return toJob(saved, steps)
    }

    fun deleteJob(jobId: String) {
        stepRepository.findByJobIdOrderByStepSeq(jobId).forEach { stepRepository.delete(it) }
        jobRepository.deleteById(jobId)
    }

    // ---- Step ----

    fun createStep(req: StepCreateRequest): StepResponse {
        val entity = StepEntity(
            stepId = idGenerator.nextStepId(),
            stepName = req.stepName,
            jobId = req.jobId,
            stepType = req.stepType,
            locatorId = req.locatorId,
            inputValue = req.inputValue,
            stepSeq = req.stepSeq,
            stepDesc = req.stepDesc,
            createdBy = req.createdBy,
            createdAt = Instant.now()
        )
        return toStep(stepRepository.save(entity))
    }

    fun updateStep(stepId: String, req: StepUpdateRequest): StepResponse {
        val entity = stepRepository.findById(stepId).orElseThrow { IllegalArgumentException("step not found: $stepId") }
        req.stepName?.let { entity.stepName = it }
        req.stepType?.let { entity.stepType = it }
        req.locatorId?.let { entity.locatorId = it }
        req.inputValue?.let { entity.inputValue = it }
        req.stepSeq?.let { entity.stepSeq = it }
        req.stepDesc?.let { entity.stepDesc = it }
        entity.updatedBy = req.updatedBy
        entity.updatedAt = Instant.now()
        return toStep(stepRepository.save(entity))
    }

    fun deleteStep(stepId: String) {
        stepRepository.deleteById(stepId)
    }

    // ---- mappers ----

    private fun toScenario(e: ScenarioEntity, jobs: List<JobResponse>) = ScenarioResponse(
        scId = e.scId,
        scName = e.scName,
        appId = e.appId,
        deviceId = e.deviceId,
        osType = e.osType,
        appActivity = e.appActivity,
        jobs = jobs
    )

    private fun toJob(e: JobEntity, steps: List<StepResponse>) = JobResponse(
        jobId = e.jobId,
        jobName = e.jobName,
        scId = e.scId,
        steps = steps
    )

    private fun toStep(e: StepEntity) = StepResponse(
        stepId = e.stepId,
        stepName = e.stepName,
        jobId = e.jobId,
        stepType = e.stepType,
        locatorId = e.locatorId,
        inputValue = e.inputValue,
        stepSeq = e.stepSeq,
        stepDesc = e.stepDesc
    )
}
