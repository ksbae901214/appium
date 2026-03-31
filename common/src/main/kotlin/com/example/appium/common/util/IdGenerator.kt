package com.example.appium.common.util

import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Component

@Component
class IdGenerator(private val jdbcTemplate: JdbcTemplate) {

    fun nextSuiteId(): String = format("SU", "SEQ_SU")
    fun nextScenarioId(): String = format("SC", "SEQ_SC")
    fun nextJobId(): String = format("JB", "SEQ_JB")
    fun nextStepId(): String = format("ST", "SEQ_ST")
    fun nextResultId(): String = format("RS", "SEQ_RESULT")
    fun nextDeviceId(): String = format("DV", "SEQ_DEVICE")

    private fun format(prefix: String, seqName: String): String {
        val nextVal = jdbcTemplate.queryForObject(
            "SELECT nextval('$seqName')", Long::class.java
        ) ?: 1L
        return "$prefix${nextVal.toString().padStart(6, '0')}"
    }
}
