package com.example.appium.service

import com.example.appium.dto.*
import com.example.appium.model.*
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap

@Service
class ScriptService {

    private val suites = ConcurrentHashMap<String, TestSuite>()

    fun findAllSuites(): List<TestSuite> =
        suites.values.sortedByDescending { it.createdAt }

    fun findSuiteById(id: String): TestSuite? =
        suites[id]

    fun createSuite(request: CreateTestSuiteRequest): TestSuite {
        val suite = TestSuite(
            name = request.name,
            description = request.description,
            appPackage = request.appPackage,
            appActivity = request.appActivity,
            bundleId = request.bundleId,
            platform = request.platform
        )
        suites[suite.id] = suite
        return suite
    }

    fun updateSuite(id: String, request: UpdateTestSuiteRequest): TestSuite? {
        val existing = suites[id] ?: return null
        val updated = existing.copy(
            name = request.name ?: existing.name,
            description = request.description ?: existing.description,
            appPackage = request.appPackage ?: existing.appPackage,
            appActivity = request.appActivity ?: existing.appActivity,
            bundleId = request.bundleId ?: existing.bundleId,
            platform = request.platform ?: existing.platform,
            updatedAt = Instant.now()
        )
        suites[id] = updated
        return updated
    }

    fun deleteSuite(id: String): Boolean =
        suites.remove(id) != null

    fun addScenario(suiteId: String, request: CreateScenarioRequest): TestSuite? {
        val suite = suites[suiteId] ?: return null
        val scenario = TestScenario(
            name = request.name,
            description = request.description,
            platform = request.platform,
            order = suite.scenarios.size
        )
        val updated = suite.copy(
            scenarios = suite.scenarios + scenario,
            updatedAt = Instant.now()
        )
        suites[suiteId] = updated
        return updated
    }

    fun addJob(suiteId: String, scenarioId: String, request: CreateJobRequest): TestSuite? {
        val suite = suites[suiteId] ?: return null
        val updated = suite.copy(
            scenarios = suite.scenarios.map { scenario ->
                if (scenario.id == scenarioId) {
                    val job = TestJob(name = request.name, order = scenario.jobs.size)
                    scenario.copy(jobs = scenario.jobs + job)
                } else {
                    scenario
                }
            },
            updatedAt = Instant.now()
        )
        suites[suiteId] = updated
        return updated
    }

    fun addStep(suiteId: String, scenarioId: String, jobId: String, request: CreateStepRequest): TestSuite? {
        val suite = suites[suiteId] ?: return null
        val updated = suite.copy(
            scenarios = suite.scenarios.map { scenario ->
                if (scenario.id == scenarioId) {
                    scenario.copy(jobs = scenario.jobs.map { job ->
                        if (job.id == jobId) {
                            val step = TestStep(
                                name = request.name,
                                order = job.steps.size,
                                actions = request.actions.map { a ->
                                    TestAction(type = a.type, target = a.target, value = a.value, description = a.description)
                                },
                                asserts = request.asserts.map { a ->
                                    TestAssert(type = a.type, target = a.target, expected = a.expected, description = a.description)
                                }
                            )
                            job.copy(steps = job.steps + step)
                        } else {
                            job
                        }
                    })
                } else {
                    scenario
                }
            },
            updatedAt = Instant.now()
        )
        suites[suiteId] = updated
        return updated
    }

    fun updateStep(suiteId: String, scenarioId: String, jobId: String, stepId: String, request: CreateStepRequest): TestSuite? {
        val suite = suites[suiteId] ?: return null
        val updated = suite.copy(
            scenarios = suite.scenarios.map { scenario ->
                if (scenario.id == scenarioId) {
                    scenario.copy(jobs = scenario.jobs.map { job ->
                        if (job.id == jobId) {
                            job.copy(steps = job.steps.map { step ->
                                if (step.id == stepId) {
                                    step.copy(
                                        name = request.name,
                                        actions = request.actions.map { a ->
                                            TestAction(type = a.type, target = a.target, value = a.value, description = a.description)
                                        },
                                        asserts = request.asserts.map { a ->
                                            TestAssert(type = a.type, target = a.target, expected = a.expected, description = a.description)
                                        }
                                    )
                                } else {
                                    step
                                }
                            })
                        } else {
                            job
                        }
                    })
                } else {
                    scenario
                }
            },
            updatedAt = Instant.now()
        )
        suites[suiteId] = updated
        return updated
    }

    fun deleteStep(suiteId: String, scenarioId: String, jobId: String, stepId: String): TestSuite? {
        val suite = suites[suiteId] ?: return null
        val updated = suite.copy(
            scenarios = suite.scenarios.map { scenario ->
                if (scenario.id == scenarioId) {
                    scenario.copy(jobs = scenario.jobs.map { job ->
                        if (job.id == jobId) {
                            job.copy(steps = job.steps.filter { it.id != stepId })
                        } else {
                            job
                        }
                    })
                } else {
                    scenario
                }
            },
            updatedAt = Instant.now()
        )
        suites[suiteId] = updated
        return updated
    }

    fun deleteAll() {
        suites.clear()
    }
}
