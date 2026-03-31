package com.example.appium.management.service

import com.example.appium.common.dto.*
import com.example.appium.common.entity.*
import com.example.appium.common.model.*
import com.example.appium.common.repository.*
import com.example.appium.common.service.ScriptQueryService
import com.example.appium.common.service.toModel
import com.example.appium.common.util.IdGenerator
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Service
class ScriptService(
    private val suiteRepository: SuiteRepository,
    private val idGenerator: IdGenerator,
    private val scriptQueryService: ScriptQueryService
) {

    @Transactional(readOnly = true)
    fun findAllSuites(): List<TestSuite> = scriptQueryService.findAllSuites()

    @Transactional(readOnly = true)
    fun findSuiteById(id: String): TestSuite? = scriptQueryService.findSuiteById(id)

    @Transactional
    fun createSuite(request: CreateTestSuiteRequest): TestSuite {
        val entity = SuiteEntity(
            suId = idGenerator.nextSuiteId(),
            suName = request.name,
            description = request.description,
            appPackage = request.appPackage,
            appActivity = request.appActivity,
            bundleId = request.bundleId,
            platform = request.platform.name,
            createdBy = request.createdBy
        )
        return suiteRepository.save(entity).toModel()
    }

    @Transactional
    fun updateSuite(id: String, request: UpdateTestSuiteRequest): TestSuite? {
        val entity = suiteRepository.findById(id).orElse(null) ?: return null
        request.name?.let { entity.suName = it }
        request.description?.let { entity.description = it }
        request.appPackage?.let { entity.appPackage = it }
        request.appActivity?.let { entity.appActivity = it }
        request.bundleId?.let { entity.bundleId = it }
        request.platform?.let { entity.platform = it.name }
        entity.updatedAt = Instant.now()
        entity.updatedBy = request.updatedBy
        return suiteRepository.save(entity).toModel()
    }

    @Transactional
    fun deleteSuite(id: String): Boolean {
        if (!suiteRepository.existsById(id)) return false
        suiteRepository.deleteById(id)
        return true
    }

    @Transactional
    fun addScenario(suiteId: String, request: CreateScenarioRequest): TestSuite? {
        val suite = suiteRepository.findById(suiteId).orElse(null) ?: return null
        val scenario = ScenarioEntity(
            scId = idGenerator.nextScenarioId(),
            scName = request.name,
            description = request.description,
            platform = request.platform.name,
            sortOrder = suite.scenarios.size,
            suite = suite,
            createdBy = request.createdBy
        )
        suite.scenarios.add(scenario)
        suite.updatedAt = Instant.now()
        return suiteRepository.save(suite).toModel()
    }

    @Transactional
    fun addJob(suiteId: String, scenarioId: String, request: CreateJobRequest): TestSuite? {
        val suite = suiteRepository.findById(suiteId).orElse(null) ?: return null
        val scenario = suite.scenarios.find { it.scId == scenarioId } ?: return null
        val job = JobEntity(
            jobId = idGenerator.nextJobId(),
            jobName = request.name,
            sortOrder = scenario.jobs.size,
            scenario = scenario,
            createdBy = request.createdBy
        )
        scenario.jobs.add(job)
        suite.updatedAt = Instant.now()
        return suiteRepository.save(suite).toModel()
    }

    @Transactional
    fun addStep(suiteId: String, scenarioId: String, jobId: String, request: CreateStepRequest): TestSuite? {
        val suite = suiteRepository.findById(suiteId).orElse(null) ?: return null
        val scenario = suite.scenarios.find { it.scId == scenarioId } ?: return null
        val job = scenario.jobs.find { it.jobId == jobId } ?: return null

        val step = StepEntity(
            stepId = idGenerator.nextStepId(),
            stepName = request.name,
            stepType = request.stepType.ifEmpty { "action" },
            stepAction = request.stepAction.ifEmpty { request.actions.firstOrNull()?.let { "${it.type}" } ?: "" },
            stepTarget = request.stepTarget.ifEmpty { request.actions.firstOrNull()?.target ?: request.asserts.firstOrNull()?.target ?: "" },
            stepValue = request.stepValue.ifEmpty { request.actions.firstOrNull()?.value ?: "" },
            stepExpected = request.stepExpected.ifEmpty { request.asserts.firstOrNull()?.expected ?: "" },
            stepDescription = request.stepDescription,
            sortOrder = job.steps.size,
            job = job,
            createdBy = request.createdBy
        )
        job.steps.add(step)
        suite.updatedAt = Instant.now()
        return suiteRepository.save(suite).toModel()
    }

    @Transactional
    fun updateStep(suiteId: String, scenarioId: String, jobId: String, stepId: String, request: CreateStepRequest): TestSuite? {
        val suite = suiteRepository.findById(suiteId).orElse(null) ?: return null
        val scenario = suite.scenarios.find { it.scId == scenarioId } ?: return null
        val job = scenario.jobs.find { it.jobId == jobId } ?: return null
        val step = job.steps.find { it.stepId == stepId } ?: return null

        step.stepName = request.name
        step.stepType = request.stepType.ifEmpty { step.stepType }
        step.stepAction = request.stepAction.ifEmpty { request.actions.firstOrNull()?.let { "${it.type}" } ?: step.stepAction }
        step.stepTarget = request.stepTarget.ifEmpty { request.actions.firstOrNull()?.target ?: request.asserts.firstOrNull()?.target ?: step.stepTarget }
        step.stepValue = request.stepValue.ifEmpty { request.actions.firstOrNull()?.value ?: step.stepValue }
        step.stepExpected = request.stepExpected.ifEmpty { request.asserts.firstOrNull()?.expected ?: step.stepExpected }
        step.stepDescription = request.stepDescription
        step.updatedAt = Instant.now()
        step.updatedBy = request.createdBy
        suite.updatedAt = Instant.now()
        return suiteRepository.save(suite).toModel()
    }

    @Transactional
    fun deleteStep(suiteId: String, scenarioId: String, jobId: String, stepId: String): TestSuite? {
        val suite = suiteRepository.findById(suiteId).orElse(null) ?: return null
        val scenario = suite.scenarios.find { it.scId == scenarioId } ?: return null
        val job = scenario.jobs.find { it.jobId == jobId } ?: return null
        if (!job.steps.removeIf { it.stepId == stepId }) return null
        suite.updatedAt = Instant.now()
        return suiteRepository.save(suite).toModel()
    }
}

// Entity → Model 변환은 com.example.appium.common.service.ScriptQueryService에 정의
