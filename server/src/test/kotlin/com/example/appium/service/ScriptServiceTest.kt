package com.example.appium.service

import com.example.appium.dto.*
import com.example.appium.model.ActionType
import com.example.appium.model.AssertType
import com.example.appium.model.Platform
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ScriptServiceTest {

    private lateinit var service: ScriptService

    @BeforeEach
    fun setUp() {
        service = ScriptService()
    }

    @Test
    fun `create suite returns suite with generated id`() {
        val request = CreateTestSuiteRequest(
            name = "APPPOS 테스트",
            description = "결제 앱 테스트",
            platform = Platform.IOS,
            bundleId = "com.nice.apppos"
        )
        val suite = service.createSuite(request)

        assertNotNull(suite.id)
        assertEquals("APPPOS 테스트", suite.name)
        assertEquals(Platform.IOS, suite.platform)
        assertEquals("com.nice.apppos", suite.bundleId)
    }

    @Test
    fun `findAll returns suites sorted by createdAt descending`() {
        service.createSuite(CreateTestSuiteRequest(name = "First"))
        service.createSuite(CreateTestSuiteRequest(name = "Second"))

        val suites = service.findAllSuites()

        assertEquals(2, suites.size)
        assertEquals("Second", suites[0].name)
    }

    @Test
    fun `findById returns null when not exists`() {
        assertNull(service.findSuiteById("nonexistent"))
    }

    @Test
    fun `update modifies existing suite`() {
        val created = service.createSuite(CreateTestSuiteRequest(name = "Original"))
        val updated = service.updateSuite(created.id, UpdateTestSuiteRequest(name = "Updated"))

        assertNotNull(updated)
        assertEquals("Updated", updated.name)
    }

    @Test
    fun `delete removes suite`() {
        val created = service.createSuite(CreateTestSuiteRequest(name = "Delete Me"))
        assertTrue(service.deleteSuite(created.id))
        assertNull(service.findSuiteById(created.id))
    }

    @Test
    fun `add scenario to suite`() {
        val suite = service.createSuite(CreateTestSuiteRequest(name = "Suite"))
        val updated = service.addScenario(suite.id, CreateScenarioRequest(name = "Login Flow"))

        assertNotNull(updated)
        assertEquals(1, updated.scenarios.size)
        assertEquals("Login Flow", updated.scenarios[0].name)
    }

    @Test
    fun `add job to scenario`() {
        val suite = service.createSuite(CreateTestSuiteRequest(name = "Suite"))
        val withScenario = service.addScenario(suite.id, CreateScenarioRequest(name = "Scenario"))!!
        val scenarioId = withScenario.scenarios[0].id

        val updated = service.addJob(suite.id, scenarioId, CreateJobRequest(name = "Login Job"))

        assertNotNull(updated)
        assertEquals(1, updated.scenarios[0].jobs.size)
        assertEquals("Login Job", updated.scenarios[0].jobs[0].name)
    }

    @Test
    fun `add step with actions and asserts`() {
        val suite = service.createSuite(CreateTestSuiteRequest(name = "Suite"))
        val withScenario = service.addScenario(suite.id, CreateScenarioRequest(name = "Scenario"))!!
        val scenarioId = withScenario.scenarios[0].id
        val withJob = service.addJob(suite.id, scenarioId, CreateJobRequest(name = "Job"))!!
        val jobId = withJob.scenarios[0].jobs[0].id

        val stepRequest = CreateStepRequest(
            name = "Click Login",
            actions = listOf(ActionRequest(type = ActionType.TAP, target = "loginButton")),
            asserts = listOf(AssertRequest(type = AssertType.ELEMENT_EXISTS, target = "homeScreen"))
        )

        val updated = service.addStep(suite.id, scenarioId, jobId, stepRequest)

        assertNotNull(updated)
        val step = updated.scenarios[0].jobs[0].steps[0]
        assertEquals("Click Login", step.name)
        assertEquals(1, step.actions.size)
        assertEquals(ActionType.TAP, step.actions[0].type)
        assertEquals(1, step.asserts.size)
        assertEquals(AssertType.ELEMENT_EXISTS, step.asserts[0].type)
    }
}
