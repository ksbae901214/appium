package com.example.appium.common.entity

import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "AT_STEP")
class StepEntity(
    @Id
    @Column(name = "STEP_ID")
    val stepId: String,

    @Column(name = "STEP_NAME", nullable = false)
    var stepName: String,

    @Column(name = "STEP_TYPE", nullable = false)
    var stepType: String,

    @Column(name = "STEP_ACTION")
    var stepAction: String = "",

    @Column(name = "STEP_TARGET")
    var stepTarget: String = "",

    @Column(name = "STEP_VALUE")
    var stepValue: String = "",

    @Column(name = "STEP_EXPECTED")
    var stepExpected: String = "",

    @Column(name = "STEP_DESCRIPTION")
    var stepDescription: String = "",

    @Column(name = "SORT_ORDER")
    var sortOrder: Int = 0,

    @Column(name = "JOB_ID", insertable = false, updatable = false)
    val jobId: String? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "JOB_ID", nullable = false)
    var job: JobEntity? = null,

    @Column(name = "CREATED_AT")
    val createdAt: Instant = Instant.now(),

    @Column(name = "UPDATED_AT")
    var updatedAt: Instant = Instant.now(),

    @Column(name = "CREATED_BY", nullable = false)
    val createdBy: String,

    @Column(name = "UPDATED_BY")
    var updatedBy: String? = null
)
