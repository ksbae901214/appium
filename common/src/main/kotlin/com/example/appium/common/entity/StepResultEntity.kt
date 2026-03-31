package com.example.appium.common.entity

import jakarta.persistence.*

@Entity
@Table(name = "AT_STEP_RESULT")
class StepResultEntity(
    @Id
    @Column(name = "STEP_RESULT_ID")
    val stepResultId: String,

    @Column(name = "RESULT_ID", insertable = false, updatable = false)
    val resultId: String? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "RESULT_ID", nullable = false)
    var testResult: TestResultEntity? = null,

    @Column(name = "STEP_ID")
    val stepId: String? = null,

    @Column(name = "STEP_STATUS", nullable = false)
    var stepStatus: String,

    @Column(name = "ERROR_MESSAGE")
    var errorMessage: String = "",

    @Column(name = "SCREENSHOT_PATH")
    var screenshotPath: String = "",

    @Column(name = "DURATION_MS")
    var durationMs: Long = 0,

    @Column(name = "EXEC_ORDER")
    var execOrder: Int = 0
)
