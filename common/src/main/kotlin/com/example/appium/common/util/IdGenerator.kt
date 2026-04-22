package com.example.appium.common.util

import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Component

/**
 * Oracle / H2(MODE=Oracle) 시퀀스 기반 ID 채번.
 * 포맷: {PREFIX}{6자리 제로패딩}  e.g. US000001, LC000042
 */
@Component
class IdGenerator(private val jdbcTemplate: JdbcTemplate) {

    fun nextUserId(): String       = next("US", "SEQ_USER")
    fun nextAppId(): String        = next("AP", "SEQ_APP")
    fun nextDeviceId(): String     = next("DV", "SEQ_DEVICE")
    fun nextLocatorId(): String    = next("LC", "SEQ_LOCATOR")
    fun nextScenarioId(): String   = next("SC", "SEQ_SC")
    fun nextJobId(): String        = next("JB", "SEQ_JOB")
    fun nextStepId(): String       = next("ST", "SEQ_STEP")
    fun nextPlanGroupId(): String  = next("PG", "SEQ_PLAN_GROUP")
    fun nextPlanId(): String       = next("PL", "SEQ_PLAN")

    private fun next(prefix: String, seqName: String): String {
        val nextVal = jdbcTemplate.queryForObject(
            "SELECT $seqName.NEXTVAL FROM DUAL", Long::class.java
        ) ?: 1L
        return "$prefix${nextVal.toString().padStart(6, '0')}"
    }
}
