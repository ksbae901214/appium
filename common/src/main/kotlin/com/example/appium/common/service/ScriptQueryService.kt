package com.example.appium.common.service

import com.example.appium.common.entity.*
import com.example.appium.common.model.*
import com.example.appium.common.repository.SuiteRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ScriptQueryService(
    private val suiteRepository: SuiteRepository
) {

    @Transactional(readOnly = true)
    fun findSuiteById(id: String): TestSuite? =
        suiteRepository.findById(id).orElse(null)?.toModel()

    @Transactional(readOnly = true)
    fun findAllSuites(): List<TestSuite> =
        suiteRepository.findAllByOrderByCreatedAtDesc().map { it.toModel() }
}

fun SuiteEntity.toModel(): TestSuite = TestSuite(
    id = suId, name = suName, description = description,
    appPackage = appPackage, appActivity = appActivity, bundleId = bundleId,
    platform = try { Platform.valueOf(platform) } catch (_: Exception) { Platform.IOS },
    scenarios = scenarios.map { it.toModel() },
    createdAt = createdAt, updatedAt = updatedAt, createdBy = createdBy, updatedBy = updatedBy
)

fun ScenarioEntity.toModel(): TestScenario = TestScenario(
    id = scId, name = scName, description = description,
    platform = try { Platform.valueOf(platform) } catch (_: Exception) { Platform.IOS },
    order = sortOrder, jobs = jobs.map { it.toModel() }, createdBy = createdBy, updatedBy = updatedBy
)

fun JobEntity.toModel(): TestJob = TestJob(
    id = jobId, name = jobName, order = sortOrder,
    steps = steps.map { it.toModel() }, createdBy = createdBy, updatedBy = updatedBy
)

fun StepEntity.toModel(): TestStep = TestStep(
    id = stepId, name = stepName, stepType = stepType, order = sortOrder,
    stepAction = stepAction, stepTarget = stepTarget, stepValue = stepValue,
    stepExpected = stepExpected, stepDescription = stepDescription,
    createdBy = createdBy, updatedBy = updatedBy
)
