package com.example.appium.service

import com.example.appium.dto.*
import com.example.appium.entity.*
import com.example.appium.model.*
import com.example.appium.repository.*
import com.example.appium.util.IdGenerator
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Service
class ScriptService(
    private val suiteRepository: SuiteRepository,
    private val scenarioRepository: ScenarioRepository,
    private val jobRepository: JobRepository,
    private val stepRepository: StepRepository,
    private val idGenerator: IdGenerator
) {

    @Transactional(readOnly = true)
    fun findAllSuites(): List<TestSuite> =
        suiteRepository.findAllByOrderByCreatedAtDesc().map { it.toModel() }

    @Transactional(readOnly = true)
    fun findSuiteById(id: String): TestSuite? =
        suiteRepository.findById(id).orElse(null)?.toModel()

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

        val stepType = request.stepType.ifEmpty { "action" }
        val stepAction = request.stepAction.ifEmpty {
            request.actions.firstOrNull()?.let { "${it.type}" } ?: ""
        }
        val stepTarget = request.stepTarget.ifEmpty {
            request.actions.firstOrNull()?.target
                ?: request.asserts.firstOrNull()?.target
                ?: ""
        }
        val stepValue = request.stepValue.ifEmpty {
            request.actions.firstOrNull()?.value ?: ""
        }
        val stepExpected = request.stepExpected.ifEmpty {
            request.asserts.firstOrNull()?.expected ?: ""
        }

        val step = StepEntity(
            stepId = idGenerator.nextStepId(),
            stepName = request.name,
            stepType = stepType,
            stepAction = stepAction,
            stepTarget = stepTarget,
            stepValue = stepValue,
            stepExpected = stepExpected,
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
    fun updateStep(
        suiteId: String, scenarioId: String, jobId: String, stepId: String,
        request: CreateStepRequest
    ): TestSuite? {
        val suite = suiteRepository.findById(suiteId).orElse(null) ?: return null
        val scenario = suite.scenarios.find { it.scId == scenarioId } ?: return null
        val job = scenario.jobs.find { it.jobId == jobId } ?: return null
        val step = job.steps.find { it.stepId == stepId } ?: return null

        step.stepName = request.name
        step.stepType = request.stepType.ifEmpty { step.stepType }
        step.stepAction = request.stepAction.ifEmpty {
            request.actions.firstOrNull()?.let { "${it.type}" } ?: step.stepAction
        }
        step.stepTarget = request.stepTarget.ifEmpty {
            request.actions.firstOrNull()?.target
                ?: request.asserts.firstOrNull()?.target
                ?: step.stepTarget
        }
        step.stepValue = request.stepValue.ifEmpty {
            request.actions.firstOrNull()?.value ?: step.stepValue
        }
        step.stepExpected = request.stepExpected.ifEmpty {
            request.asserts.firstOrNull()?.expected ?: step.stepExpected
        }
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
        val removed = job.steps.removeIf { it.stepId == stepId }
        if (!removed) return null
        suite.updatedAt = Instant.now()
        return suiteRepository.save(suite).toModel()
    }
}

// Entity → Model 변환 확장함수
fun SuiteEntity.toModel(): TestSuite = TestSuite(
    id = suId,
    name = suName,
    description = description,
    appPackage = appPackage,
    appActivity = appActivity,
    bundleId = bundleId,
    platform = try { Platform.valueOf(platform) } catch (_: Exception) { Platform.IOS },
    scenarios = scenarios.map { it.toModel() },
    createdAt = createdAt,
    updatedAt = updatedAt,
    createdBy = createdBy,
    updatedBy = updatedBy
)

fun ScenarioEntity.toModel(): TestScenario = TestScenario(
    id = scId,
    name = scName,
    description = description,
    platform = try { Platform.valueOf(platform) } catch (_: Exception) { Platform.IOS },
    order = sortOrder,
    jobs = jobs.map { it.toModel() },
    createdBy = createdBy,
    updatedBy = updatedBy
)

fun JobEntity.toModel(): TestJob = TestJob(
    id = jobId,
    name = jobName,
    order = sortOrder,
    steps = steps.map { it.toModel() },
    createdBy = createdBy,
    updatedBy = updatedBy
)

fun StepEntity.toModel(): TestStep = TestStep(
    id = stepId,
    name = stepName,
    stepType = stepType,
    order = sortOrder,
    stepAction = stepAction,
    stepTarget = stepTarget,
    stepValue = stepValue,
    stepExpected = stepExpected,
    stepDescription = stepDescription,
    createdBy = createdBy,
    updatedBy = updatedBy
)
