package com.example.appium.management.service

import com.example.appium.common.dto.PlanGroupCreateRequest
import com.example.appium.common.dto.PlanGroupResponse
import com.example.appium.common.dto.PlanStatusResponse
import com.example.appium.common.entity.PlanGroupEntity
import com.example.appium.common.entity.PlanStatusEntity
import com.example.appium.common.repository.JobRepository
import com.example.appium.common.repository.PlanGroupRepository
import com.example.appium.common.repository.PlanStatusRepository
import com.example.appium.common.repository.ScenarioRepository
import com.example.appium.common.util.IdGenerator
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Service
@Transactional
class PlanGroupService(
    private val planGroupRepository: PlanGroupRepository,
    private val planStatusRepository: PlanStatusRepository,
    private val scenarioRepository: ScenarioRepository,
    private val jobRepository: JobRepository,
    private val idGenerator: IdGenerator
) {

    @Transactional(readOnly = true)
    fun list(): List<PlanGroupResponse> = planGroupRepository.findAll().map { pg ->
        val plans = planStatusRepository.findByPlanGroupId(pg.planGroupId).map(::toPlanStatus)
        toGroup(pg, plans)
    }

    /**
     * scenarioIds x deviceIds fanout.
     * 각 (시나리오, 기기) 조합마다 해당 시나리오의 Job들을 펼쳐서 PLAN_STATUS 레코드 생성.
     * Job 단위로 실행된다는 spec에 맞춰 Job이 여러 개면 각각 별도 플랜으로 등록.
     */
    fun create(req: PlanGroupCreateRequest): PlanGroupResponse {
        val now = Instant.now()
        val groupId = idGenerator.nextPlanGroupId()
        val plans = mutableListOf<PlanStatusEntity>()

        val repeat = maxOf(1, req.repeat)
        req.scenarioIds.forEach { scId ->
            val scenario = scenarioRepository.findById(scId).orElse(null) ?: return@forEach
            val jobs = jobRepository.findByScId(scId)
            req.deviceIds.forEach { deviceId ->
                jobs.forEach { job ->
                    repeat(repeat) {
                        val plan = PlanStatusEntity(
                            planId = idGenerator.nextPlanId(),
                            planGroupId = groupId,
                            scId = scId,
                            planGroupDesc = req.planGroupDesc,
                            appId = scenario.appId,
                            deviceId = deviceId,
                            jobId = job.jobId,
                            planStatus = "init",
                            createdBy = req.createdBy,
                            createdAt = now
                        )
                        plans.add(plan)
                    }
                }
            }
        }

        val group = PlanGroupEntity(
            planGroupId = groupId,
            planGroupName = req.planGroupName,
            planCount = plans.size,
            planGroupDesc = req.planGroupDesc,
            createdBy = req.createdBy,
            createdAt = now
        )
        planGroupRepository.save(group)
        planStatusRepository.saveAll(plans)

        return toGroup(group, plans.map(::toPlanStatus))
    }

    /** 플랜 그룹의 모든 플랜 jobId를 지정 jobId로 교체 후 init 리셋. */
    fun setJob(planGroupId: String, jobId: String): PlanGroupResponse {
        val group = planGroupRepository.findById(planGroupId).orElseThrow {
            IllegalArgumentException("플랜 그룹을 찾을 수 없습니다: $planGroupId")
        }
        jobRepository.findById(jobId).orElseThrow {
            IllegalArgumentException("Job을 찾을 수 없습니다: $jobId")
        }
        val plans = planStatusRepository.findByPlanGroupId(planGroupId)
        plans.forEach { p ->
            p.jobId = jobId
            p.planStatus = "init"
            p.planResult = null
            p.failLastStep = null
            p.exeDate = null
            p.exeStartTime = null
            p.exeEndTime = null
            p.planBy = null
        }
        planStatusRepository.saveAll(plans)
        return toGroup(group, plans.map(::toPlanStatus))
    }

    /** 플랜 그룹의 모든 플랜을 init 으로 리셋 (재실행). */
    fun run(planGroupId: String): PlanGroupResponse {
        val group = planGroupRepository.findById(planGroupId).orElseThrow {
            IllegalArgumentException("플랜 그룹을 찾을 수 없습니다: $planGroupId")
        }
        val plans = planStatusRepository.findByPlanGroupId(planGroupId)
        plans.forEach { p ->
            p.planStatus = "init"
            p.planResult = null
            p.failLastStep = null
            p.exeDate = null
            p.exeStartTime = null
            p.exeEndTime = null
            p.planBy = null
        }
        planStatusRepository.saveAll(plans)
        return toGroup(group, plans.map(::toPlanStatus))
    }

    @Transactional(readOnly = true)
    fun listPlans(): List<PlanStatusResponse> =
        planStatusRepository.findAll().map(::toPlanStatus)

    private fun toGroup(pg: PlanGroupEntity, plans: List<PlanStatusResponse>) = PlanGroupResponse(
        planGroupId = pg.planGroupId,
        planGroupName = pg.planGroupName,
        planCount = pg.planCount,
        planGroupDesc = pg.planGroupDesc,
        plans = plans
    )

    fun delete(planGroupId: String) {
        planStatusRepository.deleteByPlanGroupId(planGroupId)
        planGroupRepository.deleteById(planGroupId)
    }

    private fun toPlanStatus(e: PlanStatusEntity) = PlanStatusResponse(
        planId = e.planId,
        planGroupId = e.planGroupId,
        scId = e.scId,
        appId = e.appId,
        deviceId = e.deviceId,
        jobId = e.jobId,
        planStatus = e.planStatus,
        planResult = e.planResult,
        failLastStep = e.failLastStep,
        exeDate = e.exeDate,
        exeStartTime = e.exeStartTime,
        exeEndTime = e.exeEndTime,
        planBy = e.planBy
    )
}
