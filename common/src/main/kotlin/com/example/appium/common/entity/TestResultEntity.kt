package com.example.appium.common.entity

import jakarta.persistence.*
import java.time.Instant
import java.time.LocalDate

@Entity
@Table(name = "AT_TEST_RESULT")
class TestResultEntity(
    @Id
    @Column(name = "RESULT_ID")
    val resultId: String,

    @Column(name = "SU_ID")
    val suId: String? = null,

    @Column(name = "SC_ID")
    val scId: String? = null,

    @Column(name = "JOB_ID")
    val jobId: String? = null,

    @Column(name = "RESULT_STATUS", nullable = false)
    var resultStatus: String,

    @Column(name = "LAST_STEP_ID")
    var lastStepId: String? = null,

    @Column(name = "DEVICE_NAME")
    var deviceName: String = "",

    @Column(name = "PLATFORM")
    var platform: String = "IOS",

    @Column(name = "EXEC_DATE")
    var execDate: LocalDate? = null,

    @Column(name = "EXEC_START_TIME")
    var execStartTime: Instant? = null,

    @Column(name = "EXEC_END_TIME")
    var execEndTime: Instant? = null,

    @Column(name = "EXECUTED_BY", nullable = false)
    val executedBy: String,

    @OneToMany(mappedBy = "testResult", cascade = [CascadeType.ALL], orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("execOrder ASC")
    val stepResults: MutableList<StepResultEntity> = mutableListOf()
)
