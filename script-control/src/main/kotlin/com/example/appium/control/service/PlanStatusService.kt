package com.example.appium.control.service

import com.example.appium.common.exception.ApiException
import com.example.appium.common.exception.ErrorCode
import com.example.appium.common.repository.PlanStatusRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Service
class PlanStatusService(
    private val planStatusRepository: PlanStatusRepository
) {

    @Transactional
    fun start(planGroupId: String, planId: String, userId: String) {
        val plan = planStatusRepository.findById(planId)
            .orElseThrow { ApiException(ErrorCode.TEST_NOT_FOUND) }
        if (plan.planGroupId != planGroupId) throw ApiException(ErrorCode.TEST_NOT_FOUND)

        when (plan.planStatus) {
            "testing" -> throw ApiException(ErrorCode.TEST_ALREADY_RUNNING)
            "done"    -> throw ApiException(ErrorCode.TEST_ALREADY_COMPLETED)
        }

        val now = LocalDateTime.now()
        plan.planStatus = "testing"
        plan.exeDate = now.format(DATE_FMT)
        plan.exeStartTime = now.format(TIME_FMT)
        plan.planBy = userId.take(8)
        plan.updatedAt = Instant.now()
        planStatusRepository.save(plan)
    }

    @Transactional
    fun end(
        planGroupId: String,
        planId: String,
        success: String,
        lastFailedStepId: String?,
    ) {
        val plan = planStatusRepository.findById(planId)
            .orElseThrow { ApiException(ErrorCode.TEST_NOT_FOUND) }
        if (plan.planGroupId != planGroupId) throw ApiException(ErrorCode.TEST_NOT_FOUND)
        if (plan.planStatus == "done") throw ApiException(ErrorCode.TEST_ALREADY_COMPLETED)

        val now = LocalDateTime.now()
        plan.planStatus = "done"
        plan.planResult = if (success == "Y") "S" else "F"
        plan.failLastStep = if (success == "N") lastFailedStepId else null
        plan.exeEndTime = now.format(TIME_FMT)
        plan.updatedAt = Instant.now()
        planStatusRepository.save(plan)
    }

    companion object {
        private val DATE_FMT: DateTimeFormatter = DateTimeFormatter.ofPattern("yyMMdd")
        private val TIME_FMT: DateTimeFormatter = DateTimeFormatter.ofPattern("HHmmss")
    }
}
