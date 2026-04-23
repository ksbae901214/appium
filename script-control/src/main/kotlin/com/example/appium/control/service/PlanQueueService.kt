package com.example.appium.control.service

import com.example.appium.common.dto.AppLaunchDto
import com.example.appium.common.dto.FetchNextScenarioData
import com.example.appium.common.dto.JobDto
import com.example.appium.common.dto.StepDto
import com.example.appium.common.entity.PlanStatusEntity
import com.example.appium.common.exception.ApiException
import com.example.appium.common.exception.ErrorCode
import com.example.appium.common.repository.AppRepository
import com.example.appium.common.repository.DeviceRepository
import com.example.appium.common.repository.JobRepository
import com.example.appium.common.repository.PlanGroupRepository
import com.example.appium.common.repository.PlanStatusRepository
import com.example.appium.common.repository.ScenarioRepository
import com.example.appium.common.repository.StepRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class PlanQueueService(
    private val planStatusRepository: PlanStatusRepository,
    private val planGroupRepository: PlanGroupRepository,
    private val scenarioRepository: ScenarioRepository,
    private val jobRepository: JobRepository,
    private val stepRepository: StepRepository,
    private val appRepository: AppRepository,
    private val deviceRepository: DeviceRepository
) {

    fun fetchNext(deviceIds: List<String>, preferredAppId: String?): FetchNextScenarioData {
        if (deviceIds.isEmpty()) throw ApiException(ErrorCode.NO_IDLE_DEVICE)

        // deviceIds may be UDIDs (from agent) or DB deviceIds — resolve both
        val resolvedIds = deviceIds.map { id ->
            deviceRepository.findByUdid(id)?.deviceId ?: id
        }

        val plan = resolvedIds
            .asSequence()
            .mapNotNull { deviceId ->
                planStatusRepository.findFirstByDeviceIdAndPlanStatusOrderByCreatedAtAsc(deviceId, "init")
            }
            .let { seq ->
                if (preferredAppId != null) {
                    seq.filter { it.appId == preferredAppId }.firstOrNull()
                        ?: seq.firstOrNull()
                } else seq.firstOrNull()
            }
            ?: throw ApiException(ErrorCode.NO_JOB_EXECUTABLE)

        return assemble(plan)
    }

    private fun assemble(plan: PlanStatusEntity): FetchNextScenarioData {
        val scId = plan.scId ?: throw ApiException(ErrorCode.NO_JOB_EXECUTABLE)
        val scenario = scenarioRepository.findById(scId)
            .orElseThrow { ApiException(ErrorCode.NO_JOB_EXECUTABLE) }

        val jobId = plan.jobId ?: throw ApiException(ErrorCode.NO_JOB_EXECUTABLE)
        val job = jobRepository.findById(jobId)
            .orElseThrow { ApiException(ErrorCode.NO_JOB_EXECUTABLE) }
        val steps = stepRepository.findByJobIdOrderByStepSeq(jobId)

        val planCount = plan.planGroupId?.let {
            planGroupRepository.findById(it).orElse(null)?.planCount
        } ?: 1

        val app = plan.appId?.let { appRepository.findById(it).orElse(null) }
        val platform = when (scenario.osType) {
            0 -> "ANDROID"
            1 -> "iOS"
            else -> "iOS"
        }
        val bundleOrPackage = if (scenario.osType == 0) app?.aosPackageName else app?.iosPackageName

        val targetUdid = plan.deviceId?.let { deviceRepository.findById(it).orElse(null)?.udid }
            ?: plan.deviceId ?: ""

        return FetchNextScenarioData(
            planGroupID = plan.planGroupId ?: "",
            planID = plan.planId,
            planCount = planCount.toString().padStart(3, '0'),
            scenarioID = scId,
            targetDeviceId = targetUdid,
            job = JobDto(
                id = job.jobId,
                name = job.jobName ?: "",
                steps = steps.map {
                    StepDto(
                        stepId = it.stepId,
                        order = (it.stepSeq ?: 0).toString().padStart(3, '0'),
                        type = it.stepType ?: "TAP",
                        target = it.locatorId,
                        value = it.inputValue,
                        expected = null
                    )
                }
            ),
            appLaunch = AppLaunchDto(
                platform = platform,
                appId = bundleOrPackage ?: (plan.appId ?: ""),
                appActivity = scenario.appActivity,
                mode = "Installed",
                appPath = null
            )
        )
    }
}
